package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
enum class TaskStatus { OPEN, IN_PROGRESS, CLOSED }

@Serializable
@OptIn(ExperimentalUuidApi::class)
data class Task (
    val id: String = Uuid.random().toString(),
    val topic: Topic,
    val title: String,
    val description: String,
    val deadline: LocalDateTime,
    val status: TaskStatus = TaskStatus.OPEN,
    val score: Int? = null,
    val maxScore: Int,
    val documents: List<Document> = emptyList()
)

fun TaskStatus.getDisplayName(): String = when (this) {
    TaskStatus.OPEN -> "Nyitott feladatok"
    TaskStatus.IN_PROGRESS -> "Folyamatban"
    TaskStatus.CLOSED -> "Lezárt feladatok"
}