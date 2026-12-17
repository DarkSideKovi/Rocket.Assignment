package hu.bme.aut.kovi.rocketassignment.plugins

import hu.bme.aut.kovi.rocketassignment.chat.ChatSessionRegistry
import hu.bme.aut.kovi.rocketassignment.domain.repository.CalendarRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.CommentRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.TaskRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.TopicRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.UserRepository
import hu.bme.aut.kovi.rocketassignment.repository.MySQLCalendarRepository
import hu.bme.aut.kovi.rocketassignment.repository.MySQLChatRepository
import hu.bme.aut.kovi.rocketassignment.repository.MySQLCommentRepository
import hu.bme.aut.kovi.rocketassignment.repository.MySQLTaskRepository
import hu.bme.aut.kovi.rocketassignment.repository.MySQLTopicRepository
import hu.bme.aut.kovi.rocketassignment.repository.MySQLUserRepository
import io.ktor.server.application.Application
import io.ktor.server.application.install
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import org.koin.logger.SLF4JLogger

val serverModule = module {
    single<ChatRepository> { MySQLChatRepository() }
    single<ChatSessionRegistry> { ChatSessionRegistry() }
    single<TopicRepository> { MySQLTopicRepository() }
    single<UserRepository> { MySQLUserRepository() }
    single<TaskRepository> { MySQLTaskRepository() }
    single<CommentRepository> { MySQLCommentRepository() }
    single<CalendarRepository> { MySQLCalendarRepository() }
}

fun Application.configureDI() {
    install(Koin) {
        SLF4JLogger()
        modules(serverModule)
    }
}