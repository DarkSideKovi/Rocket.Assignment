package hu.bme.aut.kovi.rocketassignment.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import hu.bme.aut.kovi.rocketassignment.ui.navigation.mainNavigationItems
import hu.bme.aut.kovi.rocketassignment.utils.PlatformType
import hu.bme.aut.kovi.rocketassignment.utils.currentPlatform

@Composable
fun WideScreenNavigationRail(
    currentRoute: String?,
    navController: NavController,
    isConsultant: Boolean,
    onExitClick: () -> Unit
) {
    var showExitDialog by remember { mutableStateOf(false) }

    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        header = {
            Icon(
                Icons.Default.RocketLaunch,
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    ) {
        mainNavigationItems.forEach { item ->
            val hideTasks = isConsultant && item.route == "tasks"
            val hideStudents = !isConsultant && item.route == "students"
            if(hideTasks || hideStudents) { }
            else {
                NavigationRailItem(
                    selected = currentRoute == item.route,
                    onClick = { navController.navigate(item.route) },
                    icon = { Icon(item.icon, contentDescription = item.label) },
                    label = { Text(item.label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        if(currentPlatform() == PlatformType.DESKTOP) {
            Spacer(modifier = Modifier.weight(1f))

            NavigationRailItem(
                selected = false,
                onClick = { showExitDialog = true },
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Bezárás",
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                label = {
                    Text(
                        text = "Bezárás",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            )
        }
    }

    if (showExitDialog) {
        ExitConfirmation(
            onYesClick = onExitClick,
            onNoClick = { showExitDialog = false }
        )
    }
}
