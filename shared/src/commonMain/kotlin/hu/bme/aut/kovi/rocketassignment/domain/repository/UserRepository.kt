package hu.bme.aut.kovi.rocketassignment.domain.repository

import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Student
import hu.bme.aut.kovi.rocketassignment.domain.models.User

interface UserRepository {
    suspend fun getUserProfile(userId: String): DataResult<User>
    suspend fun getAppliedStudents(consultantId: String): DataResult<List<Student>>
    suspend fun loginUser(username: String, password: String): DataResult<User>
}