package hu.bme.aut.kovi.rocketassignment.repository

import hu.bme.aut.kovi.rocketassignment.database.DatabaseFactory.dbQuery
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.ChatMessages
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Topics
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Users
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatMessage
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatPartner
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Student
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatRepository
import hu.bme.aut.kovi.rocketassignment.libs.getSystemTimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.isNotNull
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

class MySQLChatRepository : ChatRepository {

    override suspend fun getMessages(
        authorId: String,
        partnerId: String,
        amount: Int
    ): DataResult<List<ChatMessage>> = dbQuery {
        try {
            val messages = ChatMessages.selectAll()
                .where { (ChatMessages.senderId eq authorId and (ChatMessages.receiverId eq partnerId)) or
                        (ChatMessages.senderId eq partnerId and (ChatMessages.receiverId eq authorId)) }
                .orderBy(ChatMessages.timestamp to SortOrder.DESC)
                .limit(amount)
                .map { it.toChatMessage() }
                .reversed()

            markIncomingAsRead(authorId, partnerId)

            DataResult.Success(messages)
        } catch (e: Exception) {
            DataResult.Error("Failed to retrieve chat messages: ${e.message}")
        }
    }

    override suspend fun sendMessage(
        authorId: String,
        recipientId: String,
        message: ChatMessage
    ) : DataResult<Unit> = dbQuery {
        try {
            ChatMessages.insert { row ->
                row[id] = message.id
                row[senderId] = message.senderId
                row[receiverId] = message.receiverId
                row[timestamp] = message.timestamp.toLocalDateTime(getSystemTimeZone())

                when (message) {
                    is ChatMessage.TextMessage -> {
                        row[messageType] = "TEXT"
                        row[textContent] = message.text
                    }
                    is ChatMessage.EventReferenceMessage -> {
                        row[messageType] = "EVENT_REFERENCE"
                        row[appointmentId] = message.appointmentId
                    }
                }
            }
            DataResult.Success(Unit)
        } catch (e: Exception) {
            DataResult.Error("Failed sending message: ${e.localizedMessage}")
        }
    }

    override suspend fun getPartners(userId: String): DataResult<List<ChatPartner>> = dbQuery {
        try {
            val sentTo = ChatMessages.select(ChatMessages.receiverId)
                .where { ChatMessages.senderId eq userId }
                .withDistinct()
                .map { it[ChatMessages.receiverId] }

            val receivedFrom = ChatMessages.select(ChatMessages.senderId)
                .where { ChatMessages.receiverId eq userId }
                .withDistinct()
                .map { it[ChatMessages.senderId] }

            val assignedConsultantId = Users
                .select(Users.consultantId)
                .where { Users.id eq userId }
                .singleOrNull()
                ?.get(Users.consultantId)

            val acceptedStudentIds = Topics
                .select(Topics.studentId)
                .where { (Topics.consultantId eq userId) and Topics.studentId.isNotNull() }
                .mapNotNull { it[Topics.studentId] }

            val partnerIds = (sentTo + receivedFrom + listOfNotNull(assignedConsultantId) + acceptedStudentIds)
                .distinct()
            if (partnerIds.isEmpty()) return@dbQuery DataResult.Success(emptyList())

            val idToUserMap = Users
                .selectAll()
                .where { Users.id inList partnerIds }
                .associate { row ->
                    val id = row[Users.id]
                    val user = if (row[Users.role] == "STUDENT") {
                        Student(
                            id = id, name = row[Users.name], email = row[Users.email],
                            appliedTopicId = row[Users.appliedTopicId], consultantId = row[Users.consultantId]
                        )
                    } else {
                        Consultant(
                            id = id, name = row[Users.name], email = row[Users.email],
                            department = row[Users.department] ?: ""
                        )
                    }
                    id to user
                }

            val unreadCounts = ChatMessages //userId to unread message count
                .select(ChatMessages.senderId, ChatMessages.id.count())
                .where { (ChatMessages.receiverId eq userId) and (ChatMessages.isRead eq false) }
                .groupBy(ChatMessages.senderId)
                .associate { row ->
                    row[ChatMessages.senderId] to row[ChatMessages.id.count()].toInt()
                }

            val partnersList = partnerIds
                .mapNotNull { partnerId ->
                    val lastMessageRow = ChatMessages
                        .selectAll()
                        .where { (ChatMessages.senderId eq userId and (ChatMessages.receiverId eq partnerId)) or
                                 (ChatMessages.senderId eq partnerId and (ChatMessages.receiverId eq userId)) }
                        .orderBy(ChatMessages.timestamp to SortOrder.DESC)
                        .limit(1)
                        .firstOrNull()

                    val lastMessage = lastMessageRow?.toChatMessage()
                    val partnerUser = idToUserMap[partnerId] ?: return@mapNotNull null

                    ChatPartner(
                        partner = partnerUser,
                        lastMessage = lastMessage,
                        unreadCount = unreadCounts[partnerId] ?: 0,
                        isOnline = false
                    )
                }

            val sortedPartners = partnersList.sortedWith(
                compareBy<ChatPartner> { it.lastMessage == null }
                    .thenByDescending { it.lastMessage?.timestamp }
            )

            DataResult.Success(sortedPartners)
        } catch (e: Exception) {
            DataResult.Error("Failed to load partner list: ${e.message}")
        }
    }

    override suspend fun markIncomingRead(userId: String, partnerId: String): DataResult<Unit> = dbQuery {
        try {
            markIncomingAsRead(userId, partnerId)
            DataResult.Success(Unit)
        } catch (e: Exception) {
            DataResult.Error("Failed to mark messages as read: ${e.message}")
        }
    }

    private fun markIncomingAsRead(userId: String, partnerId: String) {
        ChatMessages.update({
            (ChatMessages.receiverId eq userId) and
                (ChatMessages.senderId eq partnerId) and
                (ChatMessages.isRead eq false)
        }) {
            it[ChatMessages.isRead] = true
        }
    }
}