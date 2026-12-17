package hu.bme.aut.kovi.rocketassignment.database.exposedtables

import org.jetbrains.exposed.v1.core.Table

object Topics : Table("topics") {
    val id = varchar("id", 36)
    val consultantId = varchar("consultant_id", 36).references(Users.id)
    val studentId = varchar("student_id", 36).references(Users.id).nullable()
    val title = varchar("title", 255)
    val description = text("description")
    val status = varchar("status", 50).default("AVAILABLE")
    val category = varchar("category", 255).nullable()
    val subject = varchar("subject", 255)
    val finalGrade = integer("final_grade").nullable()

    override val primaryKey = PrimaryKey(id)
}