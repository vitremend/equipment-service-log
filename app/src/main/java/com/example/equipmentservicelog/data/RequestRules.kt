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

    fun nextStatuses(current: RequestStatus): List<RequestStatus> {
        return when (current) {
            RequestStatus.DRAFT -> listOf(RequestStatus.NEW)
            RequestStatus.NEW -> listOf(RequestStatus.IN_PROGRESS)
            RequestStatus.IN_PROGRESS -> listOf(RequestStatus.DONE)
            RequestStatus.DONE -> emptyList()
        }
    }
}
