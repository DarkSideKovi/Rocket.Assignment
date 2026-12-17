package hu.bme.aut.kovi.rocketassignment.presentation.state

import hu.bme.aut.kovi.rocketassignment.domain.models.Consultation
import kotlinx.datetime.LocalDate

data class CalendarUiState(
    val isLoading: Boolean = false,
    val upComingDays: List<LocalDate> = emptyList(),
    val upComingConsultations: List<Consultation> = emptyList(),
    val error: String? = null
)