package hu.bme.aut.kovi.rocketassignment.domain.repository

import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Comment
import hu.bme.aut.kovi.rocketassignment.domain.models.TargetType

interface CommentRepository {
    suspend fun getCommentsForTarget(targetId: String, targetType: TargetType): DataResult<List<Comment>>
    suspend fun addComment(comment: Comment): DataResult<Comment>
    suspend fun deleteComment(commentId: String): DataResult<Boolean>
}