package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.datetime.Instant
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PolymorphicJsonTest {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun studentRoundTripKeepsType() {
        val user: User = Student("s1", "Anna", "anna@bme.hu")
        val text = json.encodeToString(User.serializer(), user)

        assertTrue(text.contains("\"type\":\"STUDENT\""))
        val decoded = json.decodeFromString(User.serializer(), text)
        assertEquals(user, decoded)
        assertTrue(decoded is Student)
    }

    @Test
    fun readEventDecodesFromTypeField() {
        val text = """{"type":"READ","readerId":"s1","partnerId":"c1"}"""
        val decoded = json.decodeFromString(ChatEvent.serializer(), text)

        assertEquals(ChatEvent.Read("s1", "c1"), decoded)
    }

    @Test
    fun messageEventKeepsNestedMessageType() {
        val event: ChatEvent = ChatEvent.Message(
            ChatMessage.TextMessage(
                id = "m1",
                senderId = "s1",
                receiverId = "c1",
                timestamp = Instant.parse("2026-05-01T10:00:00Z"),
                text = "Szia"
            )
        )
        val text = json.encodeToString(ChatEvent.serializer(), event)

        assertTrue(text.contains("\"type\":\"MESSAGE\""))
        assertTrue(text.contains("\"type\":\"TEXT\""))
		
		val decoded = json.decodeFromString(ChatEvent.serializer(), text)
        assertEquals(event, decoded)
    }
}	