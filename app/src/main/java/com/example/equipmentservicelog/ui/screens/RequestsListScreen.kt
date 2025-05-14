package com.example.equipmentservicelog.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.equipmentservicelog.data.RequestRepository

@Composable
fun RequestsListScreen(repository: RequestRepository, onOpenDetail: (Long) -> Unit, onCreateNew: () -> Unit) {
    val requests by repository.getAll().collectAsState(initial = emptyList())

    Scaffold(
        floatingActionButton = { FloatingActionButton(onClick = onCreateNew) { Text("+") } }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(requests) { req ->
                Card(Modifier.fillMaxWidth().clickable { onOpenDetail(req.id) }) {
                    Column(Modifier.padding(16.dp)) {
                        Text(req.title, style = MaterialTheme.typography.titleMedium)
                        Text("Каб. ${req.room} • ${req.status.title}")
                    }
                }
            }
        }
    }
}
