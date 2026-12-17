package hu.bme.aut.kovi.rocketassignment.domain.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ApplicationStatus {ACCEPTED, DENIED, PENDING}

@Serializable
@SerialName("TOPIC_APPLICATION_DTO")
data class TopicApplication(
    val topicId: String,
    val student: User,
    val status: ApplicationStatus = ApplicationStatus.PENDING
)