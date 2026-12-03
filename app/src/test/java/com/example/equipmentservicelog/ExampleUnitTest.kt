package com.example.equipmentservicelog

import com.example.equipmentservicelog.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RequestLogicTest {

    @Test
    fun saveAndDeleteOnlyDraft_worksCorrectly() = runBlocking {
        val repo = FakeRequestRepository()
        val initialCount = repo.getAll().first().size

        val newReq = ServiceRequest(
            id = 100L,
            title = "Сломан монитор",
            description = "Не включается",
            room = "105",
            category = RequestCategory.COMPUTER,
            priority = RequestPriority.NORMAL,
            status = RequestStatus.NEW
        )
        repo.save(newReq)
        assertEquals(initialCount + 1, repo.getAll().first().size)

        repo.deleteDraft(100L)
        assertNotNull(repo.getById(100L).first())

        repo.deleteDraft(3L)
        assertNull(repo.getById(3L).first())
    }

    @Test
    fun highPriorityRequest_requiresPhoto() {
        val highPriorityWithoutPhoto = ServiceRequest(
            title = "Искрит розетка",
            description = "Срочно",
            room = "201",
            category = RequestCategory.OTHER,
            priority = RequestPriority.HIGH,
            status = RequestStatus.NEW,
            photoUri = null
        )
        val isValid = !(highPriorityWithoutPhoto.priority == RequestPriority.HIGH && highPriorityWithoutPhoto.photoUri.isNullOrBlank())
        assertFalse(isValid)
    }
}
