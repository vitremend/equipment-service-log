package com.example.equipmentservicelog.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RequestCategory(val title: String) {
    COMPUTER("Компьютер"), NETWORK("Сеть"), PROJECTOR("Проектор"),
    PERIPHERALS("Периферия"), FURNITURE("Мебель"), OTHER("Другое")
}

enum class RequestPriority(val title: String) { NORMAL("Обычный"), HIGH("Высокий") }
enum class RequestStatus(val title: String) { DRAFT("Черновик"), NEW("Новая"), IN_PROGRESS("В работе"), DONE("Выполнена") }

@Entity(tableName = "service_requests")
data class ServiceRequest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val room: String,
    val category: RequestCategory,
    val priority: RequestPriority,
    val status: RequestStatus,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
