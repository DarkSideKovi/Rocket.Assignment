package hu.bme.aut.kovi.rocketassignment.presentation.state

data class LoginUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val loggedInUserId: String? = null
)