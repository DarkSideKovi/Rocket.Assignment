package hu.bme.aut.kovi.rocketassignment.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavigationItem(val route: String, val label: String, val icon: ImageVector) {
    data object Topics : NavigationItem("topics", "Témák", Icons.Default.ListAlt)
    data object Students : NavigationItem("students", "Hallgatók", Icons.Default.People)
    data object Tasks : NavigationItem("tasks", "Feladatok", Icons.Default.Assignment)
    data object Calendar : NavigationItem("calendar", "Naptár", Icons.Default.CalendarMonth)
    data object Chat : NavigationItem("chat", "Chat", Icons.Default.Chat)
    data object Profile : NavigationItem("profile", "Profil", Icons.Default.Person)
}

val mainNavigationItems = listOf(
    NavigationItem.Topics,
    NavigationItem.Students,
    NavigationItem.Tasks,
    NavigationItem.Calendar,
    NavigationItem.Chat,
    NavigationItem.Profile
)