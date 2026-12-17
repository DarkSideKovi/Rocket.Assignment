package hu.bme.aut.kovi.rocketassignment.routing

import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Document
import hu.bme.aut.kovi.rocketassignment.domain.models.Task
import hu.bme.aut.kovi.rocketassignment.domain.repository.TaskRepository
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.http.content.streamProvider
import io.ktor.server.http.content.staticFiles
import io.ktor.server.request.receive
import io.ktor.server.request.receiveMultipart
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.utils.io.toByteArray
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

fun Route.taskRouting(
    taskRepository: TaskRepository
) {
    route("/task") {

        get("/all") {
            when (val result = taskRepository.getAllTasks()) {
                is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                is DataResult.Loading -> Unit
            }
        }

        get("/{taskId}") {
            val taskId = call.parameters["taskId"]
                ?: return@get call.respondText("Missing parameter: taskId. Use /all for retrieving all tasks.", status = HttpStatusCode.BadRequest)
            when (val result = taskRepository.getTaskById(taskId)) {
                is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is DataResult.Error -> {
                    val status = if (result.message.startsWith("No task with id")) {
                        HttpStatusCode.NotFound
                    } else {
                        HttpStatusCode.InternalServerError
                    }
                    call.respondText(result.message, status = status)
                }
                is DataResult.Loading -> Unit
            }
        }

        get("/user/{userId}") {
            val userId = call.parameters["userId"]
                ?: return@get call.respondText("Missing parameter: userId.", status = HttpStatusCode.BadRequest)
            when (val result = taskRepository.getTasksForUser(userId)) {
                is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                is DataResult.Loading -> Unit
            }
        }

        get("/topic/{topicId}") {
            val topicId = call.parameters["topicId"]
                ?: return@get call.respondText("Missing parameter: topicId.", status = HttpStatusCode.BadRequest)
            when (val result = taskRepository.getTasksForTopic(topicId)) {
                is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                is DataResult.Loading -> Unit
            }
        }

        post("/create") {
            try {
                val request = call.receive<Task>()
                when (val result = taskRepository.createTask(request)) {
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

        patch("/update") {
            try {
                val request = call.receive<Task>()
                when (val result = taskRepository.updateTask(request)) {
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

        post("/upload") {
            val multipartData = call.receiveMultipart()

            var document: Document? = null
            var originalFileName = ""
            var fileBytes: ByteArray? = null

            val jsonParser = Json { ignoreUnknownKeys = true }

            multipartData.forEachPart { part ->
                when (part) {
                    is PartData.FormItem -> {
                        if (part.name == "document") {
                            document = jsonParser.decodeFromString<Document>(part.value)
                            call.application.environment.log.info("Document found!")
                        } else if (part.name == "file") {
                            call.application.environment.log.warn("File received as FormItem. Possible data loss.")
                            originalFileName = document?.fileName ?: "unknown_file"
                            fileBytes = part.value.toByteArray()
                        }

                    }
                    is PartData.FileItem -> {
                        originalFileName = part.originalFileName ?: "unknown_file"
                        fileBytes = part.provider().toByteArray()
                        call.application.environment.log.info("Read file bytes.")
                    }
                    else -> {
                        call.application.environment.log.warn("Unknown PartData type received: Name: ${part.name}, Type: ${part::class.simpleName}")
                    }
                }
            }

            multipartData.forEachPart { it.dispose() }

            if (fileBytes != null && document != null) {
                val uniqueFileName = "${UUID.randomUUID()}_$originalFileName"
                call.application.environment.log.info("Unique file name: $uniqueFileName")

                val uploadDir = File("./uploads/tasks")
                if (!uploadDir.exists()) uploadDir.mkdirs()

                val file = File(uploadDir, uniqueFileName)
                file.writeBytes(fileBytes)

                call.application.environment.log.info("File uploaded.")

                val downloadUrl = "./uploads/tasks/$uniqueFileName"
                val newDocument = document.copy( fileName = uniqueFileName, fileUrl = downloadUrl )

                call.application.environment.log.info("Calling db.")

                when (val result = taskRepository.uploadTaskAttachment(newDocument, fileBytes)) {
                    is DataResult.Success -> {
                        call.respond(HttpStatusCode.Created, result.data)
                    }
                    is DataResult.Error -> {
                        file.delete()
                        call.respondText(
                            "Adatbázis hiba: ${result.message}",
                            status = HttpStatusCode.InternalServerError
                        )
                    }
                    is DataResult.Loading -> Unit
                }
            } else {
                call.respond(HttpStatusCode.BadRequest, "Hiányzó fájl vagy taskId!")
            }
        }

    }
}