package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class User {
    abstract val id: String
    abstract val name: String
    abstract val email: String
}

@Serializable
@SerialName("STUDENT")
data class Student(
    override val id: String,
    override val name: String,
    override val email: String,
    val appliedTopicId: String? = null,
    val consultantId: String? = null
) : User()

@Serializable
@SerialName("CONSULTANT")
data class Consultant(
    override val id: String,
    override val name: String,
    override val email: String,
    val department: String
) : User()