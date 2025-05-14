package com.example.equipmentservicelog.data
import kotlinx.coroutines.flow.*
object RequestRepository {
private val _r = MutableStateFlow(listOf(ServiceRequest(1L,"Не включается проектор","Лампа мигает красным",RequestCategory.PROJECTOR,"Ауд. 304",RequestPriority.HIGH,RequestStatus.NEW),ServiceRequest(2L,"Замена картриджа","Полосы при печати",RequestCategory.PRINTER,"Ауд. 112",RequestPriority.LOW,RequestStatus.IN_PROGRESS)))
val requests: StateFlow<List<ServiceRequest>> = _r.asStateFlow()
fun getRequestById(id: Long) = _r.value.find { it.id == id }
}
