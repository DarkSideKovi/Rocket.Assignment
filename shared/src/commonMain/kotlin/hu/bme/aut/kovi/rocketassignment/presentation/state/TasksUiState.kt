package hu.bme.aut.kovi.rocketassignment.presentation.state

import hu.bme.aut.kovi.rocketassignment.domain.models.Task

data class TasksUiState(
    val isLoading: Boolean = false,
    val tasks: List<Task> = emptyList(),
    val error: String? = null,
    val isUploadLoading: Boolean = false
)