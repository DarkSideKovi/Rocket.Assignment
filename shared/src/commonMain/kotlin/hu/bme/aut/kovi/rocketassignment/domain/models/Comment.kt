package hu.bme.aut.kovi.rocketassignment.domain.models

import hu.bme.aut.kovi.rocketassignment.libs.getSystemTimeZone
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
enum class TargetType { DOCUMENT, TASK }

@Serializable
@SerialName("COMMENT")
@OptIn(ExperimentalUuidApi::class)
data class Comment(
    val id: String = Uuid.random().toString(),
    val authorId: String,
    val targetId: String,
    val targetType: TargetType,
    val content: String,
    val timestamp: LocalDateTime = Clock.System.now().toLocalDateTime(getSystemTimeZone())
)