package com.example.equipmentservicelog.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface RequestDao {
    @Query("SELECT * FROM service_requests ORDER BY createdAt DESC")
    fun getAll(): Flow<List<ServiceRequest>>

    @Query("SELECT * FROM service_requests WHERE id = :id")
    fun getById(id: Long): Flow<ServiceRequest?>

    @Query("SELECT * FROM service_requests WHERE id = :id")
    suspend fun findById(id: Long): ServiceRequest?

    @Transaction
    suspend fun saveChecked(request: ServiceRequest) {
        val existing = if (request.id == 0L) null else findById(request.id)
        val error = RequestRules.validateSave(request, existing)
        require(error == null) { error.orEmpty() }
        upsert(request)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(request: ServiceRequest)

    @Query("DELETE FROM service_requests WHERE id = :id AND status = 'DRAFT'")
    suspend fun deleteDraft(id: Long): Int
}
