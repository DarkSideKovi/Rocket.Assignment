package hu.bme.aut.kovi.rocketassignment.data.repository.ktor

import hu.bme.aut.kovi.rocketassignment.data.network.ServerIPString
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Comment
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultation
import hu.bme.aut.kovi.rocketassignment.domain.models.ConsultationSlotReservationDTO
import hu.bme.aut.kovi.rocketassignment.domain.repository.CalendarRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.datetime.LocalDate

class KtorCalendarRepository(
    private val httpClient: HttpClient
) : CalendarRepository {

    private val baseUrl = "http://$ServerIPString:8080/api/calendar"

    override suspend fun getUpcomingConsultations(
        start: LocalDate,
        end: LocalDate
    ): DataResult<List<Consultation>> {
        return try {
            val resp = httpClient.get("$baseUrl/") {
                parameter("startTime", start.toString())
                parameter("endTime", end.toString())
            }
            if(resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body<List<Consultation>>())
            } else {
                DataResult.Error("Nem sikerült betölteni a naptáradatokat: ${resp.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Nem sikerült betölteni a naptáradatokat: $e (${e.message})")
        }
    }

    override suspend fun getConsultationsForDay(date: LocalDate): DataResult<List<Consultation>> = getUpcomingConsultations(date, date)

    override suspend fun addConsultation(consultation: Consultation): DataResult<Consultation> {
        return try {
            val response = httpClient.post("$baseUrl/create") {
                contentType(ContentType.Application.Json)
                setBody(consultation)
            }
            if (response.status == HttpStatusCode.Created) {
                DataResult.Success(response.body())
            } else if (response.status == HttpStatusCode.Conflict) {
                DataResult.Error(response.bodyAsText())
            } else {
                DataResult.Error("Nem sikerült elküldeni az üzenetet: ${response.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Küldési hiba: ${e.message}")
        }
    }

    override suspend fun reserveSlot(
        consId: String,
        studentId: String
    ): DataResult<Unit> {
        return try {
            val response = httpClient.post("$baseUrl/reserve") {
                contentType(ContentType.Application.Json)
                setBody(ConsultationSlotReservationDTO(consId, studentId))
            }
            if (response.status == HttpStatusCode.OK) {
                DataResult.Success(response.body())
            } else if (response.status == HttpStatusCode.Conflict) {
                DataResult.Error(response.bodyAsText())
            } else {
                DataResult.Error("Nem sikerült elküldeni az üzenetet: ${response.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Küldési hiba: ${e.message}")
        }
    }
}