package hu.bme.aut.kovi.rocketassignment.domain.repository

import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicApplication
import hu.bme.aut.kovi.rocketassignment.domain.models.User

interface TopicRepository {
    suspend fun getTopics(): DataResult<List<Topic>>
    suspend fun getTopicById(topicId: String): DataResult<Topic>
    suspend fun createTopic(topic: Topic): DataResult<Topic>
    suspend fun updateTopic(updatedTopic: Topic) : DataResult<Topic>
    suspend fun applyForTopic(topicId: String, student: User): DataResult<Topic>
    suspend fun processUserApplication(application: TopicApplication): DataResult<Topic>
}