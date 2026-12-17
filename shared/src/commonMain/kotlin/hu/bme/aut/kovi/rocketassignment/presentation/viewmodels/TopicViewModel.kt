package hu.bme.aut.kovi.rocketassignment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.models.ApplicationStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.models.TopicApplication
import hu.bme.aut.kovi.rocketassignment.domain.models.User
import hu.bme.aut.kovi.rocketassignment.domain.repository.TopicRepository
import hu.bme.aut.kovi.rocketassignment.presentation.state.TopicsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TopicsViewModel(
    private val topicRepository: TopicRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(TopicsUiState())
    val uiState: StateFlow<TopicsUiState> = _uiState.asStateFlow()

    fun loadTopics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = topicRepository.getTopics()) {
                is DataResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, topics = result.data)
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    fun loadTopicById(topicId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = topicRepository.getTopicById(topicId)) {
                is DataResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, selectedTopic = result.data)
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    fun applyForTopic(topicId: String, student: User) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = topicRepository.applyForTopic(topicId, student)) {
                is DataResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
                is DataResult.Success -> {
                    _uiState.update { currentState ->
                        val updatedList = currentState.topics.map {
                            if (it.id == topicId) result.data else it
                        }
                        currentState.copy(isLoading = false, topics = updatedList)
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    fun acceptApplication(application: TopicApplication) {
        processApplication(application, true)
    }

    fun denyApplication(application: TopicApplication) {
        processApplication(application, false)
    }

    private fun processApplication(application: TopicApplication, accepted: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val newAppl = if(accepted) {
                application.copy(status = ApplicationStatus.ACCEPTED)
            } else {
                application.copy(status = ApplicationStatus.DENIED)
            }
            when(val res = topicRepository.processUserApplication(newAppl)) {
                is DataResult.Success -> loadTopics()
                is DataResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = res.message)
                }
                DataResult.Loading -> _uiState.update { it.copy(isLoading = true) }
            }
        }
    }

    fun createTopic(topic: Topic) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = topicRepository.createTopic(topic)) {
                is DataResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
                is DataResult.Success -> {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            topics = currentState.topics + result.data
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
            }
        }
    }

    fun updateTopic(updatedTopic: Topic) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val res = topicRepository.updateTopic(updatedTopic)) {
                is DataResult.Loading -> _uiState.update { it.copy(isLoading = true) }
                is DataResult.Success -> {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            topics = currentState.topics.map { if (it.id == updatedTopic.id) updatedTopic else it }
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = res.message)
                    }
                }
            }
        }
    }
}