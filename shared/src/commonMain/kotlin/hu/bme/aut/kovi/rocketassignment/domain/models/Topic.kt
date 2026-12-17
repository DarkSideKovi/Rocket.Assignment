package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
enum class TopicStatus { AVAILABLE, TAKEN, CLOSED }

@OptIn(ExperimentalUuidApi::class)
@Serializable
data class Topic(
    val id: String = Uuid.random().toString(),
    val consultantId: String,
    val studentId: String? = null,
    val title: String,
    val description: String,
    val status: TopicStatus = TopicStatus.AVAILABLE,
    val category: String? = "",
    val subject: String = "",
    val finalGrade: Int? = null,
    val pendingStudents: List<TopicApplication> = emptyList()
)
