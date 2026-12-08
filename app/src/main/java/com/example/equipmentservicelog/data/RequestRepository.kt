package com.example.equipmentservicelog.data

import kotlinx.coroutines.flow.Flow

interface RequestRepository {
    fun getAll(): Flow<List<ServiceRequest>>
    fun getById(id: Long): Flow<ServiceRequest?>
    suspend fun save(request: ServiceRequest)
    suspend fun deleteDraft(id: Long)
}

class RoomRequestRepository(private val dao: RequestDao) : RequestRepository {
    override fun getAll(): Flow<List<ServiceRequest>> = dao.getAll()
    override fun getById(id: Long): Flow<ServiceRequest?> = dao.getById(id)
    override suspend fun save(request: ServiceRequest) = dao.saveChecked(request)
    override suspend fun deleteDraft(id: Long) {
        check(dao.deleteDraft(id) > 0) { "Черновик не найден или уже отправлен" }
    }
}
