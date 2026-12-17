package hu.bme.aut.kovi.rocketassignment.presentation.state

import hu.bme.aut.kovi.rocketassignment.domain.models.Topic

data class TopicsUiState(
    val isLoading: Boolean = false,
    val topics: List<Topic> = emptyList(),
    val selectedTopic: Topic? = null,
    val error: String? = null
)