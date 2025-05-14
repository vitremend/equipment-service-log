package com.example.equipmentservicelog.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object RequestRepository {
    private val _requests = MutableStateFlow(
        listOf(
            ServiceRequest(1L, "Не включается проектор", "Лампа мигает красным.", RequestCategory.PROJECTOR, "Ауд. 304", RequestPriority.HIGH, RequestStatus.NEW),
            ServiceRequest(2L, "Замена картриджа", "Принтер печатает с полосами.", RequestCategory.PRINTER, "Ауд. 112", RequestPriority.LOW, RequestStatus.IN_PROGRESS),
            ServiceRequest(3L, "Нет интернета на 4-м столе", "Повреждён кабель RJ-45.", RequestCategory.NETWORK, "Лаб. 205", RequestPriority.MEDIUM, RequestStatus.DRAFT)
        )
    )
    val requests: StateFlow<List<ServiceRequest>> = _requests.asStateFlow()
    fun getRequestById(id: Long): ServiceRequest? = _requests.value.find { it.id == id }
}
