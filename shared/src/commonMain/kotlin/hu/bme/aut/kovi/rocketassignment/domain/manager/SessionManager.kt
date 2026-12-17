package hu.bme.aut.kovi.rocketassignment.domain.manager

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager {
    private val _loggedInUserId = MutableStateFlow<String?>(null)
    val loggedInUserId: StateFlow<String?> = _loggedInUserId.asStateFlow()

    fun login(userId: String) {
        _loggedInUserId.value = userId
    }
    
    fun logout() {
        _loggedInUserId.value = null
    }
}