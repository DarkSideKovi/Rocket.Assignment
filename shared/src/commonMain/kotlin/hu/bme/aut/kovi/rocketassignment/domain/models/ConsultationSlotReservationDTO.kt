package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("ConsultationSlotReservationDTO")
data class ConsultationSlotReservationDTO (
    val consultationId: String,
    val studentId: String
)