package hu.bme.aut.kovi.rocketassignment.domain.repository

import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatMessage
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatPartner

interface ChatRepository {
    suspend fun getMessages(authorId: String, partnerId: String, amount: Int = 20) : DataResult<List<ChatMessage>>
    suspend fun sendMessage(authorId: String, recipientId: String, message: ChatMessage) : DataResult<Unit>
    suspend fun getPartners(userId: String) : DataResult<List<ChatPartner>>

    suspend fun markIncomingRead(userId: String, partnerId: String): DataResult<Unit> =
        DataResult.Error("Not supported")
}