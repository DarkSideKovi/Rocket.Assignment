package hu.bme.aut.kovi.rocketassignment.data.repository.ktor

import hu.bme.aut.kovi.rocketassignment.data.network.ServerIPString
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatEvent
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatSocket
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatSocketSignal
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.http.encodeURLParameter
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.isActive
import kotlinx.serialization.json.Json

class KtorChatSocket(
    private val client: HttpClient
) : ChatSocket {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }
    private val RECONNECT_DELAY_MS = 2_000L

    override fun connect(userId: String): Flow<ChatSocketSignal> = channelFlow {
        val url = "ws://$ServerIPString:8080/api/chat/ws?userId=${userId.encodeURLParameter()}"
        while (isActive) {
            try {
                client.webSocket(url) {
                    this@channelFlow.send(ChatSocketSignal.Connected)
                    for (frame in incoming) {
                        if (frame !is Frame.Text) continue
                        val event = try {
                            json.decodeFromString(ChatEvent.serializer(), frame.readText())
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            continue
                        }
                        this@channelFlow.send(ChatSocketSignal.Event(event))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
            if (isActive) delay(RECONNECT_DELAY_MS)
        }
    }
}
