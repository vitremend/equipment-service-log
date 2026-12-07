package com.example.equipmentservicelog.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.equipmentservicelog.data.*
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

class RequestsViewModel(
    private val repository: RequestRepository,
    private val settings: SettingsDataStore? = null
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<RequestCategory?>(null)
    private val selectedPriority = MutableStateFlow<RequestPriority?>(null)
    private val selectedStatus = MutableStateFlow<RequestStatus?>(null)

    init {
        settings?.let { ds ->
            viewModelScope.launch {
                ds.lastStatusFilter.firstOrNull()?.let { savedStatus ->
                    selectedStatus.value = savedStatus
                }
            }
        }
    }

    val uiState: StateFlow<RequestsListUiState> = combine(
        repository.getAll(),
        searchQuery,
        selectedCategory,
        selectedPriority,
        selectedStatus
    ) { allItems, query, cat, prio, status ->
        val q = query.trim().lowercase()
        val filtered = allItems.filter { req ->
            val matchesQuery = q.isEmpty() ||
                    req.title.lowercase().contains(q) ||
                    req.room.lowercase().contains(q)
            val matchesCat = cat == null || req.category == cat
            val matchesPrio = prio == null || req.priority == prio
            val matchesStatus = status == null || req.status == status
            matchesQuery && matchesCat && matchesPrio && matchesStatus
        }
        RequestsListUiState(
            requests = filtered,
            searchQuery = query,
            selectedCategory = cat,
            selectedPriority = prio,
            selectedStatus = status,
            isLoading = false
        )
    }.catch { e ->
        emit(RequestsListUiState(isLoading = false, errorMessage = e.localizedMessage ?: "Ошибка чтения базы"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RequestsListUiState(isLoading = true)
    )

    fun onSearchChange(newQuery: String) { searchQuery.value = newQuery }
    fun onCategoryChange(cat: RequestCategory?) { selectedCategory.value = cat }
    fun onPriorityChange(prio: RequestPriority?) { selectedPriority.value = prio }
    fun onStatusChange(status: RequestStatus?) {
        selectedStatus.value = status
        viewModelScope.launch { settings?.saveStatusFilter(status) }
    }

    fun getRequestById(id: Long): Flow<ServiceRequest?> = repository.getById(id)

    fun saveRequest(request: ServiceRequest, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.save(request)
            onComplete()
        }
    }

    fun deleteDraft(id: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteDraft(id)
            onComplete()
        }
    }

    companion object {
        fun factory(repository: RequestRepository, settings: SettingsDataStore? = null): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RequestsViewModel(repository, settings) as T
                }
            }
    }
}
