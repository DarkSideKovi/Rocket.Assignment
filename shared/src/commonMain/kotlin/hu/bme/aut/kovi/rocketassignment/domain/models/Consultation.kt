package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Serializable
@SerialName("CONSULTATION")
data class Consultation(
    val id: String = Uuid.random().toString(),
    val title: String,
    val consultant: Consultant,
    val studentId: String?,
    val startTime: Instant,
    val endTime: Instant,
    val location: String
)
