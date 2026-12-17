package hu.bme.aut.kovi.rocketassignment.database.exposedtables

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.datetime

object ChatMessages : Table("chat_messages") {
    val id = varchar("id", 36)
    val senderId = varchar("sender_id", 36).references(Users.id)
    val receiverId = varchar("receiver_id", 36).references(Users.id)
    val timestamp = datetime("timestamp")
    val messageType = varchar("message_type", 50) // 'TEXT' ~ 'EVENT_REFERENCE'

    // TextMessage specific field
    val textContent = text("text_content").nullable()

    // EventReferenceMessage specific field
    val appointmentId = varchar("appointment_id", 36).references(Consultations.id).nullable()

    val isRead = bool("is_read").default(false)

    override val primaryKey = PrimaryKey(id)
}