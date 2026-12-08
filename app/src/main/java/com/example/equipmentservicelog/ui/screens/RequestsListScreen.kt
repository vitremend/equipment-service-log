package com.example.equipmentservicelog.ui.screens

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.equipmentservicelog.R
import com.example.equipmentservicelog.data.RequestCategory
import com.example.equipmentservicelog.data.RequestPriority
import com.example.equipmentservicelog.data.RequestStatus
import com.example.equipmentservicelog.data.ServiceRequest
import com.example.equipmentservicelog.ui.theme.EquipmentServiceLogTheme
import com.example.equipmentservicelog.ui.viewmodel.RequestsListUiState
import com.example.equipmentservicelog.ui.viewmodel.RequestsViewModel

@Composable
fun RequestsListScreen(
    viewModel: RequestsViewModel,
    onOpenDetail: (Long) -> Unit,
    onCreateNew: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    RequestsListContent(
        state = state,
        onSearchChange = viewModel::onSearchChange,
        onStatusChange = viewModel::onStatusChange,
        onPriorityChange = viewModel::onPriorityChange,
        onCategoryChange = viewModel::onCategoryChange,
        onOpenDetail = onOpenDetail,
        onCreateNew = onCreateNew
    )
}

@Composable
internal fun RequestsListContent(
    state: RequestsListUiState,
    onSearchChange: (String) -> Unit,
    onStatusChange: (RequestStatus?) -> Unit,
    onPriorityChange: (RequestPriority?) -> Unit,
    onCategoryChange: (RequestCategory?) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onCreateNew: () -> Unit
) {
    Scaffold(
        topBar = { ServiceTopBar() },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateNew,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
                text = { Text(stringResource(R.string.create_request)) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                label = { Text("Поиск по названию или кабинету") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedStatus == null,
                    onClick = { onStatusChange(null) },
                    label = { Text("Все статусы") }
                )
                RequestStatus.entries.forEach { status ->
                    FilterChip(
                        selected = state.selectedStatus == status,
                        onClick = { onStatusChange(if (state.selectedStatus == status) null else status) },
                        label = { Text(status.title) }
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RequestPriority.entries.forEach { prio ->
                    FilterChip(
                        selected = state.selectedPriority == prio,
                        onClick = { onPriorityChange(if (state.selectedPriority == prio) null else prio) },
                        label = { Text("Приоритет: ${prio.title}") }
                    )
                }
                RequestCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { onCategoryChange(if (state.selectedCategory == cat) null else cat) },
                        label = { Text(cat.title) }
                    )
                }
            }

            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
                state.errorMessage != null -> {
                    Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
                }
                state.requests.isEmpty() -> {
                    Box(Modifier.fillMaxSize().padding(bottom = 88.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Заявок не найдено", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Создайте новую заявку или измените фильтры",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
                else -> {
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Заявки", style = MaterialTheme.typography.titleMedium)
                        Text("Найдено: ${state.requests.size}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 96.dp)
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
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(req.title, style = MaterialTheme.typography.titleMedium)
            Text(
                "Кабинет: ${req.room.ifBlank { "не указан" }} • ${req.category.title}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(req.status)
                Text(
                    req.priority.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (req.priority == RequestPriority.HIGH) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun RequestsListPreview() {
    EquipmentServiceLogTheme {
        RequestsListContent(
            state = RequestsListUiState(
                isLoading = false,
                requests = listOf(
                    ServiceRequest(1, "Не работает проектор", "Нет изображения", "304", RequestCategory.PROJECTOR, RequestPriority.HIGH, RequestStatus.NEW),
                    ServiceRequest(2, "Компьютер не включается", "Проверить питание", "201", RequestCategory.COMPUTER, RequestPriority.NORMAL, RequestStatus.IN_PROGRESS),
                    ServiceRequest(3, "Заменить клавиатуру", "Не работают клавиши", "102", RequestCategory.PERIPHERALS, RequestPriority.NORMAL, RequestStatus.DONE)
                )
            ),
            onSearchChange = {}, onStatusChange = {}, onPriorityChange = {}, onCategoryChange = {},
            onOpenDetail = {}, onCreateNew = {}
        )
    }
}
