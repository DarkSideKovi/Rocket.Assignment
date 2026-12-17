package hu.bme.aut.kovi.rocketassignment.repository

import hu.bme.aut.kovi.rocketassignment.database.DatabaseFactory.dbQuery
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.TopicApplications
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Topics
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Users
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.ApplicationStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicApplication
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import hu.bme.aut.kovi.rocketassignment.domain.repository.TopicRepository
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.TransactionManager
import org.jetbrains.exposed.v1.jdbc.update

class MySQLTopicRepository : TopicRepository {

    override suspend fun getTopics(): DataResult<List<Topic>> = dbQuery {
        try {
            val topicsRaw = Topics
                .selectAll()
                .orderBy(Topics.title)

            val allConsultantIds = topicsRaw.map { it[Topics.consultantId] }
            val allConsultants: List<Consultant> = Users
                .selectAll()
                .where { Users.id inList allConsultantIds }
                .mapNotNull { it.toUser() as? Consultant }

            val topicRowToConsultant = topicsRaw.mapNotNull { topic ->
                val consultant = allConsultants.find { it.id == topic[Topics.consultantId] }
                    ?: return@mapNotNull null
                topic to consultant
            }

            val topics: MutableList<Topic> = mutableListOf()
            topicRowToConsultant.forEach { tr ->
                val pendings = TopicApplications
                    .selectAll()
                    .where { TopicApplications.topicId eq tr.first[Topics.id] }
                    .mapNotNull { pa ->
                        val student = Users
                            .selectAll()
                            .where { Users.id eq pa[TopicApplications.studentId] }
                            .map { u -> u.toUser() }
                            .singleOrNull()
                        if(student == null) null
                        else pa.toTopicApplication(student)
                    }
                topics.add(tr.first.toTopic(tr.second, pendings))
            }

            DataResult.Success(topics.toList())
        } catch (e: Exception) {
            DataResult.Error("Failed to retrieve topics: ${e.message}")
        }
    }

    override suspend fun getTopicById(topicId: String): DataResult<Topic> = dbQuery {
        try {
            val topicRaw = Topics
                .selectAll()
                .where { Topics.id eq topicId }
                .toList()

            if(topicRaw.isEmpty())
                return@dbQuery DataResult.Error("No topic with ID: $topicId")

            val consultantList = Users
                .selectAll()
                .where { Users.id eq topicRaw[0][Topics.consultantId] }
                .toList()

            if(consultantList.isEmpty())
                return@dbQuery DataResult.Error("Consultant not found for topic with ID: $topicId")

            val consultant = consultantList[0].toUser() as? Consultant
                ?: return@dbQuery DataResult.Error("Consultant not found for topic with ID: $topicId")

            val pendings = TopicApplications
                .selectAll()
                .where { TopicApplications.topicId eq topicId }
                .mapNotNull {
                    val student = Users
                        .selectAll()
                        .where { Users.id eq it[TopicApplications.studentId] }
                        .map { u -> u.toUser() }
                        .singleOrNull()
                    if(student == null) null
                    else it.toTopicApplication(student)
                }

            val topic = topicRaw[0].toTopic(consultant, pendings)
            DataResult.Success(topic)
        } catch (e: Exception) {
            DataResult.Error("Fetching topic failed: ${e.message}")
        }

    }

    override suspend fun createTopic(topic: Topic): DataResult<Topic> = dbQuery {
        try {
            Topics.insert { row ->
                row[id]= topic.id
                row[consultantId] = topic.consultantId
                row[studentId] = topic.studentId
                row[title] = topic.title
                row[description] = topic.description
                row[status] = topic.status.toString()
            }
            DataResult.Success(topic)
        } catch (e: Exception) {
            DataResult.Error("Failed to add topic: ${e.message}")
        }
    }

    override suspend fun updateTopic(updatedTopic: Topic): DataResult<Topic> = dbQuery {
        try {
            val updatedTopicsCount = Topics.update({Topics.id eq updatedTopic.id}) {
                it[Topics.consultantId] = updatedTopic.consultantId // This should not change, but you know, getting ready for the future
                it[Topics.title] = updatedTopic.title
                it[Topics.description] = updatedTopic.description
                it[Topics.finalGrade] = updatedTopic.finalGrade
            }
            if(updatedTopicsCount > 0) DataResult.Success(updatedTopic)
            else DataResult.Error("Failed to update topic: Nothing was updated. Wrong ID?")
        } catch (e: Exception) {
            DataResult.Error("Failed to update topic: ${e.message}")
        }
    }

