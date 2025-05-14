package com.example.equipmentservicelog.data

enum class RequestCategory(val title: String) {
    PC("Компьютеры и ноутбуки"),
    PROJECTOR("Проекторы и экраны"),
    NETWORK("Сеть и Wi-Fi"),
    PRINTER("Принтеры и МФУ"),
    OTHER("Прочее оборудование")
}

enum class RequestPriority(val title: String) {
    LOW("Низкий"),
    MEDIUM("Средний"),
    HIGH("Высокий")
}

enum class RequestStatus(val title: String) {
    DRAFT("Черновик"),
    NEW("Новая"),
    IN_PROGRESS("В работе"),
    RESOLVED("Выполнена"),
    REJECTED("Отклонена")
}

data class ServiceRequest(
    val id: Long,
    val title: String,
    val description: String,
    val category: RequestCategory,
    val room: String,
    val priority: RequestPriority,
    val status: RequestStatus,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
