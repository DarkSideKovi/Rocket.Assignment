package hu.bme.aut.kovi.rocketassignment.presentation.state

import hu.bme.aut.kovi.rocketassignment.domain.models.Comment

data class CommentUiState(
    val isLoading: Boolean = false,
    val comments: List<Comment> = emptyList(),
    val error: String? = null,
    val isSending: Boolean = false
)