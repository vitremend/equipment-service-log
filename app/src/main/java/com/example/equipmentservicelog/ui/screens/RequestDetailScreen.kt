package com.example.equipmentservicelog.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.equipmentservicelog.data.RequestRules
import com.example.equipmentservicelog.data.RequestStatus
import com.example.equipmentservicelog.ui.viewmodel.RequestsViewModel
import com.example.equipmentservicelog.ui.viewmodel.RequestLoadState
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RequestDetailScreen(
    requestId: Long,
    viewModel: RequestsViewModel,
    onEditDraft: (Long) -> Unit,
    onBack: () -> Unit
) {
    var reloadKey by remember { mutableIntStateOf(0) }
    val state by remember(requestId, viewModel, reloadKey) {
        viewModel.observeRequest(requestId)
    }.collectAsState(initial = RequestLoadState.Loading)
    val operation by viewModel.operationState.collectAsState()
    LaunchedEffect(requestId) { viewModel.clearOperationError() }
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = { ServiceTopBar(title = "Карточка заявки", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            operation.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            when (val current = state) {
                RequestLoadState.Loading -> CircularProgressIndicator()
                is RequestLoadState.Error -> {
                    Text(current.message, color = MaterialTheme.colorScheme.error)
                    OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { reloadKey++ }) { Text("Повторить") }
                }
                is RequestLoadState.Loaded -> current.request?.let { item ->
                    FormSection {
                        StatusBadge(item.status)
                        Text(item.title, style = MaterialTheme.typography.headlineSmall)
                        Text("Дата создания: ${dateFormat.format(Date(item.createdAt))}")
                        Text("Кабинет: ${item.room}")
                        Text("Категория: ${item.category.title}")
                        Text("Приоритет: ${item.priority.title}")
                    }

                    FormSection {
                        Text("Описание проблемы", style = MaterialTheme.typography.titleMedium)
                        Text(item.description)
                    }

                    item.photoUri?.let { path ->
                        val file = File(path)
                        if (file.isFile) {
                            AsyncImage(
                                model = file,
                                contentDescription = "Фото неисправности",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(MaterialTheme.shapes.large)
                            )
                        } else {
                            Text(
                                "Прикреплённое изображение недоступно или было удалено",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    val availableTransitions = RequestRules.nextStatuses(item.status)
                    if (item.status != RequestStatus.DRAFT && availableTransitions.isNotEmpty()) {
                        availableTransitions.forEach { nextStatus ->
                            Button(shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth(), enabled = !operation.isRunning, onClick = {
                                viewModel.saveRequest(item.copy(status = nextStatus)) {}
                            }) {
                                Text("Перевести в «${nextStatus.title}»")
                            }
                        }
                    }

                    if (item.status == RequestStatus.DRAFT) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth(), enabled = !operation.isRunning, onClick = { onEditDraft(item.id) }) {
                                Text("Редактировать черновик")
                            }
                            OutlinedButton(shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth(), enabled = !operation.isRunning, onClick = {
                                viewModel.deleteDraft(item.id, onComplete = onBack)
                            }) {
                                Text("Удалить")
                            }
                        }
                    }
                } ?: Text("Заявка не найдена")
            }
        }
    }
}
