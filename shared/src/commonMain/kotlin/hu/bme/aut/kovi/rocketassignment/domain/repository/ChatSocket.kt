package hu.bme.aut.kovi.rocketassignment.domain.repository

import hu.bme.aut.kovi.rocketassignment.domain.models.ChatEvent
import kotlinx.coroutines.flow.Flow

sealed interface ChatSocketSignal {
    data object Connected : ChatSocketSignal
    data class Event(val event: ChatEvent) : ChatSocketSignal
}

interface ChatSocket {
    fun connect(userId: String): Flow<ChatSocketSignal>
}
