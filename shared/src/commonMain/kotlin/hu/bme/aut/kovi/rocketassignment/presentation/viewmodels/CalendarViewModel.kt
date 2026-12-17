package hu.bme.aut.kovi.rocketassignment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.manager.SessionManager
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultation
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import hu.bme.aut.kovi.rocketassignment.domain.repository.CalendarRepository
import hu.bme.aut.kovi.rocketassignment.libs.getSystemTimeZone
import hu.bme.aut.kovi.rocketassignment.libs.getUpcomingDays
import hu.bme.aut.kovi.rocketassignment.presentation.state.CalendarUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.toInstant

class CalendarViewModel(
    private val calendarRepository: CalendarRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CalendarUiState())
    val uiState = _state.asStateFlow()

    fun loadNextDays() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val nextDays = getUpcomingDays()
            if(nextDays.isEmpty())
                _state.update { it.copy(isLoading = false, error = "Failed to load days!") }
            else
                _state.update { it.copy(isLoading = false, upComingDays = nextDays) }
        }
    }

    fun loadNextConsultations(keepError: Boolean = false) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = !keepError,
                    error = if (keepError) it.error else null
                )
            }
            val nextDays = getUpcomingDays()
            val result = calendarRepository.getUpcomingConsultations(nextDays[0], nextDays[nextDays.size-1])
            when (result) {
                is DataResult.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        upComingConsultations = result.data,
                        error = if (keepError) it.error else null
                    )
                }
                is DataResult.Error -> _state.update { it.copy(isLoading = false, error = result.message) }
                is DataResult.Loading -> {}
            }
        }
    }

    fun reserveConsultationSlot(slot: Consultation, studentId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when(val result = calendarRepository.reserveSlot(slot.id, studentId)) {
                is DataResult.Success -> {
                    val newSlot = slot.copy(studentId = studentId)
                    _state.update { it.copy(isLoading = false, upComingConsultations = it.upComingConsultations.map { cons ->
                        if(cons.id == slot.id) newSlot else cons
                    })}
                }
                is DataResult.Error -> {
                    _state.update { it.copy(isLoading = false, error = result.message) }
                    loadNextConsultations(keepError = true)
                }
                is DataResult.Loading -> _state.update { it.copy(isLoading = true) }
            }
        }
    }

    fun addConsultation(
        title: String,
        startTime: LocalTime,
        endTime: LocalTime,
        location: String,
        date: LocalDate,
        loggedInUser: User
    ) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val newCons = Consultation(
                    title = title,
                    studentId = null,
                    consultant = loggedInUser as Consultant,
                    startTime = date.atTime(startTime).toInstant(getSystemTimeZone()),
                    endTime = date.atTime(endTime).toInstant(getSystemTimeZone()),
                    location = location
                )

                when (val result = calendarRepository.addConsultation(newCons)) {
                    is DataResult.Success -> _state.update {
                        it.copy(isLoading = false, upComingConsultations = it.upComingConsultations + result.data)
                    }
                    is DataResult.Error -> _state.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                    is DataResult.Loading -> _state.update { it.copy(isLoading = true) }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: "Nem sikerült felvenni az időpontot.")
                }
            }
        }
    }
}