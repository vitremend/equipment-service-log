package com.example.equipmentservicelog.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.equipmentservicelog.data.ServiceRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestListScreen(
    requests: List<ServiceRequest>,
    onRequestClick: (Long) -> Unit,
    onCreateClick: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Журнал заявок") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateClick) {
                Text("+")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(requests) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRequestClick(item.id) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "${item.room} • ${item.category.title}")
                        Text(text = "Приоритет: ${item.priority.title} | Статус: ${item.status.title}")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestDetailScreen(
    request: ServiceRequest?,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Карточка заявки") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (request == null) {
                Text("Заявка не найдена")
            } else {
                Text(text = request.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Кабинет: ${request.room}")
                Text(text = "Категория: ${request.category.title}")
                Text(text = "Приоритет: ${request.priority.title}")
                Text(text = "Статус: ${request.status.title}")
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = request.description)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onBackClick) {
                Text("Назад к списку")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestFormScreen(
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Новая заявка") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Форма создания заявки (заглушка Спринта 1)")
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onBackClick) {
                Text("Отмена")
            }
        }
    }
}
