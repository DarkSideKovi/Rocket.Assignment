package hu.bme.aut.kovi.rocketassignment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.manager.SessionManager
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Student
import hu.bme.aut.kovi.rocketassignment.domain.repository.TopicRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.UserRepository
import hu.bme.aut.kovi.rocketassignment.presentation.state.UserUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UserViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()
    val globalLoggedInUserId: StateFlow<String?> = sessionManager.loggedInUserId

    fun loadCurrentUserProfile() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        val currentUserId = globalLoggedInUserId.value

        currentUserId?.let { id ->
            loadUserProfile(id)
        } ?: _uiState.update { it.copy(user = null) }
    }

    fun logoutCurrentUser() {
        sessionManager.logout()
        _uiState.update { it.copy(user = null) }
    }

    fun loadUserProfile(userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = userRepository.getUserProfile(userId)) {
                is DataResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
                is DataResult.Success -> {
                    if (result.data is Consultant) {
                        _uiState.update {
                            it.copy(isLoading = false, user = result.data)
                        }
                    }
                    if (result.data is Student) {
                        if(result.data.consultantId != null) {
                            val conResult = userRepository.getUserProfile(result.data.consultantId)
                            if(conResult is DataResult.Success) {
                                _uiState.update {
                                    it.copy(isLoading = false, user = result.data, consultant = conResult.data as Consultant)
                                }
                            } else {
                                _uiState.update {
                                    it.copy(isLoading = false, user = result.data)
                                }
                            }
                        } else {
                            _uiState.update {it.copy(isLoading = false, user = result.data)}
                        }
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

    fun loadAppliedStudents(consultantId: String) {
        viewModelScope.launch {
            when (val result = userRepository.getAppliedStudents(consultantId)) {
                is DataResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, appliedStudents = result.data)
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
}