package com.example.equipmentservicelog.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.equipmentservicelog.data.*
import kotlinx.coroutines.launch

@Composable
fun RequestDetailScreen(requestId: Long, repository: RequestRepository, onEditDraft: (Long) -> Unit, onBack: () -> Unit) {
    val req by repository.getById(requestId).collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = onBack) { Text("Назад") }
        req?.let {
            Text(it.title, style = MaterialTheme.typography.headlineSmall)
            Text("Кабинет: ${it.room} | Статус: ${it.status.title}")
            Text(it.description)
            if (it.status == RequestStatus.DRAFT) {
                Button(onClick = { onEditDraft(it.id) }) { Text("Редактировать") }
                OutlinedButton(onClick = { scope.launch { repository.deleteDraft(it.id); onBack() } }) { Text("Удалить") }
            }
        }
    }
}
