package hu.bme.aut.kovi.rocketassignment.database.exposedtables

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.datetime

object Consultations : Table("consultations") {
    val id = varchar("id", 36)
    val title = varchar("title", 255)
    val consultantId = varchar("consultant_id", 36).references(Users.id)
    val studentId = varchar("student_id", 36).references(Users.id).nullable()
    val startTime = datetime("start_time")
    val endTime = datetime("end_time")
    val location = varchar("location", 255)

    override val primaryKey = PrimaryKey(id)
}