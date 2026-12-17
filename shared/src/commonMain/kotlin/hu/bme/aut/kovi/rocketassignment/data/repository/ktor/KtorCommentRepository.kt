package hu.bme.aut.kovi.rocketassignment.data.repository.ktor

import hu.bme.aut.kovi.rocketassignment.data.network.ServerIPString
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Comment
import hu.bme.aut.kovi.rocketassignment.domain.models.TargetType
import hu.bme.aut.kovi.rocketassignment.domain.models.Task
import hu.bme.aut.kovi.rocketassignment.domain.repository.CommentRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

class KtorCommentRepository(
    private val httpClient: HttpClient
) : CommentRepository {

    private val baseUrl = "http://$ServerIPString:8080/api/comment"

    override suspend fun getCommentsForTarget(targetId: String, targetType: TargetType): DataResult<List<Comment>> {
        return try {
            val resp = httpClient.get("$baseUrl/$targetId") {
                parameter("type", targetType.toString())
            }
            if(resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body<List<Comment>>())
            } else {
                DataResult.Error("Nem sikerült betölteni a kommenteket")
            }
        } catch (e: Exception) {
            DataResult.Error("Nem sikerült betölteni a kommenteket: $e (${e.message})")
        }
    }

    override suspend fun addComment(comment: Comment): DataResult<Comment> {
        return try {
            val response = httpClient.post("$baseUrl/create") {
                contentType(ContentType.Application.Json)
                setBody(comment)
            }
            if (response.status == HttpStatusCode.Created) {
                DataResult.Success(response.body())
            } else {
                DataResult.Error("Nem sikerült elküldeni az üzenetet: ${response.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Küldési hiba: ${e.message}")
        }
    }

    override suspend fun deleteComment(commentId: String): DataResult<Boolean> {
        return try {
            val resp = httpClient.delete("$baseUrl/$commentId")
            if(resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body())
            } else {
                DataResult.Error("Sikertelen komment törlés, id: $commentId")
            }
        } catch (e: Exception) {
            DataResult.Error("Nem sikerült törölni a kommentet", e)
        }
    }
}