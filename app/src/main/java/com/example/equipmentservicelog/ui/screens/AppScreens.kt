package com.example.equipmentservicelog.ui.screens
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.equipmentservicelog.data.ServiceRequest
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestListScreen(requests: List<ServiceRequest>, onRequestClick: (Long) -> Unit, onCreateClick: () -> Unit) {
Scaffold(topBar = { TopAppBar(title = { Text("Журнал заявок") }) }, floatingActionButton = { FloatingActionButton(onClick = onCreateClick) { Text("+") } }) { p -> LazyColumn(Modifier.fillMaxSize().padding(p).padding(16.dp)) { items(requests) { i -> Card(Modifier.fillMaxWidth().padding(vertical=4.dp).clickable { onRequestClick(i.id) }) { Column(Modifier.padding(16.dp)) { Text(i.title); Text("${i.room} | ${i.status.title}") } } } } }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestDetailScreen(request: ServiceRequest?, onBackClick: () -> Unit) {
Scaffold(topBar = { TopAppBar(title = { Text("Карточка заявки") }) }) { p -> Column(Modifier.fillMaxSize().padding(p).padding(16.dp)) { Text(request?.title ?: "Не найдено"); Text(request?.description ?: ""); Button(onClick = onBackClick) { Text("Назад") } } }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestFormScreen(onBackClick: () -> Unit) {
Scaffold(topBar = { TopAppBar(title = { Text("Новая заявка") }) }) { p -> Column(Modifier.fillMaxSize().padding(p).padding(16.dp)) { Text("Форма создания"); Button(onClick = onBackClick) { Text("Отмена") } } }
}
