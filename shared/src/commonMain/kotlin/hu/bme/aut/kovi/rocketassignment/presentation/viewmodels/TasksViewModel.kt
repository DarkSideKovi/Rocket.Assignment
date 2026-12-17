package hu.bme.aut.kovi.rocketassignment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.manager.SessionManager
import hu.bme.aut.kovi.rocketassignment.domain.models.Document
import hu.bme.aut.kovi.rocketassignment.domain.models.Task
import hu.bme.aut.kovi.rocketassignment.domain.models.TaskStatus
import hu.bme.aut.kovi.rocketassignment.domain.models.Topic
import hu.bme.aut.kovi.rocketassignment.domain.repository.TaskRepository
import hu.bme.aut.kovi.rocketassignment.presentation.state.TasksUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

class TasksViewModel(
    private val taskRepository: TaskRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(TasksUiState())
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    val loggedInUserId = sessionManager.loggedInUserId

    fun loadAllTasks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = taskRepository.getAllTasks()) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, tasks = result.data)
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                is DataResult.Loading -> {
                    _uiState.update {
                        it.copy(isLoading = true)
                    }
                }
            }
        }
    }

    fun getTasksForLoggedInUser() {
        viewModelScope.launch {
            loggedInUserId.value?.let {
                getTasksForUser(it)
            }
        }
    }

    fun getTasksForUser(userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = taskRepository.getTasksForUser(userId)) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, tasks = result.data)
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                is DataResult.Loading -> {
                    _uiState.update {
                        it.copy(isLoading = true)
                    }
                }
            }
        }
    }

    fun getTasksForTopic(topic: Topic) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = taskRepository.getTasksForTopic(topic.id)) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, tasks = result.data)
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                is DataResult.Loading -> {
                    _uiState.update {
                        it.copy(isLoading = true)
                    }
                }
            }
        }
    }

    fun addScore(task: Task, score: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val newTask = task.copy(score = score, status = TaskStatus.CLOSED)

            when (val result = taskRepository.updateTask(newTask)) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, tasks = it.tasks.map { t ->
                            if (t.id == result.data.id) result.data else t
                        })
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                is DataResult.Loading -> {
                    _uiState.update {
                        it.copy(isLoading = true)
                    }
                }
            }
        }
    }

    fun createTask(task: Task) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = taskRepository.createTask(task)) {
                is DataResult.Success -> {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            tasks = currentState.tasks + result.data
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                is DataResult.Loading -> {
                    _uiState.update {
                        it.copy(isLoading = true)
                    }
                }
            }
        }
    }

    fun markAsDone(task: Task) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val newTask = task.copy(status = TaskStatus.CLOSED)

            when (val result = taskRepository.updateTask(newTask)) {
                is DataResult.Success -> {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            tasks = currentState.tasks.map { if (it.id == result.data.id) result.data else it }
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.message)
                    }
                }
                is DataResult.Loading -> {
                    _uiState.update {
                        it.copy(isLoading = true)
                    }
                }
            }
        }
    }

    fun uploadFileForTask(taskId: String, fileName: String, fileBytes: ByteArray) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isUploadLoading = true, error = null) }

                val currentUserId = loggedInUserId.value
                if (currentUserId == null) {
                    _uiState.update { it.copy(isUploadLoading = false, error = "Nem található bejelentkezett felhasználó!") }
                    return@launch
                }

                val partialDocu = Document(
                    uploaderId = currentUserId,
                    taskId = taskId,
                    fileName = fileName,
                    uploadDate = Clock.System.now()
                )

                when (val result = taskRepository.uploadTaskAttachment(partialDocu, fileBytes)) {
                    is DataResult.Success -> {
                        print("SUCCESS")
                        _uiState.update { currentState ->
                            val task = currentState.tasks.find { it.id == taskId }
                            if (task != null) {
                                val currentDocus = task.documents
                                currentState.copy(
                                    isUploadLoading = false,
                                    tasks = currentState.tasks.map {
                                        if (it.id == taskId) it.copy(documents = currentDocus + result.data) else it
                                    }
                                )
                            } else {
                                currentState.copy(isUploadLoading = false, error = "A feladat nem található.")
                            }
                        }
                    }
                    is DataResult.Error -> {
                        print("FAILED")
                        _uiState.update {
                            it.copy(isUploadLoading = false, error = result.message)
                        }
                    }
                    is DataResult.Loading -> {
                        print("LOADING")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isUploadLoading = false, error = "Váratlan hiba: ${e.message}")
                }
            }
        }
    }
}