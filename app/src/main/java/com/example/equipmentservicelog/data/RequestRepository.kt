package com.example.equipmentservicelog.data
import kotlinx.coroutines.flow.*
object RequestRepository {
private val _r = MutableStateFlow(listOf(ServiceRequest(1L,"Не включается проектор","Лампа мигает красным, нет картинки.",RequestCategory.PROJECTOR,"Ауд. 304",RequestPriority.HIGH,RequestStatus.NEW,"sample://photo1"),ServiceRequest(2L,"Замена картриджа","Принтер печатает с белыми полосами.",RequestCategory.PRINTER,"Ауд. 112",RequestPriority.LOW,RequestStatus.IN_PROGRESS),ServiceRequest(3L,"Нет интернета на 4-м столе","Повреждён сетевой кабель RJ-45.",RequestCategory.NETWORK,"Лаб. 205",RequestPriority.MEDIUM,RequestStatus.DRAFT)))
val requests: StateFlow<List<ServiceRequest>> = _r.asStateFlow()
fun getRequestById(id: Long) = _r.value.find { it.id == id }
fun addRequest(req: ServiceRequest) { _r.value = listOf(req) + _r.value }
fun updateDraft(req: ServiceRequest) { _r.value = _r.value.map { if (it.id == req.id && it.status == RequestStatus.DRAFT) req else it } }
fun updateStatus(id: Long, status: RequestStatus) { _r.value = _r.value.map { if (it.id == id) it.copy(status = status) else it } }
fun deleteDraft(id: Long) { _r.value = _r.value.filterNot { it.id == id && it.status == RequestStatus.DRAFT } }
}
