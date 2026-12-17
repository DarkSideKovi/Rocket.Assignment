package hu.bme.aut.kovi.rocketassignment.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import hu.bme.aut.kovi.rocketassignment.domain.models.ApplicationStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.Task
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicApplication
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicStatus
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.TasksViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TopicDetailsDialog(
    topic: Topic,
    onDismiss: () -> Unit,
    onAcceptApplication: (TopicApplication) -> Unit,
    onRejectApplication: (TopicApplication) -> Unit,
    tasksViewModel: TasksViewModel = koinViewModel()
) {
    val taskState by tasksViewModel.uiState.collectAsState()

    var taskToEvaluate by remember { mutableStateOf<Task?>(null) }

    LaunchedEffect(topic.id) {
        tasksViewModel.getTasksForTopic(topic)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .fillMaxHeight(0.8f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                if(taskState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Téma részletei",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Bezárás")
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = topic.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = topic.description,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }

                        if(topic.status == TopicStatus.AVAILABLE) {
                            item {
                                Text(
                                    text = "Jelentkezők",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            val waitingApplicants = topic.pendingStudents.filter {
                                it.status == ApplicationStatus.PENDING
                            }
                            if (waitingApplicants.isEmpty()) {
                                item {
                                    Text(
                                        text = "Még nincsenek jelentkezők erre a témára.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(waitingApplicants) { application ->
                                    StudentApplicationCard(
                                        application = application,
                                        onAccept = { onAcceptApplication(application) },
                                        onReject = { onRejectApplication(application) }
                                    )
                                }
                            }
                        } else {
                            val holderName = topic.pendingStudents
                                .find { it.student.id == topic.studentId }?.student?.name
                            if (topic.studentId != null) {
                                item {
                                    Text(
                                        text = "Hallgató: ${holderName ?: topic.studentId}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Hozzárendelt feladatok",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (taskState.tasks.isEmpty()) {
                            item {
                                Text(
                                    text = "Még nincsenek feladatok ehhez a témához.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            items(taskState.tasks) { task ->
                                ConsultantTaskCard(
                                    task = task,
                                    onEvaluateClick = { taskToEvaluate = task }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(onClick = onDismiss) {
                            Text("Bezárás")
                        }
                    }

                    taskToEvaluate?.let { selectedTask ->
                        EvaluateTaskDialog(
                            taskTitle = selectedTask.title,
                            maxScore = selectedTask.maxScore,
                            onDismiss = { taskToEvaluate = null },
                            onConfirm = { finalScore ->
                                tasksViewModel.addScore(selectedTask, finalScore)
                                taskToEvaluate = null
                            }
                        )
                    }
                }
            }
        }
    }
}