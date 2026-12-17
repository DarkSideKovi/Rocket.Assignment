package hu.bme.aut.kovi.rocketassignment.di

import hu.bme.aut.kovi.rocketassignment.data.network.ktorHttpClient
import hu.bme.aut.kovi.rocketassignment.data.repository.ktor.KtorCalendarRepository
import hu.bme.aut.kovi.rocketassignment.data.repository.ktor.KtorChatRepository
import hu.bme.aut.kovi.rocketassignment.data.repository.ktor.KtorChatSocket
import hu.bme.aut.kovi.rocketassignment.data.repository.ktor.KtorCommentRepository
import hu.bme.aut.kovi.rocketassignment.data.repository.ktor.KtorTaskRepository
import hu.bme.aut.kovi.rocketassignment.data.repository.ktor.KtorTopicRepository
import hu.bme.aut.kovi.rocketassignment.data.repository.ktor.KtorUserRepository
import hu.bme.aut.kovi.rocketassignment.domain.manager.SessionManager
import hu.bme.aut.kovi.rocketassignment.domain.repository.CalendarRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatSocket
import hu.bme.aut.kovi.rocketassignment.domain.repository.CommentRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.TaskRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.TopicRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.UserRepository
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.CalendarViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.ChatViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.CommentViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.LoginViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.TasksViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.TopicsViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.UserViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val repositoryModule = module {
    single<TaskRepository> { KtorTaskRepository(get()) }
    single<TopicRepository> { KtorTopicRepository(get()) }
    single<UserRepository> { KtorUserRepository(get()) }
    single<CommentRepository> { KtorCommentRepository(get()) }
    single<CalendarRepository> { KtorCalendarRepository(get()) }
    single<ChatRepository> { KtorChatRepository(get()) }
    single<ChatSocket> { KtorChatSocket(get()) }
}

val viewModelModule = module {
    viewModelOf(::TasksViewModel)
    viewModelOf(::TopicsViewModel)
    viewModelOf(::UserViewModel)
    viewModelOf(::CommentViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::CalendarViewModel)
    viewModelOf(::ChatViewModel)
}

val etcModule = module {
    single { SessionManager() }
    single { ktorHttpClient }
}

val appModule = listOf(repositoryModule, viewModelModule, etcModule)