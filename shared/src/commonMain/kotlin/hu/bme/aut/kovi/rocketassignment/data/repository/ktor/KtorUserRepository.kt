package hu.bme.aut.kovi.rocketassignment.data.repository.ktor

import hu.bme.aut.kovi.rocketassignment.data.network.ServerIPString
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.LoginRequest
import hu.bme.aut.kovi.rocketassignment.domain.models.Student
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import hu.bme.aut.kovi.rocketassignment.domain.repository.UserRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

class KtorUserRepository(
    private val httpClient: HttpClient
) : UserRepository {

    private val baseUrl = "http://$ServerIPString:8080/api/users"

    override suspend fun getUserProfile(userId: String): DataResult<User> {
        return try {
            val resp = httpClient.get("$baseUrl/$userId")
            if (resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body<User>())
            } else {
                DataResult.Error("Nem sikerült elküldeni az üzenetet: ${resp.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Nem sikerült lekérdezni a felhasználót", e)
        }
    }

    override suspend fun getAppliedStudents(consultantId: String): DataResult<List<Student>> {
        return try {
            val resp = httpClient.get("$baseUrl/appliedStudents/$consultantId")
            if (resp.status == HttpStatusCode.OK) {
                DataResult.Success(resp.body<List<Student>>())
            } else {
                DataResult.Error("Nem sikerült elküldeni az üzenetet: ${resp.status}")
            }
        } catch (e: Exception) {
            DataResult.Error("Hiba a jelentkezők lekérdezésekor: ", e)
        }
    }

    override suspend fun loginUser(
        username: String,
        password: String
    ): DataResult<User> {
        return try {
            val response = httpClient.post("$baseUrl/login") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequest(username, password))
            }
            when (response.status) {
                HttpStatusCode.OK -> {
                    DataResult.Success(response.body())
                }
                HttpStatusCode.Unauthorized -> {
                    DataResult.Error("Hibás felhasználónév vagy jelszó!")
                }
                else -> {
                    DataResult.Error("Nem sikerült elküldeni az üzenetet: ${response.status}")
                }
            }
        } catch(e: Exception) {
            DataResult.Error("Sikertelen művelet", e)
        }
    }
}