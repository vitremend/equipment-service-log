package com.example.equipmentservicelog.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.equipmentservicelog.data.RequestCategory
import com.example.equipmentservicelog.data.RequestPriority
import com.example.equipmentservicelog.data.RequestStatus
import com.example.equipmentservicelog.data.ServiceRequest
import com.example.equipmentservicelog.ui.viewmodel.RequestsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestsListScreen(
    viewModel: RequestsViewModel,
    onOpenDetail: (Long) -> Unit,
    onCreateNew: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Журнал заявок") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateNew) {
                Text(" + ", style = MaterialTheme.typography.titleLarge)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchChange,
                label = { Text("Поиск по названию или кабинету") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Фильтр по статусу
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = state.selectedStatus == null,
                    onClick = { viewModel.onStatusChange(null) },
                    label = { Text("Все статусы") }
                )
                RequestStatus.entries.forEach { status ->
                    FilterChip(
                        selected = state.selectedStatus == status,
                        onClick = { viewModel.onStatusChange(if (state.selectedStatus == status) null else status) },
                        label = { Text(status.title) }
                    )
                }
            }

            // Фильтр по категории и приоритету
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RequestPriority.entries.forEach { prio ->
                    FilterChip(
                        selected = state.selectedPriority == prio,
                        onClick = { viewModel.onPriorityChange(if (state.selectedPriority == prio) null else prio) },
                        label = { Text("Приоритет: ${prio.title}") }
                    )
                }
                RequestCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { viewModel.onCategoryChange(if (state.selectedCategory == cat) null else cat) },
                        label = { Text(cat.title) }
                    )
                }
            }

            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.errorMessage != null -> {
                    Text(state.errorMessage!!, color = MaterialTheme.colorScheme.error)
                }
                state.requests.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Заявок не найдено. Нажмите +, чтобы создать новую.")
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(state.requests, key = { it.id }) { req ->
                            RequestItemCard(req = req, onClick = { onOpenDetail(req.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestItemCard(req: ServiceRequest, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(req.title, style = MaterialTheme.typography.titleMedium)
            Text("Кабинет: ${req.room.ifBlank { "не указан" }} • ${req.category.title}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = onClick, label = { Text(req.status.title) })
                AssistChip(onClick = onClick, label = { Text(req.priority.title) })
            }
        }
    }
}
