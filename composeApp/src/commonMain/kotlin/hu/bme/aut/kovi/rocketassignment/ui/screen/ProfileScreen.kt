package hu.bme.aut.kovi.rocketassignment.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Student
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.TopicsViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.UserViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileScreen(
    userViewModel: UserViewModel = koinViewModel(),
    topicViewModel: TopicsViewModel = koinViewModel()
) {
    val userState by userViewModel.uiState.collectAsState()
    val topicState by topicViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (topicState.topics.isEmpty()) {
            topicViewModel.loadTopics()
        }
        if (userState.user == null) {
            userViewModel.loadCurrentUserProfile()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (userState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (userState.user != null) {
            val loggedInUser = userState.user!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = loggedInUser.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val roleName = if (loggedInUser is Student) "Hallgató" else "Konzulens"
                val roleColor = if (loggedInUser is Student) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary

                Surface(
                    color = roleColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(
                        text = roleName.uppercase(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = roleColor,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        InfoRow(icon = Icons.Default.Email, label = "Email cím", value = loggedInUser.email)

                        if (loggedInUser is Student && loggedInUser.appliedTopicId != null) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            val selectedTopic = topicState.topics.find { it.id == loggedInUser.appliedTopicId }
                            val displayTitle = when {
                                selectedTopic != null -> selectedTopic.title
                                topicState.isLoading -> "Betöltés..."
                                else -> "Ismeretlen téma (${loggedInUser.appliedTopicId})"
                            }
                            InfoRow(
                                icon = Icons.Default.Topic,
                                label = "Választott téma",
                                value = displayTitle
                            )
                        } else if (loggedInUser is Consultant) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            InfoRow(icon = Icons.Default.AccountBalance, label = "Tanszék", value = loggedInUser.department)
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        userViewModel.logoutCurrentUser()
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Kijelentkezés", color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        } else {
            Text(
                text = "Nem vagy bejelentkezve!",
                fontSize = 30.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}