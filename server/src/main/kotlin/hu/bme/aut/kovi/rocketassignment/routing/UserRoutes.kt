package hu.bme.aut.kovi.rocketassignment.routing

import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.LoginRequest
import hu.bme.aut.kovi.rocketassignment.domain.repository.UserRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.userRouting(
    userRepository: UserRepository
) {
    route("/users") {

        get("/{userId}") {
            val userId = call.parameters["userId"]
                ?: return@get call.respondText("Missing parameter: userId.", status = HttpStatusCode.BadRequest)
            when (val result = userRepository.getUserProfile(userId)) {
                is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is DataResult.Error -> {
                    val status = if (result.message.startsWith("No user with ID")) {
                        HttpStatusCode.NotFound
                    } else {
                        HttpStatusCode.InternalServerError
                    }
                    call.respondText(result.message, status = status)
                }
                is DataResult.Loading -> Unit
            }
        }

        get("/appliedStudents/{consultantId}") {
            val consId = call.parameters["consultantId"]
                ?: return@get call.respondText("Missing parameter: consultantId.", status = HttpStatusCode.BadRequest)
            when (val result = userRepository.getAppliedStudents(consId)) {
                is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                is DataResult.Loading -> Unit
            }
        }

        post("/login") {
            try {
                val request = call.receive<LoginRequest>()
                when (val result = userRepository.loginUser(request.userName, request.password)) {
                    is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                    is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.Unauthorized)
                    is DataResult.Loading -> Unit
                }

            } catch (e: Exception) {
                call.respondText(
                    "Bad request: ${e.localizedMessage}",
                    status = HttpStatusCode.BadRequest
                )
            }
        }
    }
}