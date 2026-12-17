package hu.bme.aut.kovi.rocketassignment.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Student
import hu.bme.aut.kovi.rocketassignment.domain.models.Task
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.TasksViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.TopicsViewModel
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.UserViewModel
import hu.bme.aut.kovi.rocketassignment.ui.components.AddTopicDialog
import hu.bme.aut.kovi.rocketassignment.ui.components.TopicCard
import hu.bme.aut.kovi.rocketassignment.ui.components.TopicListView
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TopicsScreen(
    topicsViewModel: TopicsViewModel = koinViewModel(),
    tasksViewModel: TasksViewModel = koinViewModel(),
    userViewModel: UserViewModel = koinViewModel()
) {
    val topicsUiState by topicsViewModel.uiState.collectAsState()
    val userState by userViewModel.uiState.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var listMode by remember { mutableStateOf(TopicListMode.LIST) }

    LaunchedEffect(Unit) {
        userViewModel.loadCurrentUserProfile()
        topicsViewModel.loadTopics()
    }

    if(topicsUiState.isLoading || userState.isLoading) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    } else if(userState.user != null) {
        val loggedInUser: User = userState.user!!
        val isConsultant = loggedInUser is Consultant

        val myTopic = topicsUiState.topics.find { it.studentId == loggedInUser.id }
        val otherTopics = if(!isConsultant) {
            topicsUiState.topics.filter { it.id != myTopic?.id && it.status != TopicStatus.CLOSED }
        }
        else {
            topicsUiState.topics
                .filter { it.consultantId == loggedInUser.id || it.status == TopicStatus.AVAILABLE || it.status == TopicStatus.TAKEN }
        }

        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                if (isConsultant) {
                    FloatingActionButton(
                        onClick = { showAddDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Új téma kiírása")
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (topicsUiState.error != null) {
                        item {
                            Text(
                                text = topicsUiState.error!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    item {
                        TopicViewModeSwitch(
                            listMode = listMode,
                            onListClick = { listMode = TopicListMode.LIST },
                            onCategoryClick = { listMode = TopicListMode.CATEGORY },
                            onSubjectClick = { listMode = TopicListMode.SUBJECT }
                        )
                    }

                    myTopic?.let { topic ->
                        item {
                            Column {
                                Text(
                                    text = "Saját választott témád",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                                )

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    TopicCard(
                                        topic = topic,
                                        loggedInUser = loggedInUser,
                                        userCanApply = false,
                                        onApplyClick = {}, // These three functions will never be used in this specific spot
                                        onUpdateClick = { _, _, _ -> },
                                        onAddTaskClick = {a, b, c, d ->},
                                        onAcceptApplication = {a->},
                                        onRejectApplication = {a->}
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 32.dp),
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    if (myTopic == null && otherTopics.isEmpty()) {
                        item {
                            Text(
                                text = "Jelenleg nincsenek elérhető témák.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 32.dp)
                            )
                        }
                    }

                    if (otherTopics.isNotEmpty()) {
                        TopicListView(
                            topics = otherTopics,
                            loggedInUser = loggedInUser,
                            isConsultant = isConsultant,
                            userCanApply = loggedInUser is Student && myTopic == null,
                            groupByCategory = listMode == TopicListMode.CATEGORY,
                            groupBySubject = listMode == TopicListMode.SUBJECT,
                            onApplyClick = { topic ->
                                topicsViewModel.applyForTopic(topic.id, loggedInUser)
                            },
                            onUpdateClick = { topic, newTitle, newDesc, grade ->
                                topicsViewModel.updateTopic(topic.copy(
                                    title = newTitle,
                                    description = newDesc,
                                    finalGrade = grade
                                ))
                            },
                            onAddTaskClick = { topic, title, desc, deadline, maxScore ->
                                tasksViewModel.createTask(Task(
                                    topic = topic,
                                    title = title,
                                    description = desc,
                                    deadline = deadline,
                                    maxScore = maxScore
                                ))
                            },
                            onAcceptApplication = { topicsViewModel.acceptApplication(it) },
                            onRejectApplication = { topicsViewModel.denyApplication(it) }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AddTopicDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { title, description ->
                    topicsViewModel.createTopic(Topic(
                        consultantId = loggedInUser.id,
                        title = title,
                        description = description
                    ))
                    showAddDialog = false
                }
            )
        }

    } else if (topicsUiState.error != null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = "Hiba",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = topicsUiState.error!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { topicsViewModel.loadTopics() }
            ) {
                Text("Újrapróbálkozás")
            }
        }
    } else if (userState.user == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Nem vagy bejelentkezve!",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

private enum class TopicListMode { LIST, CATEGORY, SUBJECT }

@Composable
private fun TopicViewModeSwitch(
    listMode: TopicListMode,
    onListClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onSubjectClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TopicViewModeButton(
            text = "Lista",
            selected = listMode == TopicListMode.LIST,
            onClick = onListClick,
            modifier = Modifier.weight(1f)
        )
        TopicViewModeButton(
            text = "Kategóriák",
            selected = listMode == TopicListMode.CATEGORY,
            onClick = onCategoryClick,
            modifier = Modifier.weight(1f)
        )
        TopicViewModeButton(
            text = "Tárgy",
            selected = listMode == TopicListMode.SUBJECT,
            onClick = onSubjectClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TopicViewModeButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}