    override suspend fun applyForTopic(
        topic_id: String,
        student: User
    ): DataResult<Topic> = dbQuery {
        try {
            TopicApplications.insert { row ->
                row[studentId] = student.id
                row[topicId] = topic_id
            }
            // Success
            getTopicById(topic_id)
        } catch (e: Exception) {
            DataResult.Error("Failed to apply to topic $topic_id for user ${student.id} : ${e.message}")
        }
    }

    override suspend fun processUserApplication(application: TopicApplication): DataResult<Topic> = dbQuery {
        try {
            when (application.status) {
                ApplicationStatus.ACCEPTED -> acceptStudent(application)
                ApplicationStatus.DENIED -> denyStudent(application)
                ApplicationStatus.PENDING -> DataResult.Error("A jelentkezés státusza nem módosítható erre.")
            }
        } catch (e: Exception) {
            DataResult.Error("Processing application for ${application.student.id} failed on topic ${application.topicId}: ${e.message}")
        }
    }

    private suspend fun acceptStudent(application: TopicApplication): DataResult<Topic> {
        val topicUpdated = Topics.update({
            (Topics.id eq application.topicId) and (Topics.status eq TopicStatus.AVAILABLE.toString())
        }) {
            it[studentId] = application.student.id
            it[status] = TopicStatus.TAKEN.toString()
        }
        if (topicUpdated == 0) {
            val topicExists = Topics
                .select(Topics.id)
                .where { Topics.id eq application.topicId }
                .singleOrNull() != null
            return DataResult.Error(
                if (topicExists) "A téma már foglalt." else "Nem található ilyen téma."
            )
        }

        val consId = Topics
            .select(Topics.consultantId)
            .where { Topics.id eq application.topicId }
            .map { it[Topics.consultantId] }
            .single()

        val studentUpdated = Users.update({
            (Users.id eq application.student.id) and Users.appliedTopicId.isNull()
        }) {
            it[appliedTopicId] = application.topicId
            it[consultantId] = consId
        }
        if (studentUpdated == 0) {
            TransactionManager.current().rollback()
            val studentExists = Users
                .select(Users.id)
                .where { Users.id eq application.student.id }
                .singleOrNull() != null
            return DataResult.Error(
                if (studentExists) "A hallgatónak már van témája." else "Nem található ilyen hallgató."
            )
        }

        val applicationUpdated = TopicApplications.update({
            (TopicApplications.topicId eq application.topicId) and
                (TopicApplications.studentId eq application.student.id)
        }) {
            it[status] = ApplicationStatus.ACCEPTED.toString()
        }
        if (applicationUpdated == 0) {
            TransactionManager.current().rollback()
            return DataResult.Error("Nem található ilyen jelentkezés.")
        }

        TopicApplications.update({
            (TopicApplications.topicId eq application.topicId) and
                (TopicApplications.studentId neq application.student.id)
        }) {
            it[status] = ApplicationStatus.DENIED.toString()
        }

        TopicApplications.update({
            (TopicApplications.topicId neq application.topicId) and
                (TopicApplications.studentId eq application.student.id)
        }) {
            it[status] = ApplicationStatus.DENIED.toString()
        }

        return getTopicById(application.topicId)
    }

    private suspend fun denyStudent(application: TopicApplication): DataResult<Topic> {
        val holderId = Topics
            .select(Topics.studentId)
            .where { Topics.id eq application.topicId }
            .singleOrNull()
            ?.get(Topics.studentId)

        TopicApplications.update({
            (TopicApplications.topicId eq application.topicId) and
                (TopicApplications.studentId eq application.student.id)
        }) {
            it[status] = ApplicationStatus.DENIED.toString()
        }

        if (holderId != null && holderId == application.student.id) {
            Topics.update({ Topics.id eq application.topicId }) {
                it[studentId] = null
                it[status] = TopicStatus.AVAILABLE.toString()
            }
            Users.update({ Users.id eq application.student.id }) {
                it[appliedTopicId] = null
                it[consultantId] = null
            }
        }

        return getTopicById(application.topicId)
    }
}
