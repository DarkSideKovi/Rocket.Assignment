package hu.bme.aut.kovi.rocketassignment.routing

import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultation
import hu.bme.aut.kovi.rocketassignment.domain.models.ConsultationSlotReservationDTO
import hu.bme.aut.kovi.rocketassignment.domain.repository.CalendarRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.datetime.LocalDate
fun Route.calendarRouting(
    calendarRepository: CalendarRepository
) {
    route("/calendar") {

        get("/") {
            val startDateStr = call.request.queryParameters["startTime"]
                ?: return@get call.respondText("Missing parameter: startTime", status = HttpStatusCode.BadRequest)
            val endDateStr = call.request.queryParameters["endTime"]

            try {
                val startDate = LocalDate.parse(startDateStr)
                val endDate = if (endDateStr != null) {
                    LocalDate.parse(endDateStr)
                } else {
                    startDate
                }

                when (val result = calendarRepository.getUpcomingConsultations(startDate, endDate)) {
                    is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                    is DataResult.Error -> call.respondText(result.message, status = HttpStatusCode.InternalServerError)
                    is DataResult.Loading -> Unit
                }

            } catch (e: IllegalArgumentException) {
                call.respondText(
                    "Wrong date format! Use YYYY-MM-DD format (pl. 2026-05-19).",
                    status = HttpStatusCode.BadRequest
                )
            } catch (e: Exception) {
                call.respondText("Failed to fetch calendar entries: ${e.message}", status = HttpStatusCode.InternalServerError)
            }
        }

        post("/create") {
            try {
                val cons = call.receive<Consultation>()
                when (val result = calendarRepository.addConsultation(cons)) {
                    is DataResult.Success -> call.respond(HttpStatusCode.Created, result.data)
                    is DataResult.Error -> {
                        val status = if (result.message == "Az időpont átfedésben van egy másik konzultációval.") {
                            HttpStatusCode.Conflict
                        } else {
                            HttpStatusCode.InternalServerError
                        }
                        call.respondText(result.message, status = status)
                    }
                    is DataResult.Loading -> Unit
                }

            } catch (e: Exception) {
                call.respondText(
                    "Bad request: ${e.message}",
                    status = HttpStatusCode.BadRequest
                )
            }
        }

        post("/reserve") {
            try {
                val reservationDTO = call.receive<ConsultationSlotReservationDTO>()
                when (val result = calendarRepository.reserveSlot(reservationDTO.consultationId, reservationDTO.studentId)) {
                    is DataResult.Success -> call.respond(HttpStatusCode.OK, result.data)
                    is DataResult.Error -> {
                        val status = if (result.message == "Ez az időpont már foglalt.") {
                            HttpStatusCode.Conflict
                        } else {
                            HttpStatusCode.InternalServerError
                        }
                        call.respondText(result.message, status = status)
                    }
                    is DataResult.Loading -> Unit
                }

            } catch (e: Exception) {
                call.respondText(
                    "Bad request: ${e.message}",
                    status = HttpStatusCode.BadRequest
                )
            }
        }
    }
}