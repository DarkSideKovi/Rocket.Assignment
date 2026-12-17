package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class ChatPartner(
    val partner: User,
    val lastMessage: ChatMessage?,
    val unreadCount: Int = 0,
    val isOnline: Boolean = false
)