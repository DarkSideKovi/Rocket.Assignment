package hu.bme.aut.kovi.rocketassignment.database.exposedtables

import org.jetbrains.exposed.v1.core.Table

object Users : Table("users") {
    val id = varchar("id", 36)
    val name = varchar("name", 255)
    val email = varchar("email", 255).uniqueIndex()
    val password = varchar("password", 255)
    val role = varchar("role", 50) // 'STUDENT' ~ 'CONSULTANT'

    // Consultant specific field
    val department = varchar("department", 255).nullable()

    // Student specific fields
    val appliedTopicId = varchar("applied_topic_id", 36).nullable()
    val consultantId = varchar("consultant_id", 36).references(id).nullable()

    override val primaryKey = PrimaryKey(id)
}