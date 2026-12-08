package com.example.equipmentservicelog

import com.example.equipmentservicelog.data.*
import org.junit.Assert.*
import org.junit.Test

class RequestRulesTest {
    private val draft = ServiceRequest(1, "Проектор", "Нет изображения", "304", RequestCategory.PROJECTOR, RequestPriority.NORMAL, RequestStatus.DRAFT, createdAt = 1)

    @Test
    fun draftCanBeEditedAndSubmitted() {
        assertNull(RequestRules.validateSave(draft.copy(title = "Новый заголовок"), draft))
        assertNull(RequestRules.validateSave(draft.copy(status = RequestStatus.NEW), draft))
    }

    @Test
    fun draftSubmissionValidatesRequiredFields() {
        assertNotNull(RequestRules.validateSave(draft.copy(title = " ", status = RequestStatus.NEW), draft))
        assertNotNull(RequestRules.validateSave(draft.copy(priority = RequestPriority.HIGH, status = RequestStatus.NEW), draft))
        assertNull(RequestRules.validateSave(draft.copy(title = ""), draft))
    }

    @Test
    fun submittedRequestCannotBeEditedOrReturnedToDraft() {
        val submitted = draft.copy(status = RequestStatus.NEW)
        assertNotNull(RequestRules.validateSave(submitted.copy(title = "Другой заголовок"), submitted))
        assertNotNull(RequestRules.validateSave(submitted.copy(status = RequestStatus.DRAFT), submitted))
        assertNull(RequestRules.validateSave(submitted.copy(status = RequestStatus.IN_PROGRESS), submitted))
    }

    @Test
    fun staleFormCannotOverwriteRequestThatWasAlreadySubmitted() {
        assertNotNull(RequestRules.validateSave(draft, draft.copy(status = RequestStatus.NEW)))
    }

    @Test
    fun statusesCannotBeSkipped() {
        assertNotNull(RequestRules.validateSave(draft.copy(status = RequestStatus.IN_PROGRESS), draft))
        val submitted = draft.copy(status = RequestStatus.NEW)
        assertNotNull(RequestRules.validateSave(submitted.copy(status = RequestStatus.DONE), submitted))
    }

    @Test
    fun missingRequestCannotBeRecreatedByAnUpdate() {
        assertNotNull(RequestRules.validateSave(draft, null))
        assertNull(RequestRules.validateSave(draft.copy(id = 0), null))
    }

    @Test
    fun newRequestCannotStartAsCompleted() {
        assertNotNull(RequestRules.validateSave(draft.copy(id = 0, status = RequestStatus.DONE), null))
    }

    @Test
    fun editingPreservesCreationDate() {
        assertNotNull(RequestRules.validateSave(draft.copy(createdAt = 2), draft))
    }
}
