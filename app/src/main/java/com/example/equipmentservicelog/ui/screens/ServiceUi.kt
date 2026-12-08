package com.example.equipmentservicelog.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.equipmentservicelog.R
import com.example.equipmentservicelog.data.RequestStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ServiceTopBar(title: String? = null, onBack: (() -> Unit)? = null) {
    TopAppBar(
        title = {
            if (title == null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(14.dp)) {
                        Icon(
                            painterResource(R.drawable.ic_app_mark), contentDescription = null,
                            tint = Color.Unspecified, modifier = Modifier.padding(6.dp).size(32.dp)
                        )
                    }
                    Column {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                        Text(
                            stringResource(R.string.app_subtitle), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Text(title, style = MaterialTheme.typography.titleLarge)
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.ic_back), contentDescription = "Назад к списку")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

@Composable
internal fun StatusBadge(status: RequestStatus) {
    val colors = MaterialTheme.colorScheme
    val (background, foreground) = when (status) {
        RequestStatus.DRAFT -> colors.surfaceVariant to colors.onSurfaceVariant
        RequestStatus.NEW -> colors.secondaryContainer to colors.onSecondaryContainer
        RequestStatus.IN_PROGRESS -> colors.tertiaryContainer to colors.onTertiaryContainer
        RequestStatus.DONE -> colors.primaryContainer to colors.onPrimaryContainer
    }
    Surface(color = background, contentColor = foreground, shape = RoundedCornerShape(8.dp)) {
        Text(status.title, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
    }
}

@Composable
internal fun FormSection(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}
