package com.example.equipmentservicelog.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.equipmentservicelog.data.*
import kotlinx.coroutines.launch

@Composable
fun RequestFormScreen(editId: Long?, repository: RequestRepository, onSaved: () -> Unit, onBack: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = onBack) { Text("Отмена") }
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Кабинет") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            scope.launch {
                repository.save(ServiceRequest(editId ?: 0L, title.ifBlank { "Заявка" }, "", room.ifBlank { "-" }, RequestCategory.COMPUTER, RequestPriority.NORMAL, RequestStatus.NEW))
                onSaved()
            }
        }) { Text("Сохранить") }
    }
}
