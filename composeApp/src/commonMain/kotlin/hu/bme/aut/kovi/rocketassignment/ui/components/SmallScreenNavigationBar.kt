package hu.bme.aut.kovi.rocketassignment.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import hu.bme.aut.kovi.rocketassignment.ui.navigation.mainNavigationItems

@Composable
fun SmallScreenNavigationBar(
    currentRoute: String?,
    navController: NavController,
    isConsultant: Boolean
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        mainNavigationItems.forEach { item ->
            val hideTasks = isConsultant && item.route == "tasks"
            val hideStudents = !isConsultant && item.route == "students"
            if(hideTasks || hideStudents) { }
            else {
                NavigationBarItem(
                    selected = currentRoute == item.route,
                    onClick = { navController.navigate(item.route) },
                    icon = { Icon(item.icon, contentDescription = item.label) },
                    label = { Text(item.label) }
                )
            }
        }
    }
}