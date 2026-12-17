package hu.bme.aut.kovi.rocketassignment.database.exposedtables

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.datetime

object Comments : Table("comments") {
    val id = varchar("id", 36)
    val authorId = varchar("author_id", 36).references(Users.id)
    val targetId = varchar("target_id", 36)
    val targetType = varchar("target_type", 50) // 'DOCUMENT' ~ 'TASK'
    val content = text("content")
    val timestamp = datetime("timestamp")

    override val primaryKey = PrimaryKey(id)
}