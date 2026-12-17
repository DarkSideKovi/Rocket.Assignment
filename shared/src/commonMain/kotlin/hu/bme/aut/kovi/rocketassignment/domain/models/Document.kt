package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Serializable
data class Document(
    val id: String = Uuid.random().toString(),
    val uploaderId: String,
    val taskId: String?,
    val fileName: String,
    val fileUrl: String? = null,
    val uploadDate: Instant,
    val score: Int? = null
)
