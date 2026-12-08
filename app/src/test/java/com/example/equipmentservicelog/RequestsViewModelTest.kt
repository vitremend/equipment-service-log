package com.example.equipmentservicelog

import androidx.lifecycle.ViewModelStore
import com.example.equipmentservicelog.data.*
import com.example.equipmentservicelog.ui.viewmodel.RequestLoadState
import com.example.equipmentservicelog.ui.viewmodel.RequestsViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class RequestsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    private val request = ServiceRequest(1, "Проектор", "Нет изображения", "304", RequestCategory.PROJECTOR, RequestPriority.NORMAL, RequestStatus.NEW, createdAt = 1)

    @Before
    fun setUp() { Dispatchers.setMain(dispatcher) }

    @After
    fun tearDown() {
        store.clear()
        Dispatchers.resetMain()
    }

    private fun model(repository: RequestRepository, settings: RequestSettings? = null): RequestsViewModel {
        return RequestsViewModel(repository, settings).also { store.put("requests", it) }
    }

    @Test
    fun repeatedSaveWhilePendingWritesOnlyOnce() = runTest {
        val gate = CompletableDeferred<Unit>()
        val repository = TestRepository().apply { saveGate = gate }
        val viewModel = model(repository)
        var completed = 0
        viewModel.saveRequest(request) { completed++ }
        viewModel.saveRequest(request) { completed++ }
        runCurrent()
        assertTrue(viewModel.operationState.value.isRunning)
        assertEquals(1, repository.saveCalls)
        gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(1, completed)
        assertFalse(viewModel.operationState.value.isRunning)
    }

    @Test
    fun failedSaveKeepsScreenOpenAndCanBeRetried() = runTest {
        val repository = TestRepository().apply { saveError = IOException("Нет места") }
        val viewModel = model(repository)
        var completed = false
        viewModel.saveRequest(request) { completed = true }
        advanceUntilIdle()
        assertFalse(completed)
        assertFalse(viewModel.operationState.value.isRunning)
        assertEquals("Нет места", viewModel.operationState.value.errorMessage)
        repository.saveError = null
        viewModel.saveRequest(request) { completed = true }
        advanceUntilIdle()
        assertTrue(completed)
        assertNull(viewModel.operationState.value.errorMessage)
    }

    @Test
    fun failedDeleteDoesNotCallCompletion() = runTest {
        val viewModel = model(TestRepository().apply { deleteError = IOException("Ошибка удаления") })
        var completed = false
        viewModel.deleteDraft(1) { completed = true }
        advanceUntilIdle()
        assertFalse(completed)
        assertFalse(viewModel.operationState.value.isRunning)
        assertEquals("Ошибка удаления", viewModel.operationState.value.errorMessage)
    }

    @Test
    fun lateSavedFilterDoesNotOverrideUserChoice() = runTest {
        val gate = CompletableDeferred<Unit>()
        val settings = object : RequestSettings {
            override val lastStatusFilter = flow {
                gate.await()
                emit(RequestStatus.DONE)
            }
            override suspend fun saveStatusFilter(status: RequestStatus?) = Unit
        }
        val viewModel = model(TestRepository(), settings)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        runCurrent()
        viewModel.onStatusChange(RequestStatus.NEW)
        gate.complete(Unit)
        runCurrent()
        assertEquals(RequestStatus.NEW, viewModel.uiState.value.selectedStatus)
    }

    @Test
    fun filterReadFailureDoesNotCrashViewModel() = runTest {
        val settings = object : RequestSettings {
            override val lastStatusFilter: Flow<RequestStatus?> = flow { throw IOException("Ошибка чтения") }
            override suspend fun saveStatusFilter(status: RequestStatus?) = Unit
        }
        val viewModel = model(TestRepository(), settings)
        runCurrent()
        assertEquals("Не удалось загрузить фильтр", viewModel.operationState.value.errorMessage)
    }

    @Test
    fun filterWriteFailureKeepsSelectedFilter() = runTest {
        val settings = object : RequestSettings {
            override val lastStatusFilter = flowOf<RequestStatus?>(null)
            override suspend fun saveStatusFilter(status: RequestStatus?) { throw IOException("Ошибка записи") }
        }
        val viewModel = model(TestRepository(), settings)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        runCurrent()
        viewModel.onStatusChange(RequestStatus.NEW)
        runCurrent()
        assertEquals(RequestStatus.NEW, viewModel.uiState.value.selectedStatus)
        assertEquals("Не удалось сохранить фильтр", viewModel.operationState.value.errorMessage)
    }

    @Test
    fun searchAndFiltersContinueToWorkTogether() = runTest {
        val repository = TestRepository(listOf(request, request.copy(id = 2, title = "Сеть", category = RequestCategory.NETWORK)))
        val viewModel = model(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
        runCurrent()
        viewModel.onSearchChange("  ПРОЕКТОР ")
        viewModel.onCategoryChange(RequestCategory.PROJECTOR)
        viewModel.onPriorityChange(RequestPriority.NORMAL)
        viewModel.onStatusChange(RequestStatus.NEW)
        runCurrent()
        assertEquals(listOf(request), viewModel.uiState.value.requests)
        viewModel.onSearchChange("304")
        viewModel.onCategoryChange(null)
        runCurrent()
        assertEquals(2, viewModel.uiState.value.requests.size)
    }

    @Test
    fun requestReadFailureIsReportedAsLoadError() = runTest {
        val viewModel = model(TestRepository().apply { readError = IOException("Ошибка чтения заявки") })
        val result = viewModel.observeRequest(1).first()
        assertEquals(RequestLoadState.Error("Ошибка чтения заявки"), result)
    }

    @Test
    fun missingRequestIsDistinguishedFromLoading() = runTest {
        val viewModel = model(TestRepository())
        assertEquals(RequestLoadState.Loaded(null), viewModel.observeRequest(1).first())
    }

    private class TestRepository(initial: List<ServiceRequest> = emptyList()) : RequestRepository {
        private val items = MutableStateFlow(initial)
        var saveGate: CompletableDeferred<Unit>? = null
        var saveError: Exception? = null
        var deleteError: Exception? = null
        var readError: Exception? = null
        var saveCalls = 0
        override fun getAll(): Flow<List<ServiceRequest>> = items
        override fun getById(id: Long): Flow<ServiceRequest?> = flow {
            readError?.let { throw it }
            emit(items.value.firstOrNull { it.id == id })
        }
        override suspend fun save(request: ServiceRequest) {
            saveCalls++
            saveGate?.await()
            saveError?.let { throw it }
        }
        override suspend fun deleteDraft(id: Long) { deleteError?.let { throw it } }
    }
}
