package hu.bme.aut.kovi.rocketassignment.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.TaskStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.TasksViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.TopicsViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.UserViewModel
import hu.bme.aut.kovi.rocketassignment.ui.components.StudentTopicCard
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StudentsScreen(
    topicsViewModel: TopicsViewModel = koinViewModel(),
    tasksViewModel: TasksViewModel = koinViewModel(),
    userViewModel: UserViewModel = koinViewModel()
) {
    val topicsState by topicsViewModel.uiState.collectAsState()
    val tasksState by tasksViewModel.uiState.collectAsState()
    val userState by userViewModel.uiState.collectAsState()
    val consultant = userState.user as? Consultant

    LaunchedEffect(Unit) {
        userViewModel.loadCurrentUserProfile()
    }

    LaunchedEffect(consultant?.id) {
        if (consultant != null) {
            topicsViewModel.loadTopics()
            tasksViewModel.loadAllTasks()
        }
    }

    val assignedTopics = topicsState.topics
        .filter { it.consultantId == consultant?.id && it.studentId != null }
        .sortedBy { it.holderName() }

    val isLoading = (userState.user == null && userState.error == null) ||
        userState.isLoading || topicsState.isLoading || tasksState.isLoading
    val error = userState.error ?: topicsState.error ?: tasksState.error

    if (isLoading && assignedTopics.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    } else if (error != null && assignedTopics.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = "Hiba",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 32.dp)
            )
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 8.dp)
            )
            Button(
                onClick = {
                    userViewModel.loadCurrentUserProfile()
                    topicsViewModel.loadTopics()
                    tasksViewModel.loadAllTasks()
                },
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text("Újrapróbálkozás")
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (error != null) {
                item {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (assignedTopics.isEmpty()) {
                item {
                    Text(
                        text = "Jelenleg nincsenek hozzád tartozó hallgatók.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 32.dp)
                    )
                }
            }

            items(assignedTopics, key = { it.id }) { topic ->
                val openTaskCount = tasksState.tasks.count { task ->
                    task.topic.id == topic.id && task.status != TaskStatus.CLOSED
                }
                StudentTopicCard(
                    studentName = topic.holderName(),
                    topicTitle = topic.title,
                    category = topic.category,
                    openTaskCount = openTaskCount
                )
            }
        }
    }
}

private fun Topic.holderName(): String {
    val studentId = studentId ?: return ""
    return pendingStudents.find { it.student.id == studentId }?.student?.name ?: studentId
}
