package hu.bme.aut.kovi.rocketassignment.data.repository.ktor

import hu.bme.aut.kovi.rocketassignment.data.network.ServerIPString
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicApplication
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import hu.bme.aut.kovi.rocketassignment.domain.repository.TopicRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

class KtorTopicRepository(
    private val httpClient: HttpClient
) : TopicRepository {

    private val baseUrl = "http://$ServerIPString:8080/api/topic"

    override suspend fun getTopics(): DataResult<List<Topic>> {
        return try {
            val resp = httpClient.get("$baseUrl/all")
            if(resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body<List<Topic>>())
            } else {
                DataResult.Error("Nem sikerült betölteni a témákat")
            }

        } catch (e: Exception) {
            DataResult.Error("Nem sikerült betölteni a témákat", e)
        }
    }

    override suspend fun getTopicById(topicId: String): DataResult<Topic> {
        return try {
            val resp = httpClient.get("$baseUrl/$topicId")
            if(resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body<Topic>())
            } else {
                DataResult.Error("Nem sikerült betölteni a témákat")
            }
        } catch (e: Exception) {
            DataResult.Error("Hiba a téma lekérésekor", e)
        }
    }

    override suspend fun createTopic(topic: Topic): DataResult<Topic> {
        return try {
            val response = httpClient.post("$baseUrl/add") {
                contentType(ContentType.Application.Json)
                setBody(topic)
            }

            if (response.status == HttpStatusCode.Created) {
                DataResult.Success(response.body<Topic>())
            } else {
                DataResult.Error("Nem sikerült elküldeni az üzenetet: ${response.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Küldési hiba: ${e.message}")
        }
    }

    override suspend fun updateTopic(updatedTopic: Topic): DataResult<Topic> {
        return try {
            val resp = httpClient.put("$baseUrl/modify") {
                contentType(ContentType.Application.Json)
                setBody(updatedTopic)
            }
            if (resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body<Topic>())
            } else {
                DataResult.Error("Nem sikerült elküldeni az üzenetet: ${resp.status}")
            }
        } catch(e: Exception) {
            DataResult.Error("Küldési hiba: ${e.message}")
        }
    }

    override suspend fun applyForTopic(topicId: String, student: User): DataResult<Topic> {
        return try {
            val response = httpClient.post("$baseUrl/apply") {
                contentType(ContentType.Application.Json)
                setBody(TopicApplication(topicId, student))
            }

            if (response.status == HttpStatusCode.Created) {
                DataResult.Success(response.body<Topic>())
            } else {
                DataResult.Error("Nem sikerült elküldeni az üzenetet: ${response.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Küldési hiba: ${e.message}")
        }
    }

    override suspend fun processUserApplication(application: TopicApplication): DataResult<Topic> {
        return try {
            val response = httpClient.post("$baseUrl/apply/${application.student.id}") {
                contentType(ContentType.Application.Json)
                setBody(application)
            }

            if (response.status == HttpStatusCode.OK) {
                DataResult.Success(response.body<Topic>())
            } else {
                val message = response.bodyAsText().ifBlank {
                    "Nem sikerült elküldeni az üzenetet: ${response.status}"
                }
                DataResult.Error(message)
            }
        } catch (e: Exception) {
            DataResult.Error("Küldési hiba: ${e.message}")
        }
    }
}