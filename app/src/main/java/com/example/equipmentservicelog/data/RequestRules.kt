package com.example.equipmentservicelog.data

object RequestRules {

    fun validateForSubmit(
        title: String,
        description: String,
        room: String,
        priority: RequestPriority,
        photoUri: String?
    ): String? {
        if (title.isBlank()) return "Укажите название неисправности"
        if (description.isBlank()) return "Добавьте описание проблемы"
        if (room.isBlank()) return "Укажите номер кабинета"
        if (priority == RequestPriority.HIGH && photoUri.isNullOrBlank()) {
            return "Для высокого приоритета обязательно прикрепите фотографию"
        }
        return null
    }

    fun validateSave(request: ServiceRequest, existing: ServiceRequest?): String? {
        if (request.id < 0L) return "Некорректный номер заявки"
        if (request.id != 0L && existing == null) return "Заявка не найдена"
        if (existing == null) {
            if (request.status != RequestStatus.DRAFT && request.status != RequestStatus.NEW) {
                return "Новую заявку можно сохранить только как черновик или отправить"
            }
        } else {
            if (request.createdAt != existing.createdAt) return "Нельзя менять дату создания заявки"
            if (request.status != existing.status && request.status !in nextStatuses(existing.status)) {
                return "Недопустимый переход статуса заявки"
            }
            if (existing.status != RequestStatus.DRAFT && request.copy(status = existing.status) != existing) {
                return "Редактировать можно только черновик"
            }
        }
        return if (request.status == RequestStatus.DRAFT) null else validateForSubmit(
            request.title, request.description, request.room, request.priority, request.photoUri
        )
    }

    fun nextStatuses(current: RequestStatus): List<RequestStatus> {
        return when (current) {
            RequestStatus.DRAFT -> listOf(RequestStatus.NEW)
            RequestStatus.NEW -> listOf(RequestStatus.IN_PROGRESS)
            RequestStatus.IN_PROGRESS -> listOf(RequestStatus.DONE)
            RequestStatus.DONE -> emptyList()
        }
    }
}
