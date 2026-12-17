package hu.bme.aut.kovi.rocketassignment.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import hu.bme.aut.kovi.rocketassignment.ui.screen.CalendarScreen
import hu.bme.aut.kovi.rocketassignment.ui.screen.ChatScreen
import hu.bme.aut.kovi.rocketassignment.ui.screen.InboxScreen
import hu.bme.aut.kovi.rocketassignment.ui.screen.ProfileScreen
import hu.bme.aut.kovi.rocketassignment.ui.screen.StudentsScreen
import hu.bme.aut.kovi.rocketassignment.ui.screen.TasksScreen
import hu.bme.aut.kovi.rocketassignment.ui.screen.TopicsScreen

@Composable
fun NavigationAgent(
    navController: NavHostController,
    paddingValues: PaddingValues
) {
    Box(modifier = Modifier.padding(paddingValues)) {
        NavHost(
            navController = navController,
            startDestination = NavigationItem.Topics.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(NavigationItem.Topics.route) {
                TopicsScreen()
            }

            composable(NavigationItem.Students.route) {
                StudentsScreen()
            }

            composable(NavigationItem.Tasks.route) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    TasksScreen()
                }
            }

            composable(NavigationItem.Calendar.route) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CalendarScreen()
                }
            }

            composable(NavigationItem.Chat.route) {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                   InboxScreen()
                }
            }

            composable(NavigationItem.Profile.route) {
                ProfileScreen()
            }
        }
    }
}