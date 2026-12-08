package com.example.equipmentservicelog.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.equipmentservicelog.data.*
import com.example.equipmentservicelog.ui.viewmodel.RequestsViewModel
import com.example.equipmentservicelog.ui.viewmodel.RequestLoadState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RequestFormScreen(
    editId: Long?,
    viewModel: RequestsViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val operation by viewModel.operationState.collectAsState()
    var reloadKey by remember { mutableIntStateOf(0) }
    val requestState by remember(editId, viewModel, reloadKey) {
        if (editId == null) flowOf<RequestLoadState>(RequestLoadState.Loaded(null))
        else viewModel.observeRequest(editId)
    }.collectAsState(initial = RequestLoadState.Loading)
    var loaded by rememberSaveable(editId) { mutableStateOf(editId == null) }
    var createdAt by rememberSaveable(editId) { mutableLongStateOf(System.currentTimeMillis()) }
    var title by rememberSaveable(editId) { mutableStateOf("") }
    var description by rememberSaveable(editId) { mutableStateOf("") }
    var room by rememberSaveable(editId) { mutableStateOf("") }
    var category by rememberSaveable(editId) { mutableStateOf(RequestCategory.COMPUTER) }
    var priority by rememberSaveable(editId) { mutableStateOf(RequestPriority.NORMAL) }
    var photoPath by rememberSaveable(editId) { mutableStateOf<String?>(null) }
    var errorMessage by rememberSaveable(editId) { mutableStateOf<String?>(null) }
    var isCopyingPhoto by remember { mutableStateOf(false) }
    val existing = (requestState as? RequestLoadState.Loaded)?.request
    val canEdit = editId == null || (existing?.status == RequestStatus.DRAFT && loaded)
    val busy = operation.isRunning || isCopyingPhoto

    LaunchedEffect(editId) { viewModel.clearOperationError() }
    LaunchedEffect(editId, requestState) {
        if (!loaded && existing?.status == RequestStatus.DRAFT) {
            title = existing.title
            description = existing.description
            room = existing.room
            category = existing.category
            priority = existing.priority
            photoPath = existing.photoUri
            createdAt = existing.createdAt
            loaded = true
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null && !busy) {
            scope.launch {
                var copiedPhoto: File? = null
                var adopted = false
                isCopyingPhoto = true
                errorMessage = null
                try {
                    withContext(Dispatchers.IO) {
                        val input = context.contentResolver.openInputStream(uri)
                            ?: throw IOException("Не удалось открыть выбранное изображение")
                        copiedPhoto = PhotoStorage.copy(input, File(context.filesDir, "request_photos"))
                    }
                    photoPath = copiedPhoto?.absolutePath
                    adopted = true
                } catch (error: Exception) {
                    if (error is CancellationException) throw error
                    errorMessage = "Не удалось прочитать выбранное изображение"
                } finally {
                    if (!adopted) withContext(NonCancellable + Dispatchers.IO) { copiedPhoto?.delete() }
                    isCopyingPhoto = false
                }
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
            if (!canEdit) {
                when (val state = requestState) {
                    RequestLoadState.Loading -> CircularProgressIndicator()
                    is RequestLoadState.Error -> {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { reloadKey++ }) { Text("Повторить") }
                    }
                    is RequestLoadState.Loaded -> {
                        when {
                            state.request == null -> Text("Заявка не найдена")
                            state.request.status != RequestStatus.DRAFT -> Text("Редактировать можно только черновик")
                            else -> CircularProgressIndicator()
                        }
                    }
                }
                return@Column
            }
            FormSection {
                Text("Описание неисправности", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    shape = MaterialTheme.shapes.small,
                    enabled = !operation.isRunning,
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = MaterialTheme.shapes.small,
                    enabled = !operation.isRunning,
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание проблемы *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = MaterialTheme.shapes.small,
                    enabled = !operation.isRunning,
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
                    enabled = !operation.isRunning,
                    labelProvider = { it.title },
                    onSelect = { category = it }
                )

                Text("Приоритет", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RequestPriority.entries.forEach { prio ->
                        TechFilterChip(
                            selected = priority == prio,
                            enabled = !operation.isRunning,
                            onClick = { priority = prio },
                            label = { Text(prio.title) }
                        )
                    }
                }
            }

            FormSection {
                Text("Фотография", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { photoPicker.launch("image/*") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (photoPath == null) "Прикрепить фотографию" else "Заменить фотографию")
                }

                if (isCopyingPhoto) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                photoPath?.let { path ->
                    val file = File(path)
                    if (file.isFile) {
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

            (errorMessage ?: operation.errorMessage)?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth(), enabled = !busy, onClick = {
                    viewModel.clearOperationError()
                    errorMessage = null
                    val availablePhoto = photoPath?.takeIf { File(it).isFile }
                    val err = RequestRules.validateForSubmit(title, description, room, priority, availablePhoto)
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
                                photoUri = availablePhoto,
                                createdAt = createdAt
                            ),
                            onComplete = onSaved
                        )
                    }
                }) {
                    Text("Отправить")
                }

                OutlinedButton(shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth(), enabled = !busy, onClick = {
                    errorMessage = null
                    viewModel.saveRequest(
                        ServiceRequest(
                            id = editId ?: 0L,
                            title = title.trim().ifBlank { "Черновик" },
                            description = description.trim(),
                            room = room.trim(),
                            category = category,
                            priority = priority,
                            status = RequestStatus.DRAFT,
                            photoUri = photoPath?.takeIf { File(it).isFile },
                            createdAt = createdAt
                        ),
                        onComplete = onSaved
                    )
                }) {
                    Text("В черновик")
                }

                TextButton(shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth(), onClick = onBack) { Text("Отмена") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> FlowRowChips(
    items: List<T>,
    selected: T,
    enabled: Boolean,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { item ->
            TechFilterChip(
                selected = item == selected,
                enabled = enabled,
                onClick = { onSelect(item) },
                label = { Text(labelProvider(item)) }
            )
        }
    }
}
