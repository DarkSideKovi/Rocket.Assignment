package hu.bme.aut.kovi.rocketassignment.data.repository.ktor

import hu.bme.aut.kovi.rocketassignment.data.network.ServerIPString
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Document
import hu.bme.aut.kovi.rocketassignment.domain.models.LoginRequest
import hu.bme.aut.kovi.rocketassignment.domain.models.Task
import hu.bme.aut.kovi.rocketassignment.domain.repository.TaskRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.utils.io.InternalAPI
import kotlinx.serialization.json.Json

class KtorTaskRepository(
    private val httpClient: HttpClient
) : TaskRepository {
    private val baseUrl = "http://$ServerIPString:8080/api/task"

    override suspend fun getAllTasks(): DataResult<List<Task>> {
        return try {
            val resp = httpClient.get("$baseUrl/all")
            if(resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body<List<Task>>())
            } else {
                DataResult.Error("Nem sikerült betölteni a feladatokat")
            }
        } catch (e: Exception) {
            DataResult.Error("Nem sikerült betölteni a feladatokat: $e")
        }
    }

    override suspend fun getTasksForUser(userId: String): DataResult<List<Task>> {
        return try {
            val resp = httpClient.get("$baseUrl/user/$userId")
            if(resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body<List<Task>>())
            } else {
                DataResult.Error("Nem sikerült betölteni a feladatokat $userId felhasználónak: ${resp.bodyAsText()}")
            }
        } catch (e: Exception) {
            DataResult.Error("Hiba a feladatok betöltésekor.")
        }
    }

    override suspend fun getTasksForTopic(topicId: String): DataResult<List<Task>> {
        return try {
            val resp = httpClient.get("$baseUrl/topic/$topicId")
            if(resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body<List<Task>>())
            } else {
                DataResult.Error("Nem sikerült betölteni a feladatokat a $topicId feladathoz: ${resp.bodyAsText()}")
            }
        } catch (e: Exception) {
            DataResult.Error("Hiba a feladatok betöltésekor.")
        }
    }

    override suspend fun getTaskById(taskId: String): DataResult<Task> {
        return try {
            val resp = httpClient.get("$baseUrl/$taskId")
            if(resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body<Task>())
            } else {
                DataResult.Error("Nem sikerült betölteni a feladatot")
            }
        } catch (e: Exception) {
            DataResult.Error("Hiba a feladat lekérésekor", e)
        }
    }

    override suspend fun createTask(task: Task): DataResult<Task> {
        return try {
            val response = httpClient.post("$baseUrl/create") {
                contentType(ContentType.Application.Json)
                setBody(task)
            }
            if (response.status == HttpStatusCode.Created) {
                DataResult.Success(response.body())
            } else {
                DataResult.Error("Nem sikerült létrehozni a feladatot: ${response.status}")
            }
        } catch(e: Exception) {
            DataResult.Error("Sikertelen művelet: ${e.message}", e)
        }
    }

    override suspend fun updateTask(task: Task): DataResult<Task> {
        return try {
            val response = httpClient.patch("$baseUrl/update") {
                contentType(ContentType.Application.Json)
                setBody(task)
            }
            if (response.status == HttpStatusCode.OK) {
                DataResult.Success(response.body())
            } else {
                DataResult.Error("Nem sikerült módosítani a feladatot: ${response.status}")
            }
        } catch(e: Exception) {
            DataResult.Error("Sikertelen művelet: ${e.message}", e)
        }
    }

    @OptIn(InternalAPI::class)
    override suspend fun uploadTaskAttachment(document: Document, fileBytes: ByteArray): DataResult<Document> {
        return try {
            val response = httpClient.submitFormWithBinaryData(
                url = "$baseUrl/upload",
                formData = formData {
                    val documentJsonString = Json.encodeToString(document)
                    append("document", documentJsonString)
                    append("file", fileBytes, Headers.build {
                        append(HttpHeaders.ContentType, "application/octet-stream")
                        append(HttpHeaders.ContentDisposition, "form-data; name=\"file\"; filename=\"${document.fileName}\"")
                    })
                }
            )

            if (response.status == HttpStatusCode.Created) {
                DataResult.Success(response.body())
            } else {
                DataResult.Error("Feltöltés sikertelen: ${response.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Hálózati hiba: ${e.message}")
        }
    }
}