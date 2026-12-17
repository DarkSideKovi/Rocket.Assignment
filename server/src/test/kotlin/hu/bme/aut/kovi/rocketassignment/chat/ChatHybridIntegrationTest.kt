package hu.bme.aut.kovi.rocketassignment

import hu.bme.aut.kovi.rocketassignment.chat.ChatSessionRegistry
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatEvent
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatMessage
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatPartner
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatRepository
import hu.bme.aut.kovi.rocketassignment.routing.chatRouting
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

class ChatHybridIntegrationTest {

    @Test
    fun missingUserIdIsRejected() = testApplication {
        application { chatTestModule() }
        val http = chatClient()

        http.webSocket("/api/chat/ws") {
            val reason = withTimeout(5.seconds) { closeReason.await() }
            assertNotNull(reason)
            assertEquals(CloseReason.Codes.CANNOT_ACCEPT, reason.knownReason)
            assertEquals("Missing userId", reason.message)
        }
    }

    @Test
    fun restMessageSendPushesChatEvent() = testApplication {
        application { chatTestModule() }
        val http = chatClient()
        val message: ChatMessage = ChatMessage.TextMessage(
            id = "m1",
            senderId = "consultant-1",
            receiverId = "student-1",
            timestamp = Instant.parse("2026-05-01T10:00:00Z"),
            text = "Szia"
        )

        http.webSocket("/api/chat/ws?userId=student-1") {
            val response = http.post("/api/chat/messages/student-1?authorId=consultant-1") {
                contentType(ContentType.Application.Json)
                setBody(message)
            }
            assertEquals(HttpStatusCode.Created, response.status)

            val frame = withTimeout(5.seconds) { incoming.receive() }
            val text = assertIs<Frame.Text>(frame)
            val event = chatJson.decodeFromString(ChatEvent.serializer(), text.readText())
            assertEquals(ChatEvent.Message(message), event)
        }
    }

    @Test
    fun restReadReceiptPushesChatEvent() = testApplication {
        application { chatTestModule() }
        val http = chatClient()

        http.webSocket("/api/chat/ws?userId=student-1") {
            val response = http.post("/api/chat/read/consultant-1?authorId=student-1")
            assertEquals(HttpStatusCode.OK, response.status)

            val frame = withTimeout(5.seconds) { incoming.receive() }
            val text = assertIs<Frame.Text>(frame)
            val event = chatJson.decodeFromString(ChatEvent.serializer(), text.readText())
            assertEquals(ChatEvent.Read(readerId = "student-1", partnerId = "consultant-1"), event)
        }
    }
}

private val chatJson = Json {
    prettyPrint = true
    isLenient = true
    ignoreUnknownKeys = true
}

private fun Application.chatTestModule() {
    install(io.ktor.server.plugins.contentnegotiation.ContentNegotiation) {
        json(chatJson)
    }
    install(io.ktor.server.websocket.WebSockets) {
        pingPeriodMillis = 15_000L
        timeoutMillis = 30_000L
    }
    routing {
        route("/api") {
            chatRouting(FakeChatRepository(), ChatSessionRegistry())
        }
    }
}

private fun ApplicationTestBuilder.chatClient() = createClient {
    install(io.ktor.client.plugins.websocket.WebSockets)
    install(io.ktor.client.plugins.contentnegotiation.ContentNegotiation) {
        json(chatJson)
    }
}

private class FakeChatRepository : ChatRepository {
    override suspend fun getMessages(authorId: String, partnerId: String, amount: Int): DataResult<List<ChatMessage>> =
        DataResult.Success(emptyList())

    override suspend fun sendMessage(authorId: String, recipientId: String, message: ChatMessage): DataResult<Unit> =
        DataResult.Success(Unit)

    override suspend fun getPartners(userId: String): DataResult<List<ChatPartner>> =
        DataResult.Success(emptyList())

    override suspend fun markIncomingRead(userId: String, partnerId: String): DataResult<Unit> =
        DataResult.Success(Unit)
}
