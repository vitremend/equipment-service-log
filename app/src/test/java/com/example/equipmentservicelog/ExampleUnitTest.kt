package com.example.equipmentservicelog

import com.example.equipmentservicelog.data.*
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun highPriorityRequiresPhoto() {
        val error = RequestRules.validateForSubmit(
            title = "Не работает проектор",
            description = "Нет изображения",
            room = "304",
            priority = RequestPriority.HIGH,
            photoUri = null
        )
        assertNotNull(error)
    }

    @Test
    fun highPriorityWithPhotoPassesValidation() {
        val error = RequestRules.validateForSubmit(
            title = "Не работает проектор",
            description = "Нет изображения",
            room = "304",
            priority = RequestPriority.HIGH,
            photoUri = "/storage/photo.jpg"
        )
        assertNull(error)
    }

    @Test
    fun statusTransitionsAreRestricted() {
        assertEquals(listOf(RequestStatus.IN_PROGRESS), RequestRules.nextStatuses(RequestStatus.NEW))
        assertEquals(listOf(RequestStatus.DONE), RequestRules.nextStatuses(RequestStatus.IN_PROGRESS))
        assertTrue(RequestRules.nextStatuses(RequestStatus.DONE).isEmpty())
    }
}
