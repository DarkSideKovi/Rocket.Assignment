package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("LOGINREQUEST")
data class LoginRequest(
    val userName: String,
    val password: String
)