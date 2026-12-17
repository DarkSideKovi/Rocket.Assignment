package hu.bme.aut.kovi.rocketassignment.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hu.bme.aut.kovi.rocketassignment.domain.models.TaskStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.getDisplayName
import hu.bme.aut.kovi.rocketassignment.presentation.viewmodels.TasksViewModel
import hu.bme.aut.kovi.rocketassignment.ui.components.ExpandableTaskCard
import hu.bme.aut.kovi.rocketassignment.ui.components.TaskCategoryHeader
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TasksScreen(
    viewModel: TasksViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var expandedTaskId by remember { mutableStateOf<String?>(null) }
    var expandedCategories by remember { mutableStateOf(TaskStatus.entries.toSet()) }

    LaunchedEffect(Unit) {
        if (state.tasks.isEmpty()) {
            viewModel.getTasksForLoggedInUser()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        if(state.isLoading && state.tasks.isEmpty()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if(state.error != null && state.tasks.isEmpty()) {
            Text(
                text = state.error!!,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (state.tasks.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Assignment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Még nincsenek feladatok kiírva.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val groupedTasks = state.tasks.groupBy { it.status }

                TaskStatus.entries.forEach { status ->
                    val tasksInStatus = groupedTasks[status] ?: emptyList()
                    if (tasksInStatus.isNotEmpty()) {
                        val isCategoryExpanded = expandedCategories.contains(status)

                        item(key = "header_$status") {
                            TaskCategoryHeader(
                                title = status.getDisplayName(),
                                count = tasksInStatus.size,
                                isExpanded = isCategoryExpanded,
                                onClick = {
                                    expandedCategories = if (isCategoryExpanded) {
                                        expandedCategories - status
                                    } else {
                                        expandedCategories + status
                                    }
                                }
                            )
                        }

                        if (isCategoryExpanded) {
                            items(tasksInStatus, key = { it.id }) { task ->
                                ExpandableTaskCard(
                                    task = task,
                                    isExpanded = expandedTaskId == task.id,
                                    onToggleExpand = {
                                        expandedTaskId =
                                            if (expandedTaskId == task.id) null else task.id
                                    },
                                    onToggleStatus = {
                                        viewModel.markAsDone(task)
                                    },
                                    onFileUploadFinished = { tId, fileName, fileBytes ->
                                        viewModel.uploadFileForTask(tId, fileName, fileBytes)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}