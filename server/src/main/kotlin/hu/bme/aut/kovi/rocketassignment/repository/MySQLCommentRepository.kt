package hu.bme.aut.kovi.rocketassignment.repository

import hu.bme.aut.kovi.rocketassignment.database.DatabaseFactory.dbQuery
import hu.bme.aut.kovi.rocketassignment.database.exposedtables.Comments
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Comment
import hu.bme.aut.kovi.rocketassignment.domain.models.TargetType
import hu.bme.aut.kovi.rocketassignment.domain.repository.CommentRepository
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll

class MySQLCommentRepository : CommentRepository {

    override suspend fun getCommentsForTarget(
        targetId: String,
        targetType: TargetType
    ): DataResult<List<Comment>> = dbQuery {
        try {
            val comments = Comments
                .selectAll()
                .where { Comments.targetType eq targetType.toString() and (Comments.targetId eq targetId) }
                .orderBy(Comments.timestamp, SortOrder.DESC)
                // .limit(20)
                .map { it.toComment() }
                .reversed()
            DataResult.Success(comments)
        } catch (e: Exception) {
            DataResult.Error("Failed to load comments for targetId $targetId : ${e.message}")
        }
    }

    override suspend fun addComment(comment: Comment): DataResult<Comment> = dbQuery {
        try {
            Comments.insert { row ->
                row[id] = comment.id
                row[authorId] = comment.authorId
                row[targetId] = comment.targetId
                row[targetType] = comment.targetType.toString()
                row[content] = comment.content
                row[timestamp] = comment.timestamp
            }
            DataResult.Success(comment)
        } catch (e: Exception) {
            DataResult.Error("Failed to create comment: ${e.message}")
        }
    }

    override suspend fun deleteComment(commentId: String): DataResult<Boolean> = dbQuery {
        try {
            Comments.deleteWhere { Comments.id eq commentId }
            DataResult.Success(true)
        } catch (e: Exception) {
            DataResult.Error("Failed to delete comment: ${e.message}")
        }
    }
}