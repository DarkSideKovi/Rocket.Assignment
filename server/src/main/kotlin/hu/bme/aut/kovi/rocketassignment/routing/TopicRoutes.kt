package hu.bme.aut.kovi.rocketassignment.routing

import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicApplication
import hu.bme.aut.kovi.rocketassignment.domain.repository.TopicRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
fun Route.topicRouting(
    topicRepository: TopicRepository
) {
    route("/topic") {

        get("/all") {
            when (val result = topicRepository.getTopics()) {
                is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                is DataResult.Loading -> Unit
            }
        }

        get("/{topicId}") {
            val topicId = call.parameters["topicId"]
                ?: return@get call.respondText("Missing parameter: topicId. Use /all for retrieving all topics.", status = HttpStatusCode.BadRequest)
            when (val result = topicRepository.getTopicById(topicId)) {
                is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is DataResult.Error -> {
                    val status = if (result.message.startsWith("No topic with ID")) {
                        HttpStatusCode.NotFound
                    } else {
                        HttpStatusCode.InternalServerError
                    }
                    call.respondText(result.message, status = status)
                }
                is DataResult.Loading -> Unit
            }
        }

        post("/apply/{userId}") {
            try {
                val application = call.receive<TopicApplication>()
                when (val result = topicRepository.processUserApplication(application)) {
                    is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                    is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                    is DataResult.Loading -> Unit
                }
            } catch (e: Exception) {
                call.respondText(
                    "Bad request: ${e.message}",
                    status = HttpStatusCode.BadRequest
                )
            }
        }

        post("/apply") {
            try {
                val applicationDto = call.receive<TopicApplication>()
                when (val result = topicRepository.applyForTopic(applicationDto.topicId, applicationDto.student)) {
                    is DataResult.Success -> call.respond(HttpStatusCode.Created, result.data)
                    is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                    is DataResult.Loading -> Unit
                }
            } catch (e: Exception) {
                call.respondText(
                    "Bad request: ${e.message}",
                    status = HttpStatusCode.BadRequest
                )
            }
        }

        post("/add") {
            try {
                val topic = call.receive<Topic>()
                when (val result = topicRepository.createTopic(topic)) {
                    is DataResult.Success -> call.respond(HttpStatusCode.Created, result.data)
                    is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                    is DataResult.Loading -> Unit
                }
            } catch (e: Exception) {
                call.respondText(
                    "Bad request: ${e.message}",
                    status = HttpStatusCode.BadRequest
                )
            }
        }

        put("/modify") {
            try {
                val topic = call.receive<Topic>()
                when (val result = topicRepository.updateTopic(topic)) {
                    is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                    is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                    is DataResult.Loading -> Unit
                }
            } catch (e: Exception) {
                call.respondText(
                    "Bad request: ${e.message}",
                    status = HttpStatusCode.BadRequest
                )
            }
        }
    }
}