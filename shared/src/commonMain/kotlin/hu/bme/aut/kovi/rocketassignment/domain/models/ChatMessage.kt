package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
@OptIn(ExperimentalUuidApi::class)
sealed class ChatMessage {
    abstract val id: String
    abstract val senderId: String
    abstract val receiverId: String
    abstract val timestamp: Instant

    @Serializable
    @SerialName("TEXT")
    data class TextMessage(
        override val id: String = Uuid.random().toString(),
        override val senderId: String,
        override val receiverId: String,
        override val timestamp: Instant,
        val text: String
    ) : ChatMessage()

    @Serializable
    @SerialName("EVENT_REFERENCE")
    data class EventReferenceMessage(
        override val id: String = Uuid.random().toString(),
        override val senderId: String,
        override val receiverId: String,
        override val timestamp: Instant,
        val appointmentId: String
    ) : ChatMessage()
}