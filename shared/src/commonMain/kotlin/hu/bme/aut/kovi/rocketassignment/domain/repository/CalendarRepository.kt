package hu.bme.aut.kovi.rocketassignment.domain.repository

import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultation
import kotlinx.datetime.LocalDate

interface CalendarRepository {
    suspend fun getUpcomingConsultations(start: LocalDate, end: LocalDate): DataResult<List<Consultation>>
    suspend fun getConsultationsForDay(date: LocalDate) : DataResult<List<Consultation>>
    suspend fun addConsultation(consultation: Consultation) : DataResult<Consultation>
    suspend fun reserveSlot(consId: String, studentId: String) : DataResult<Unit>
}