package hu.bme.aut.kovi.rocketassignment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Comment
import hu.bme.aut.kovi.rocketassignment.domain.models.TargetType
import hu.bme.aut.kovi.rocketassignment.domain.repository.CommentRepository
import hu.bme.aut.kovi.rocketassignment.presentation.state.CommentUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CommentViewModel(
    private val commentRepository: CommentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommentUiState())
    val uiState: StateFlow<CommentUiState> = _uiState.asStateFlow()

    fun loadComments(targetId: String, targetType: TargetType) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = commentRepository.getCommentsForTarget(targetId, targetType)) {
                is DataResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, comments = result.data)
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    fun addComment(comment: Comment) {
        _uiState.update { it.copy(isSending = true, error = null) }
        viewModelScope.launch {
            when (val result = commentRepository.addComment(comment)) {
                is DataResult.Loading -> {
                    _uiState.update { it.copy(isSending = true) }
                }
                is DataResult.Success -> {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isSending = false,
                            comments = currentState.comments + result.data
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isSending = false, error = result.message)
                    }
                }
            }
        }
    }

    fun deleteComment(commentId: String) {
        viewModelScope.launch {
            when (val result = commentRepository.deleteComment(commentId)) {
                is DataResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
                is DataResult.Success -> {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            comments = currentState.comments.filterNot { it.id == commentId }
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}