package hu.bme.aut.kovi.rocketassignment.domain.repository

import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Document
import hu.bme.aut.kovi.rocketassignment.domain.models.Task

interface TaskRepository {
    suspend fun getAllTasks(): DataResult<List<Task>>
    suspend fun getTasksForUser(userId: String): DataResult<List<Task>>
    suspend fun getTasksForTopic(topicId: String): DataResult<List<Task>>
    suspend fun getTaskById(taskId: String): DataResult<Task>
    suspend fun createTask(task: Task): DataResult<Task>
    suspend fun updateTask(task: Task): DataResult<Task>
    suspend fun uploadTaskAttachment(
        document: Document,
        fileBytes: ByteArray
    ): DataResult<Document>
}