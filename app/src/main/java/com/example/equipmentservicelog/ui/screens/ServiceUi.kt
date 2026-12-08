package com.example.equipmentservicelog.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
    Column {
        TopAppBar(
            title = {
                if (title == null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            color = Color(0xFF14171C),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_app_mark), contentDescription = null,
                                tint = Color.Unspecified, modifier = Modifier.padding(6.dp).size(28.dp)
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
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
internal fun StatusBadge(status: RequestStatus) {
    val colors = MaterialTheme.colorScheme
    val indicator = when (status) {
        RequestStatus.DRAFT -> colors.onSurfaceVariant
        RequestStatus.NEW -> colors.primary
        RequestStatus.IN_PROGRESS -> colors.tertiary
        RequestStatus.DONE -> Color(0xFF73B492)
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(5.dp).background(indicator))
        Text(status.title, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
    }
}

@Composable
internal fun FormSection(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
internal fun TechFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    enabled: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        enabled = enabled,
        shape = MaterialTheme.shapes.extraSmall,
        border = BorderStroke(1.dp, if (selected) colors.onSurface else colors.outlineVariant),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = colors.background,
            labelColor = colors.onSurfaceVariant,
            selectedContainerColor = colors.onSurface,
            selectedLabelColor = colors.surface
        )
    )
}
