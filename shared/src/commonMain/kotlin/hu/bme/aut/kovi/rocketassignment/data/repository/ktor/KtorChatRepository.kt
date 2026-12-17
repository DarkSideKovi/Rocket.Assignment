package hu.bme.aut.kovi.rocketassignment.data.repository.ktor

import hu.bme.aut.kovi.rocketassignment.data.network.ServerIPString
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatMessage
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatPartner
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatRepository
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class KtorChatRepository(
    private val client: HttpClient
) : ChatRepository {

    private val baseUrl = "http://$ServerIPString:8080/api/chat"

    override suspend fun getMessages(
        authorId: String,
        partnerId: String,
        amount: Int
    ): DataResult<List<ChatMessage>> {
        return try {
            // GET /api/chat/messages/{partnerId}?authorId=s3&amount=20
            val response = client.get("$baseUrl/messages/$partnerId") {
                parameter("authorId", authorId)
                parameter("amount", amount)
            }

            if (response.status == HttpStatusCode.OK) {
                val messages = response.body<List<ChatMessage>>()
                DataResult.Success(messages)
            } else {
                DataResult.Error("Szerver hiba: ${response.status.description}")
            }
        } catch (e: Exception) {
            DataResult.Error("Hálózati hiba: ${e.message}")
        }
    }

    override suspend fun sendMessage(
        authorId: String,
        recipientId: String,
        message: ChatMessage
    ): DataResult<Unit> {
        return try {
            // POST /api/chat/messages/{partnerId}?authorId=s3
            val response = client.post("$baseUrl/messages/$recipientId") {
                parameter("authorId", authorId)
                contentType(ContentType.Application.Json)
                setBody(message)
            }

            if (response.status == HttpStatusCode.Created) {
                DataResult.Success(Unit)
            } else {
                DataResult.Error("Nem sikerült elküldeni az üzenetet: ${response.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Küldési hiba: ${e.message}")
        }
    }

    override suspend fun getPartners(userId: String): DataResult<List<ChatPartner>> {
        return try {
            // GET /api/chat/partners/{userId}
            val response = client.get("$baseUrl/partners/$userId")

            if (response.status == HttpStatusCode.OK) {
                val partners = response.body<List<ChatPartner>>()
                DataResult.Success(partners)
            } else {
                DataResult.Error("Szerver hiba a partnerek letöltésekor: ${response.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Hálózati hiba: ${e.message}")
        }
    }

    override suspend fun markIncomingRead(userId: String, partnerId: String): DataResult<Unit> {
        return try {
            val response = client.post("$baseUrl/read/$partnerId") {
                parameter("authorId", userId)
            }
            if (response.status == HttpStatusCode.OK) {
                /* Implement UI elements later */
                DataResult.Success(Unit)
            } else {
                DataResult.Error("Nem sikerült olvasottnak jelölni: ${response.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Hálózati hiba: ${e.message}")
        }
    }
}