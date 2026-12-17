package hu.bme.aut.kovi.rocketassignment.database.exposedtables

import org.jetbrains.exposed.v1.core.Table

object TopicApplications : Table("pending_topic_applications") {
    val topicId = varchar("topic_id", 36)
    val studentId = varchar("student_id", 36)
    val status = varchar("status", 50).default("PENDING")

    override val primaryKey = PrimaryKey(topicId, studentId, name = "PK_TopicApplication_topic_student")
}