package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class ChatEvent {
    @Serializable
    @SerialName("MESSAGE")
    data class Message(val message: ChatMessage) : ChatEvent()

    @Serializable
    @SerialName("READ")
    data class Read(val readerId: String, val partnerId: String) : ChatEvent()
}
