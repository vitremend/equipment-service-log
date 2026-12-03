package com.example.equipmentservicelog.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

interface RequestRepository {
    fun getAll(): Flow<List<ServiceRequest>>
    fun getById(id: Long): Flow<ServiceRequest?>
    suspend fun save(request: ServiceRequest)
    suspend fun deleteDraft(id: Long)
}

class RoomRequestRepository(private val dao: RequestDao) : RequestRepository {
    override fun getAll(): Flow<List<ServiceRequest>> = dao.getAll()
    override fun getById(id: Long): Flow<ServiceRequest?> = dao.getById(id)
    override suspend fun save(request: ServiceRequest) = dao.upsert(request)
    override suspend fun deleteDraft(id: Long) = dao.deleteDraft(id)
}

class FakeRequestRepository : RequestRepository {
    private val items = MutableStateFlow(
        listOf(
            ServiceRequest(1L, "Не включается проектор", "Мигает красный индикатор", "304", RequestCategory.PROJECTOR, RequestPriority.HIGH, RequestStatus.NEW),
            ServiceRequest(2L, "Нет сети", "Не горит индикатор на ПК", "215", RequestCategory.NETWORK, RequestPriority.NORMAL, RequestStatus.IN_PROGRESS),
            ServiceRequest(3L, "Сломан стул", "Шатается спинка", "102", RequestCategory.FURNITURE, RequestPriority.NORMAL, RequestStatus.DRAFT)
        )
    )

    override fun getAll() = items
    override fun getById(id: Long) = items.map { list -> list.find { it.id == id } }
    override suspend fun save(request: ServiceRequest) {
        val list = items.value.toMutableList()
        if (request.id == 0L) list.add(0, request.copy(id = (list.maxOfOrNull { it.id } ?: 0L) + 1L))
        else list.indexOfFirst { it.id == request.id }.takeIf { it != -1 }?.let { list[it] = request }
        items.value = list
    }
    override suspend fun deleteDraft(id: Long) {
        items.value = items.value.filterNot { it.id == id && it.status == RequestStatus.DRAFT }
    }
}
