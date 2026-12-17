package hu.bme.aut.kovi.rocketassignment.repository

import hu.bme.aut.kovi.rocketassignment.database.DatabaseFactory.dbQuery
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Documents
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Tasks
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.TopicApplications
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Topics
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Users
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Document
import hu.bme.aut.kovi.rocketassignment.domain.models.Task
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import hu.bme.aut.kovi.rocketassignment.domain.repository.TaskRepository
import hu.bme.aut.kovi.rocketassignment.libs.getSystemTimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inSubQuery
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.math.max

class MySQLTaskRepository : TaskRepository {

    override suspend fun getAllTasks(): DataResult<List<Task>> = dbQuery {
        try {
            val tasks = Tasks
                .selectAll()
                .orderBy(Tasks.deadline)
                .mapNotNull { taskO ->
                    val documents = Documents
                        .selectAll()
                        .where { Documents.taskId eq taskO[Tasks.id] }
                        .map {
                            Document(
                                id = it[Documents.id],
                                uploaderId = it[Documents.uploaderId],
                                taskId = it[Documents.taskId],
                                fileName = it[Documents.fileName],
                                fileUrl = it[Documents.fileUrl],
                                uploadDate = it[Documents.uploadDate].toInstant(getSystemTimeZone()),
                                score = it[Documents.score]
                            )
                        }

                    buildTaskObj(taskO, documents)
                }
            DataResult.Success(tasks)
        } catch (e: Exception) {
            DataResult.Error("Failed to fetch tasks: ${e.message}")
        }
    }

    override suspend fun getTasksForUser(userId: String): DataResult<List<Task>> = dbQuery {
        try {
            val tasks = Tasks
                .selectAll()
                .where { Tasks.topicId inSubQuery
                        Topics
                            .select(Topics.id)
                            .where { Topics.studentId eq userId }
                }
                .orderBy(Tasks.deadline)
                .mapNotNull { taskO ->
                    val documents = Documents
                        .selectAll()
                        .where { Documents.taskId eq taskO[Tasks.id] }
                        .map {
                            Document(
                                id = it[Documents.id],
                                uploaderId = it[Documents.uploaderId],
                                taskId = it[Documents.taskId],
                                fileName = it[Documents.fileName],
                                fileUrl = it[Documents.fileUrl],
                                uploadDate = it[Documents.uploadDate].toInstant(getSystemTimeZone()),
                                score = it[Documents.score]
                            )
                        }
                    buildTaskObj(taskO, documents)
                }
            DataResult.Success(tasks)
        } catch (e: Exception) {
            DataResult.Error("Failed to fetch tasks: ${e.message}")
        }
    }

    override suspend fun getTasksForTopic(topicId: String): DataResult<List<Task>> = dbQuery {
        try {
            val tasks = Tasks
                .selectAll()
                .where { Tasks.topicId eq topicId }
                .orderBy(Tasks.deadline)
                .mapNotNull { taskO ->
                    val documents = Documents
                        .selectAll()
                        .where { Documents.taskId eq taskO[Tasks.id] }
                        .map {
                            Document(
                                id = it[Documents.id],
                                uploaderId = it[Documents.uploaderId],
                                taskId = it[Documents.taskId],
                                fileName = it[Documents.fileName],
                                fileUrl = it[Documents.fileUrl],
                                uploadDate = it[Documents.uploadDate].toInstant(getSystemTimeZone()),
                                score = it[Documents.score]
                            )
                        }
                    buildTaskObj(taskO, documents)
                }
            DataResult.Success(tasks)
        } catch (e: Exception) {
            DataResult.Error("Failed to fetch tasks: ${e.message}")
        }
    }

    override suspend fun getTaskById(taskId: String): DataResult<Task> = dbQuery {
        try {
            val taskRow = Tasks
                .selectAll()
                .where { Tasks.id eq taskId }
                .singleOrNull()

            if (taskRow == null) {
                return@dbQuery DataResult.Error("No task with id $taskId")
            }

            val documents = Documents
                .selectAll()
                .where { Documents.taskId eq taskId }
                .map {
                    Document(
                        id = it[Documents.id],
                        uploaderId = it[Documents.uploaderId],
                        taskId = it[Documents.taskId],
                        fileName = it[Documents.fileName],
                        fileUrl = it[Documents.fileUrl],
                        uploadDate = it[Documents.uploadDate].toInstant(getSystemTimeZone()),
                        score = it[Documents.score]
                    )
                }
            val task = buildTaskObj(taskRow, documents)
            DataResult.Success(task!!)
        } catch (e: Exception) {
            DataResult.Error("Failed to fetch task with id $taskId : ${e.message}")
        }
    }

    override suspend fun createTask(task: Task): DataResult<Task> = dbQuery {
        try {
            Tasks.insert { row ->
                row[id] = task.id
                row[topicId] = task.topic.id
                row[title] = task.title
                row[description] = task.description
                row[deadline] = task.deadline
                row[status] = task.status.toString()
                row[score] = task.score
                row[maxScore] = task.maxScore
            }
            DataResult.Success(task)
        } catch (e: Exception) {
            DataResult.Error("Failed to create task: ${e.message}")
        }
    }

    override suspend fun updateTask(task: Task): DataResult<Task> = dbQuery {
        try {
            Tasks.update({Tasks.id eq task.id}) {
                it[Tasks.topicId] = task.topic.id
                it[Tasks.title] = task.title
                it[Tasks.description] = task.description
                it[Tasks.deadline] = task.deadline
                it[Tasks.status] = task.status.toString()
                it[Tasks.score] = task.score
                it[Tasks.maxScore] = task.maxScore
            }
            DataResult.Success(task)
        } catch (e: Exception) {
            DataResult.Error("Failed to update task ${task.id}: ${e.message}")
        }
    }

    override suspend fun uploadTaskAttachment(
        document: Document,
        fileBytes: ByteArray
    ): DataResult<Document> = dbQuery {
        try {
            Documents.insert { row ->
                row[id] = document.id
                row[uploaderId] = document.uploaderId
                row[taskId] = document.taskId
                row[fileName] = document.fileName
                row[fileUrl] = document.fileUrl!!
                row[uploadDate] = document.uploadDate.toLocalDateTime(getSystemTimeZone())
                row[score] = document.score
            }
            DataResult.Success(document)
        } catch (e: Exception) {
            DataResult.Error("Failed to upload file for task ${document.taskId}: ${e.message}")
        }
    }

    private fun buildTaskObj(row: ResultRow, documents: List<Document>) : Task? {
        val topic = Topics
            .selectAll()
            .where { Topics.id eq row[Tasks.topicId] }
            .mapNotNull { tpc ->
                val cons = Users
                    .selectAll()
                    .where { Users.id eq tpc[Topics.consultantId] }
                    .map { u -> u.toUser() }
                    .single() as? Consultant

                val pendings = TopicApplications
                    .selectAll()
                    .where { TopicApplications.topicId eq tpc[Topics.id] }
                    .mapNotNull { pa ->
                        val student = Users
                            .selectAll()
                            .where { Users.id eq pa[TopicApplications.studentId] }
                            .map { u -> u.toUser() }
                            .singleOrNull()
                        if(student == null) null
                        else pa.toTopicApplication(student)
                    }
                if(cons != null) {
                    tpc.toTopic(cons, pendings)
                } else null
            }
            .singleOrNull()
        if(topic != null) {
            return row.toTask(topic, documents)
        }
        return null
    }
}