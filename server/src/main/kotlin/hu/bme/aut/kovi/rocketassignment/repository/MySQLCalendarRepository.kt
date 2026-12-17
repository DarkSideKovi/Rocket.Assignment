package hu.bme.aut.kovi.rocketassignment.repository

import hu.bme.aut.kovi.rocketassignment.database.DatabaseFactory.dbQuery
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Consultations
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Users
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultation
import hu.bme.aut.kovi.rocketassignment.domain.repository.CalendarRepository
import hu.bme.aut.kovi.rocketassignment.libs.getSystemTimeZone
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.exposed.v1.core.JoinType
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.between
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greater
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

class MySQLCalendarRepository : CalendarRepository {
    override suspend fun getUpcomingConsultations(
        start: LocalDate,
        end: LocalDate
    ): DataResult<List<Consultation>> = dbQuery {
        try {
            val startDateTime = LocalDateTime(start, LocalTime(0, 0, 0))
            val endDateTime = LocalDateTime(end, LocalTime(23, 59, 59))

            val cons = Consultations
                .join(Users, joinType = JoinType.INNER, onColumn = Consultations.consultantId, otherColumn = Users.id)
                .selectAll()
                .where { Consultations.startTime.between(startDateTime, endDateTime) }
                .orderBy(Consultations.startTime)
                .map { row ->
                    val consultant = Consultant(
                        id = row[Users.id],
                        name = row[Users.name],
                        email = row[Users.email],
                        department = row[Users.department] ?: ""
                    )

                    row.toConsultation(consultant)
                }
            DataResult.Success(cons)
        } catch (e: Exception) {
            DataResult.Error("Nem sikerült lekérdezni a konzultációkat: ${e.message}")
        }
    }

    override suspend fun getConsultationsForDay(date: LocalDate): DataResult<List<Consultation>> = getUpcomingConsultations(date, date)

    override suspend fun addConsultation(consultation: Consultation): DataResult<Consultation> = dbQuery {
        try {
            val start = consultation.startTime.toLocalDateTime(getSystemTimeZone())
            val end = consultation.endTime.toLocalDateTime(getSystemTimeZone())
            val overlaps = Consultations
                .selectAll()
                .where {
                    (Consultations.consultantId eq consultation.consultant.id) and
                        (Consultations.startTime less end) and
                        (Consultations.endTime greater start)
                }
                .limit(1)
                .singleOrNull()
            if (overlaps != null) {
                return@dbQuery DataResult.Error("Az időpont átfedésben van egy másik konzultációval.")
            }

            Consultations.insert { row ->
                row[id] = consultation.id
                row[title] = consultation.title
                row[consultantId] = consultation.consultant.id
                row[studentId] = consultation.studentId
                row[startTime] = start
                row[endTime] = end
                row[location] = consultation.location
            }
            DataResult.Success(consultation)
        } catch (e: Exception) {
            DataResult.Error("Failed to add consultation: ${e.message}")
        }
    }

    override suspend fun reserveSlot(
        consId: String,
        studentId: String
    ): DataResult<Unit> = dbQuery {
        try {
            val updated = Consultations.update({
                (Consultations.id eq consId) and Consultations.studentId.isNull()
            }) { row ->
                row[Consultations.studentId] = studentId
            }
            if (updated == 1) {
                DataResult.Success(Unit)
            } else {
                val existing = Consultations
                    .selectAll()
                    .where { Consultations.id eq consId }
                    .singleOrNull()
                if (existing == null) {
                    DataResult.Error("Nem található ilyen időpont.")
                } else {
                    DataResult.Error("Ez az időpont már foglalt.")
                }
            }
        } catch (e: Exception) {
            DataResult.Error("Failed to reserve consultation: ${e.message}")
        }
    }

}