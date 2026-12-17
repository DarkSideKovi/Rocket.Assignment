package hu.bme.aut.kovi.rocketassignment.presentation.state

import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Student
import hu.bme.aut.kovi.rocketassignment.domain.models.User

data class UserUiState(
    val isLoading: Boolean = false,
    val user: User? = null, // The logged-in user
    val consultant: Consultant? = null, // If User is Student, this is their Consultant. Otherwise, null.
    val appliedStudents: List<Student> = emptyList(), // If User is Consultant, these are their students. Otherwise, empty list.
    val error: String? = null,
    val applicationProcessed: Boolean = false
)