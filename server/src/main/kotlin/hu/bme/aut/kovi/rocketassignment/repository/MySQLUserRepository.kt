package hu.bme.aut.kovi.rocketassignment.repository

import hu.bme.aut.kovi.rocketassignment.database.DatabaseFactory.dbQuery
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Topics
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Users
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Consultant
import hu.bme.aut.kovi.rocketassignment.domain.models.Student
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import hu.bme.aut.kovi.rocketassignment.domain.repository.UserRepository
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inSubQuery
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll

class MySQLUserRepository : UserRepository {

    override suspend fun getUserProfile(userId: String): DataResult<User> = dbQuery {
        try {
            val user = Users
                .selectAll()
                .where { Users.id eq userId }
                .singleOrNull()
                ?.toUser()
            if(user == null)
                DataResult.Error("No user with ID: $userId")
            else
                DataResult.Success(user)
        } catch (e: Exception) {
            DataResult.Error("Failed to fetch user: ${e.message}")
        }
    }

    override suspend fun getAppliedStudents(consultantId: String): DataResult<List<Student>> = dbQuery {
        try {
            val consultant = Users
                .selectAll()
                .where { Users.id eq consultantId }
                .singleOrNull()
                ?.toUser()
            if(consultant == null)
                DataResult.Error("No consultant with ID: $consultantId")
            else {
                val students = Users
                    .selectAll()
                    .where { Users.id inSubQuery
                            Topics
                                .select(Topics.studentId)
                                .where { Topics.consultantId eq consultantId }
                    }
                    .distinct()
                    .map { it.toUser() as Student }

                DataResult.Success(students)
            }
        } catch (e: Exception) {
            DataResult.Error("Failed to fetch students for consultant $consultantId : ${e.message}")
        }
    }

    override suspend fun loginUser(
        username: String,
        password: String
    ): DataResult<User> = dbQuery {

        try {
            val user = Users
                .selectAll()
                .where { Users.name eq username and (Users.password eq password) }
                .singleOrNull()
                ?.toUser()

            if(user == null)
                DataResult.Error("Wrong username or password.")
            else DataResult.Success(user)
        } catch (e: Exception) {
            DataResult.Error("Failed to authenticate user: ${e.message}")
        }
    }
}