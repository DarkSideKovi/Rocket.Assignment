package hu.bme.aut.kovi.rocketassignment.chat

import hu.bme.aut.kovi.rocketassignment.domain.models.ChatEvent
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketExtension
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChatSessionRegistryTest {

    @Test
    fun broadcastReachesEverySocketOfThatUser() = runBlocking {
        val registry = ChatSessionRegistry()
        val first = FakeSocket()
        val second = FakeSocket()
        registry.join("student-1", first)
        registry.join("student-1", second)

        registry.broadcast("student-1", ChatEvent.Read("student-1", "consultant-9"))

        val expected = """{"type":"READ","readerId":"student-1","partnerId":"consultant-9"}"""
        assertEquals(expected, (first.outgoing.tryReceive().getOrThrow() as Frame.Text).readText())
        assertEquals(expected, (second.outgoing.tryReceive().getOrThrow() as Frame.Text).readText())
    }

    @Test
    fun leaveStopsBroadcastToThatSocket() = runBlocking {
        val registry = ChatSessionRegistry()
        val first = FakeSocket()
        val second = FakeSocket()
        val other = FakeSocket()
        registry.join("student-1", first)
        registry.join("student-1", second)
        registry.join("student-2", other)

        registry.leave("student-1", first)
        registry.broadcast("student-1", ChatEvent.Read("student-1", "consultant-9"))

        val expected = """{"type":"READ","readerId":"student-1","partnerId":"consultant-9"}"""
        assertTrue(first.outgoing.tryReceive().isFailure)
        assertTrue(other.outgoing.tryReceive().isFailure)
        assertEquals(expected, (second.outgoing.tryReceive().getOrThrow() as Frame.Text).readText())
    }
}

private class FakeSocket : WebSocketSession {
    private val scope = CoroutineScope(Dispatchers.Unconfined)
    override val coroutineContext = scope.coroutineContext
    override var masking = false
    override var maxFrameSize = Long.MAX_VALUE
    override val incoming: ReceiveChannel<Frame> = Channel()
    override val outgoing: Channel<Frame> = Channel(Channel.UNLIMITED)
    override val extensions = emptyList<WebSocketExtension<*>>()
    override suspend fun flush() = Unit
    override fun terminate() = Unit
}