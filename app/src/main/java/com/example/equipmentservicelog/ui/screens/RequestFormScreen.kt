package com.example.equipmentservicelog.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.equipmentservicelog.data.*
import com.example.equipmentservicelog.ui.viewmodel.RequestsViewModel
import java.io.File
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RequestFormScreen(
    editId: Long?,
    viewModel: RequestsViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var loaded by remember { mutableStateOf(editId == null) }
    var createdAt by remember { mutableLongStateOf(System.currentTimeMillis()) }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(RequestCategory.COMPUTER) }
    var priority by remember { mutableStateOf(RequestPriority.NORMAL) }
    var photoPath by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    if (editId != null && !loaded) {
        val existing by viewModel.getRequestById(editId).collectAsState(initial = null)
        LaunchedEffect(existing) {
            existing?.let { req ->
                title = req.title
                description = req.description
                room = req.room
                category = req.category
                priority = req.priority
                photoPath = req.photoUri
                createdAt = req.createdAt
                loaded = true
            }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val saved = copyImageToInternalStorage(context, uri)
            if (saved != null) {
                photoPath = saved
                errorMessage = null
            } else {
                errorMessage = "Не удалось прочитать выбранное изображение"
            }
        }
    }

    Scaffold(
        topBar = {
            ServiceTopBar(
                title = if (editId == null) "Новая заявка" else "Редактирование черновика",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FormSection {
                Text("Что случилось?", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание проблемы *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Кабинет *") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            FormSection {
                Text("Параметры заявки", style = MaterialTheme.typography.titleMedium)
                Text("Категория", style = MaterialTheme.typography.labelLarge)
                FlowRowChips(
                    items = RequestCategory.entries,
                    selected = category,
                    labelProvider = { it.title },
                    onSelect = { category = it }
                )

                Text("Приоритет", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RequestPriority.entries.forEach { prio ->
                        FilterChip(
                            selected = priority == prio,
                            onClick = { priority = prio },
                            label = { Text(prio.title) }
                        )
                    }
                }
            }

            FormSection {
                Text("Фотография", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(onClick = { photoPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (photoPath == null) "Прикрепить фотографию" else "Заменить фотографию")
                }

                photoPath?.let { path ->
                    val file = File(path)
                    if (file.exists()) {
                        AsyncImage(
                            model = file,
                            contentDescription = "Фото заявки",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                    } else {
                        Text("Файл изображения недоступен", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(modifier = Modifier.fillMaxWidth(), onClick = {
                    val err = RequestRules.validateForSubmit(title, description, room, priority, photoPath)
                    if (err != null) {
                        errorMessage = err
                    } else {
                        viewModel.saveRequest(
                            ServiceRequest(
                                id = editId ?: 0L,
                                title = title.trim(),
                                description = description.trim(),
                                room = room.trim(),
                                category = category,
                                priority = priority,
                                status = RequestStatus.NEW,
                                photoUri = photoPath,
                                createdAt = createdAt
                            ),
                            onComplete = onSaved
                        )
                    }
                }) {
                    Text("Отправить")
                }

                OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
                    viewModel.saveRequest(
                        ServiceRequest(
                            id = editId ?: 0L,
                            title = title.trim().ifBlank { "Черновик" },
                            description = description.trim(),
                            room = room.trim(),
                            category = category,
                            priority = priority,
                            status = RequestStatus.DRAFT,
                            photoUri = photoPath,
                            createdAt = createdAt
                        ),
                        onComplete = onSaved
                    )
                }) {
                    Text("В черновик")
                }

                TextButton(modifier = Modifier.fillMaxWidth(), onClick = onBack) { Text("Отмена") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> FlowRowChips(
    items: List<T>,
    selected: T,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { item ->
            FilterChip(
                selected = item == selected,
                onClick = { onSelect(item) },
                label = { Text(labelProvider(item)) }
            )
        }
    }
}

private fun copyImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val dir = File(context.filesDir, "request_photos").apply { mkdirs() }
        val destFile = File(dir, "photo_${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: return null
        destFile.absolutePath
    } catch (_: Exception) {
        null
    }
}
