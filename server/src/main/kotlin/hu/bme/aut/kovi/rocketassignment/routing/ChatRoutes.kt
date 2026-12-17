package hu.bme.aut.kovi.rocketassignment.routing

import hu.bme.aut.kovi.rocketassignment.chat.ChatSessionRegistry
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatEvent
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatMessage
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.websocket.WebSocketServerSession
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.CloseReason
import io.ktor.websocket.close

fun Route.chatRouting(
    chatRepository: ChatRepository,
    chatSessions: ChatSessionRegistry
) {
    route("/chat") {

        webSocket("/ws") {
            val session = this as WebSocketServerSession
            val userId = session.call.request.queryParameters["userId"]
            if (userId.isNullOrBlank()) {
                close(CloseReason(CloseReason.Codes.CANNOT_ACCEPT, "Missing userId"))
                return@webSocket
            }
            chatSessions.join(userId, session)
            try {
                for (frame in incoming) {
                    // The client keeps the socket open and does not send chat frames.
                }
            } finally {
                chatSessions.leave(userId, session)
            }
        }

        // Ex.: GET /api/chat/messages/c2?authorId=s3&amount=20
        get("/messages/{partnerId}") {
            val partnerId = call.parameters["partnerId"]
                ?: return@get call.respondText("Missing parameter: partnerId", status = HttpStatusCode.BadRequest)
            val authorId = call.request.queryParameters["authorId"]
                ?: return@get call.respondText("Missing parameter: authorId", status = HttpStatusCode.BadRequest)
            val amount = call.request.queryParameters["amount"]?.toIntOrNull() ?: 20

            when (val result = chatRepository.getMessages(authorId, partnerId, amount)) {
                is DataResult.Success -> {
                    chatSessions.broadcast(authorId, ChatEvent.Read(authorId, partnerId))
                    call.respond(HttpStatusCode.OK, result.data)
                }
                is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                is DataResult.Loading -> Unit
            }
        }

        // Ex.: POST /api/chat/messages/c2?authorId=s3
        post("/messages/{partnerId}") {
            val partnerId = call.parameters["partnerId"]
                ?: return@post call.respondText("Missing parameter: partnerId", status = HttpStatusCode.BadRequest)
            val authorId = call.request.queryParameters["authorId"]
                ?: return@post call.respondText("Missing parameter: authorId", status = HttpStatusCode.BadRequest)

            val message = try {
                call.receive<ChatMessage>()
            } catch (e: Exception) {
                return@post call.respondText("Wrong JSON format: ${e.message}", status = HttpStatusCode.BadRequest)
            }

            when (val result = chatRepository.sendMessage(authorId, partnerId, message)) {
                is DataResult.Success -> {
                    val event = ChatEvent.Message(message)
                    chatSessions.broadcast(message.senderId, event)
                    if (message.receiverId != message.senderId) {
                        chatSessions.broadcast(message.receiverId, event)
                    }
                    call.respond(HttpStatusCode.Created, "Message saved")
                }
                is DataResult.Error ->
                    call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                is DataResult.Loading -> Unit
            }
        }

        // Ex.: POST /api/chat/read/c2?authorId=s3
        post("/read/{partnerId}") {
            val partnerId = call.parameters["partnerId"]
                ?: return@post call.respondText("Missing parameter: partnerId", status = HttpStatusCode.BadRequest)
            val authorId = call.request.queryParameters["authorId"]
                ?: return@post call.respondText("Missing parameter: authorId", status = HttpStatusCode.BadRequest)

            when (val result = chatRepository.markIncomingRead(authorId, partnerId)) {
                is DataResult.Success -> {
                    chatSessions.broadcast(authorId, ChatEvent.Read(authorId, partnerId))
                    call.respond(HttpStatusCode.OK)
                }
                is DataResult.Error ->
                    call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                is DataResult.Loading -> Unit
            }
        }

        // Ex.: GET /api/chat/partners/c2
        get("/partners/{userId}") {
            val userId = call.parameters["userId"] ?: return@get call.respondText(
                "Missing parameter: userId",
                status = HttpStatusCode.BadRequest
            )

            when (val result = chatRepository.getPartners(userId)) {
                is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                is DataResult.Loading -> Unit
            }
        }
    }
}