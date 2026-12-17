package hu.bme.aut.kovi.rocketassignment.database.exposedtables

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.datetime

object Documents : Table("documents") {
    val id = varchar("id", 36)
    val uploaderId = varchar("uploader_id", 36).references(Users.id)
    val taskId = varchar("task_id", 36).references(Tasks.id).nullable()
    val fileName = varchar("file_name", 255)
    val fileUrl = varchar("file_url", 512)
    val uploadDate = datetime("upload_date")
    val score = integer("score").nullable()

    override val primaryKey = PrimaryKey(id)
}