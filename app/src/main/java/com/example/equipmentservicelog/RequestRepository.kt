package com.example.equipmentservicelog.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object RequestRepository {
    private val _requests = MutableStateFlow(
        listOf(
            ServiceRequest(
                id = 1L,
                title = "Не включается проектор",
                description = "Лампа мигает красным, изображение не выводится на экран.",
                category = RequestCategory.PROJECTOR,
                room = "Ауд. 304",
                priority = RequestPriority.HIGH,
                status = RequestStatus.NEW
            ),
            ServiceRequest(
                id = 2L,
                title = "Замена картриджа",
                description = "Принтер печатает с белыми полосами по центру листа.",
                category = RequestCategory.PRINTER,
                room = "Ауд. 112",
                priority = RequestPriority.LOW,
                status = RequestStatus.IN_PROGRESS
            ),
            ServiceRequest(
                id = 3L,
                title = "Нет интернета на 4-м столе",
                description = "Повреждён сетевой кабель RJ-45.",
                category = RequestCategory.NETWORK,
                room = "Лаб. 205",
                priority = RequestPriority.MEDIUM,
                status = RequestStatus.DRAFT
            )
        )
    )

    val requests: StateFlow<List<ServiceRequest>> = _requests.asStateFlow()

    fun getRequestById(id: Long): ServiceRequest? {
        return _requests.value.find { it.id == id }
    }
}
