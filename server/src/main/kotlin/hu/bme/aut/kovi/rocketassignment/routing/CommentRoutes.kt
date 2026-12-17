package hu.bme.aut.kovi.rocketassignment.routing

import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Comment
import hu.bme.aut.kovi.rocketassignment.domain.models.TargetType
import hu.bme.aut.kovi.rocketassignment.domain.repository.CommentRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.Routing
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
fun Route.commentRouting(
    commentRepository: CommentRepository
) {
    route("/comment") {

        // Ex.: /api/comment/comment_1?type=TASK
        get("/{targetId}") {
            val targetId = call.parameters["targetId"]
                ?: return@get call.respondText("Missing parameter: targetId", status = HttpStatusCode.BadRequest)
            val type = call.request.queryParameters["type"]
                ?: return@get call.respondText("Missing parameter: type", status = HttpStatusCode.BadRequest)

            when (val result = commentRepository.getCommentsForTarget(targetId, TargetType.valueOf(type))) {
                is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                is DataResult.Loading -> Unit
            }
        }

        post("/create") {
            try {
                val comment = call.receive<Comment>()
                when (val result = commentRepository.addComment(comment)) {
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

        delete("/{commentId}") {
            val commentId = call.parameters["commentId"]
                ?: return@delete call.respondText("Missing parameter: commentId", status = HttpStatusCode.BadRequest)
            when (val result = commentRepository.deleteComment(commentId)) {
                is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                is DataResult.Loading -> Unit
            }
        }
    }
}