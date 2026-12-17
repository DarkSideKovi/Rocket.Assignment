package hu.bme.aut.kovi.rocketassignment.chat

import hu.bme.aut.kovi.rocketassignment.domain.models.ChatEvent
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.send
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

class ChatSessionRegistry {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }
    private val sessions = ConcurrentHashMap<String, MutableSet<WebSocketSession>>()
    private val sendLocks = ConcurrentHashMap<WebSocketSession, Mutex>()

    fun join(userId: String, session: WebSocketSession) {
        sessions.computeIfAbsent(userId) { ConcurrentHashMap.newKeySet() }.add(session)
        sendLocks.computeIfAbsent(session) { Mutex() }
    }

    fun leave(userId: String, session: WebSocketSession) {
        sessions[userId]?.remove(session)
        if (sessions[userId].isNullOrEmpty()) sessions.remove(userId)
        sendLocks.remove(session)
    }

    suspend fun broadcast(userId: String, event: ChatEvent) {
        val frame = Frame.Text(json.encodeToString(ChatEvent.serializer(), event))
        val targets = sessions[userId]?.toList().orEmpty()
        for (session in targets) {
            val lock = sendLocks[session] ?: continue
            try {
                lock.withLock { session.send(frame) }
            } catch (_: Exception) {
                leave(userId, session)
            }
        }
    }
}
