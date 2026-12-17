package hu.bme.aut.kovi.rocketassignment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.manager.SessionManager
import hu.bme.aut.kovi.rocketassignment.domain.repository.UserRepository
import hu.bme.aut.kovi.rocketassignment.presentation.state.LoginUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val result = userRepository.loginUser(username, password)) {
                is DataResult.Error -> _state.update { it.copy(isLoading = false, error = result.message) }
                is DataResult.Success -> {
                    _state.update { it.copy(isLoading = false, isSuccess = true, loggedInUserId = result.data.id) }
                    sessionManager.login(result.data.id)
                }
                else -> _state.update { it.copy(isLoading = false, error = "Ismeretlen hiba történt!") }
            }
        }
    }

    fun resetState() {
        _state.value = LoginUiState()
    }
}