package com.example.equipmentservicelog.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.equipmentservicelog.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class RequestsListUiState(
    val requests: List<ServiceRequest> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: RequestCategory? = null,
    val selectedPriority: RequestPriority? = null,
    val selectedStatus: RequestStatus? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

data class RequestOperationState(
    val isRunning: Boolean = false,
    val errorMessage: String? = null
)

sealed interface RequestLoadState {
    data object Loading : RequestLoadState
    data class Loaded(val request: ServiceRequest?) : RequestLoadState
    data class Error(val message: String) : RequestLoadState
}

class RequestsViewModel(
    private val repository: RequestRepository,
    private val settings: RequestSettings? = null
) : ViewModel() {
    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<RequestCategory?>(null)
    private val selectedPriority = MutableStateFlow<RequestPriority?>(null)
    private val selectedStatus = MutableStateFlow<RequestStatus?>(null)
    private val mutableOperationState = MutableStateFlow(RequestOperationState())
    private var statusSelectedByUser = false

    val operationState: StateFlow<RequestOperationState> = mutableOperationState.asStateFlow()

    init {
        settings?.let { store ->
            viewModelScope.launch {
                try {
                    val savedStatus = store.lastStatusFilter.firstOrNull()
                    if (!statusSelectedByUser) selectedStatus.value = savedStatus
                } catch (error: Exception) {
                    if (error is CancellationException) throw error
                    mutableOperationState.update { it.copy(errorMessage = "Не удалось загрузить фильтр") }
                }
            }
        }
    }

    val uiState: StateFlow<RequestsListUiState> = combine(
        repository.getAll(), searchQuery, selectedCategory, selectedPriority, selectedStatus
    ) { allItems, query, category, priority, status ->
        val normalizedQuery = query.trim().lowercase()
        val filtered = allItems.filter { request ->
            (normalizedQuery.isEmpty() || request.title.lowercase().contains(normalizedQuery) ||
                request.room.lowercase().contains(normalizedQuery)) &&
                (category == null || request.category == category) &&
                (priority == null || request.priority == priority) &&
                (status == null || request.status == status)
        }
        RequestsListUiState(
            requests = filtered,
            searchQuery = query,
            selectedCategory = category,
            selectedPriority = priority,
            selectedStatus = status,
            isLoading = false
        )
    }.catch { error ->
        emit(RequestsListUiState(
            searchQuery = searchQuery.value,
            selectedCategory = selectedCategory.value,
            selectedPriority = selectedPriority.value,
            selectedStatus = selectedStatus.value,
            isLoading = false,
            errorMessage = error.localizedMessage ?: "Ошибка чтения базы"
        ))
    }.combine(operationState) { state, operation ->
        state.copy(errorMessage = state.errorMessage ?: operation.errorMessage)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RequestsListUiState())

    fun onSearchChange(query: String) { searchQuery.value = query }
    fun onCategoryChange(category: RequestCategory?) { selectedCategory.value = category }
    fun onPriorityChange(priority: RequestPriority?) { selectedPriority.value = priority }

    fun onStatusChange(status: RequestStatus?) {
        statusSelectedByUser = true
        selectedStatus.value = status
        viewModelScope.launch {
            try {
                settings?.saveStatusFilter(status)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableOperationState.update { it.copy(errorMessage = "Не удалось сохранить фильтр") }
            }
        }
    }

    fun observeRequest(id: Long): Flow<RequestLoadState> = repository.getById(id)
        .map<ServiceRequest?, RequestLoadState> { RequestLoadState.Loaded(it) }
        .catch { emit(RequestLoadState.Error(it.localizedMessage ?: "Не удалось загрузить заявку")) }

    fun clearOperationError() {
        mutableOperationState.update { it.copy(errorMessage = null) }
    }

    fun saveRequest(request: ServiceRequest, onComplete: () -> Unit) {
        runOperation("Не удалось сохранить заявку", { repository.save(request) }, onComplete)
    }

    fun deleteDraft(id: Long, onComplete: () -> Unit) {
        runOperation("Не удалось удалить черновик", { repository.deleteDraft(id) }, onComplete)
    }

    private fun runOperation(message: String, action: suspend () -> Unit, onComplete: () -> Unit) {
        if (mutableOperationState.value.isRunning) return
        mutableOperationState.value = RequestOperationState(isRunning = true)
        viewModelScope.launch {
            try {
                action()
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableOperationState.value = RequestOperationState(errorMessage = error.localizedMessage ?: message)
                return@launch
            } finally {
                mutableOperationState.update { it.copy(isRunning = false) }
            }
            onComplete()
        }
    }

    companion object {
        fun factory(repository: RequestRepository, settings: RequestSettings? = null): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(RequestsViewModel::class.java)) {
                        "Неизвестный класс ViewModel: ${modelClass.name}"
                    }
                    return modelClass.cast(RequestsViewModel(repository, settings))!!
                }
            }
    }
}
