package hu.bme.aut.kovi.rocketassignment

import hu.bme.aut.kovi.rocketassignment.chat.ChatSessionRegistry
import hu.bme.aut.kovi.rocketassignment.database.DatabaseFactory
import hu.bme.aut.kovi.rocketassignment.domain.repository.CalendarRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.CommentRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.TaskRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.TopicRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.UserRepository
import hu.bme.aut.kovi.rocketassignment.plugins.configureDI
import hu.bme.aut.kovi.rocketassignment.routing.calendarRouting
import hu.bme.aut.kovi.rocketassignment.routing.chatRouting
import hu.bme.aut.kovi.rocketassignment.routing.commentRouting
import hu.bme.aut.kovi.rocketassignment.routing.taskRouting
import hu.bme.aut.kovi.rocketassignment.routing.topicRouting
import hu.bme.aut.kovi.rocketassignment.routing.userRouting
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.http.content.staticFiles
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSockets
import kotlinx.serialization.json.Json
import org.koin.ktor.ext.inject
import java.io.File

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    DatabaseFactory.init()
    configureDI()

    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }

    install(WebSockets) {
        pingPeriodMillis = 15_000L
        timeoutMillis = 30_000L
    }

    val chatRepository by inject<ChatRepository>()
    val chatSessions by inject<ChatSessionRegistry>()
    val topicRepository by inject<TopicRepository>()
    val userRepository by inject<UserRepository>()
    val taskRepository by inject<TaskRepository>()
    val commentRepository by inject<CommentRepository>()
    val calendarRepository by inject<CalendarRepository>()

    routing {
        staticFiles("/uploads", File("uploads"))

        route("/api") {
            chatRouting(chatRepository, chatSessions)
            topicRouting(topicRepository)
            userRouting(userRepository)
            taskRouting(taskRepository)
            commentRouting(commentRepository)
            calendarRouting(calendarRepository)
        }
    }
}