package hu.bme.aut.kovi.rocketassignment.repository

import hu.bme.aut.kovi.rocketassignment.database.exposedtables.ChatMessages
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Comments
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Consultations
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Tasks
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.TopicApplications
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Topics
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Users
import hu.bme.aut.kovi.rocketassignment.domain.models.ApplicationStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatMessage
import hu.bme.aut.kovi.rocketassignment.domain.models.Comment
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultation
import hu.bme.aut.kovi.rocketassignment.domain.models.Document
import hu.bme.aut.kovi.rocketassignment.domain.models.Student
import hu.bme.aut.kovi.rocketassignment.domain.models.TargetType
import hu.bme.aut.kovi.rocketassignment.domain.models.Task
import hu.bme.aut.kovi.rocketassignment.domain.models.TaskStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicApplication
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import hu.bme.aut.kovi.rocketassignment.libs.getSystemTimeZone
import kotlinx.datetime.toInstant
import org.jetbrains.exposed.v1.core.ResultRow

fun ResultRow.toUser() : User {
    val id = this[Users.id]
    val name = this[Users.name]
    val email = this[Users.email]
    val role = this[Users.role] // 'STUDENT' ~ 'CONSULTANT'
    val department = this[Users.department]
    val appliedTopicId = this[Users.appliedTopicId]
    val consultantId = this[Users.consultantId]

    return if(role == "CONSULTANT")
        Consultant(
            id, name, email, department ?: ""
        )
    else
        Student(
            id, name, email, appliedTopicId, consultantId
        )
}

fun ResultRow.toChatMessage(): ChatMessage {
    val type = this[ChatMessages.messageType]
    val id = this[ChatMessages.id]
    val senderId = this[ChatMessages.senderId]
    val receiverId = this[ChatMessages.receiverId]
    val timestamp = this[ChatMessages.timestamp].toInstant(getSystemTimeZone())

    return when (type) {
        "TEXT" -> ChatMessage.TextMessage(
            id = id,
            senderId = senderId,
            receiverId = receiverId,
            timestamp = timestamp,
            text = this[ChatMessages.textContent] ?: ""
        )
        "EVENT_REFERENCE" -> ChatMessage.EventReferenceMessage(
            id = id,
            senderId = senderId,
            receiverId = receiverId,
            timestamp = timestamp,
            appointmentId = this[ChatMessages.appointmentId] ?: ""
        )
        else -> throw IllegalArgumentException("Unknown message type: $type")
    }
}

fun ResultRow.toTopic(consultant: Consultant, pendings: List<TopicApplication>) : Topic {
    val id = this[Topics.id]
    val studentId = this[Topics.studentId]
    val title = this[Topics.title]
    val desc = this[Topics.description]
    val status = this[Topics.status]
    val category = this[Topics.category]
    val subject = this[Topics.subject]
    val finalGrade = this[Topics.finalGrade]

    return Topic(
        id, consultant.id, studentId, title, desc, TopicStatus.valueOf(status), category, subject, finalGrade, pendings
    )
}

fun ResultRow.toTask(topic: Topic, documents: List<Document>) : Task {
    val id = this[Tasks.id]
    val title = this[Tasks.title]
    val description = this[Tasks.description]
    val deadline = this[Tasks.deadline]
    val status = this[Tasks.status]
    val score = this[Tasks.score]
    val maxScore = this[Tasks.maxScore]

    return Task(
        id, topic, title, description, deadline, TaskStatus.valueOf(status), score, maxScore, documents
    )
}

fun ResultRow.toComment() : Comment {
    val id = this[Comments.id]
    val authorId = this[Comments.authorId]
    val targetId = this[Comments.targetId]
    val targetType = this[Comments.targetType] // 'DOCUMENT' ~ 'TASK'
    val content = this[Comments.content]
    val timestamp = this[Comments.timestamp]

    return Comment(
        id, authorId, targetId, TargetType.valueOf(targetType), content, timestamp
    )
}

fun ResultRow.toConsultation(consultant: Consultant) : Consultation {
    val id = this[Consultations.id]
    val title = this[Consultations.title]
    val studentId = this[Consultations.studentId]
    val startTime = this[Consultations.startTime]
    val endTime = this[Consultations.endTime]
    val location = this[Consultations.location]

    return Consultation(
        id, title, consultant, studentId,
        startTime.toInstant(getSystemTimeZone()),
        endTime.toInstant(getSystemTimeZone()),
        location
    )
}

fun ResultRow.toTopicApplication(student: User) : TopicApplication {
    val topicId = this[TopicApplications.topicId]
    val status = this[TopicApplications.status]
    return TopicApplication(topicId, student, ApplicationStatus.valueOf(status))
}