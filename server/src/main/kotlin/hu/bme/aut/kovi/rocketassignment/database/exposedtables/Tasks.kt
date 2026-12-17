package hu.bme.aut.kovi.rocketassignment.database.exposedtables

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.datetime

object Tasks : Table("tasks") {
    val id = varchar("id", 36)
    val topicId = varchar("topic_id", 36).references(Topics.id)
    val title = varchar("title", 255)
    val description = text("description")
    val deadline = datetime("deadline")
    val status = varchar("status", 50).default("OPEN")
    val score = integer("score").nullable()
    val maxScore = integer("max_score")

    override val primaryKey = PrimaryKey(id)
}