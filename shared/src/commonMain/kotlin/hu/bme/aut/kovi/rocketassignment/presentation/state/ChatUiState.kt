package hu.bme.aut.kovi.rocketassignment.presentation.state

import hu.bme.aut.kovi.rocketassignment.domain.models.ChatMessage
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatPartner

data class ChatUiState(
    val isLoading: Boolean = false,
    val isMessagesLoading: Boolean = false,
    val selectedPartner: ChatPartner? = null,
    val inboxPartners: List<ChatPartner> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val error: String? = null,
    val isSending: Boolean = false
)