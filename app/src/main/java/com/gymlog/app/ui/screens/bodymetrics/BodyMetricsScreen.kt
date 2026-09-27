package com.gymlog.app.ui.screens.bodymetrics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymlog.app.data.local.entities.BodyMetricEntity
import com.gymlog.app.domain.calculations.UnitConverter
import com.gymlog.app.domain.model.WeightUnit
import com.gymlog.app.ui.components.ComposeLineChart
import com.gymlog.app.ui.components.EmptyState
import com.gymlog.app.ui.components.IosGroupedCard
import com.gymlog.app.ui.components.LoadingState
import com.gymlog.app.ui.theme.IosBlueDark
import com.gymlog.app.ui.theme.IosGreenDark
import com.gymlog.app.ui.theme.IosRedDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BodyMetricsScreen(
    viewModel: BodyMetricsViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingMetric by remember { mutableStateOf<BodyMetricEntity?>(null) }
    var deletingMetricId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onBack
                            )
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = IosBlueDark,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Back",
                            style = MaterialTheme.typography.bodyLarge,
                            color = IosBlueDark
                        )
                    }

                    Text(
                        text = "Body Metrics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Log Body Metric",
                            tint = IosBlueDark,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingState(message = "Loading body metrics...")
        } else if (uiState.metrics.isEmpty()) {
            EmptyState(
                title = "No Body Metrics Yet",
                message = "Log your weight and height to start tracking your body composition trends over time.",
                icon = Icons.Default.MonitorWeight,
                actionLabel = "Log Weight & Height",
                onActionClick = { showAddDialog = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { Spacer(modifier = Modifier.height(2.dp)) }

                // 1. Current Stats Row
                item {
                    IosGroupedCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "CURRENT WEIGHT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val weightText = uiState.latestWeightKg?.let {
                                    UnitConverter.formatWeight(it, uiState.weightUnit)
                                } ?: "—"
                                Text(
                                    text = weightText,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "CURRENT HEIGHT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val heightText = uiState.latestHeightCm?.let {
                                    if (it % 1.0 == 0.0) String.format(Locale.US, "%.0f cm", it)
                                    else String.format(Locale.US, "%.1f cm", it)
                                } ?: "—"
                                Text(
                                    text = heightText,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // 2. Weight Trend Chart (reusing ComposeLineChart)
                item {
                    IosGroupedCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "BODY WEIGHT TREND",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "${uiState.chartPoints.size} logged",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IosBlueDark
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            ComposeLineChart(
                                points = uiState.chartPoints,
                                unitLabel = uiState.weightUnit.symbol,
                                lineColor = IosBlueDark,
                                pointColor = IosBlueDark
                            )
                        }
                    }
                }

                // 3. History Header
                item {
                    Text(
                        text = "HISTORY (${uiState.metrics.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )
                }

                // 4. Inset Grouped History List
                item {
                    IosGroupedCard {
                        uiState.metrics.forEachIndexed { index, metric ->
                            BodyMetricHistoryRow(
                                metric = metric,
                                unit = uiState.weightUnit,
                                showDivider = index < uiState.metrics.size - 1,
                                onEdit = { editingMetric = metric },
                                onDelete = { deletingMetricId = metric.id }
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }

    if (showAddDialog) {
        BodyMetricDialog(
            title = "Log Body Metric",
            initialDate = System.currentTimeMillis(),
            initialWeightDisplay = "",
            initialHeightCm = uiState.latestHeightCm?.let {
                if (it % 1.0 == 0.0) String.format(Locale.US, "%.0f", it)
                else String.format(Locale.US, "%.1f", it)
            } ?: "",
            initialNote = "",
            unit = uiState.weightUnit,
            onDismiss = { showAddDialog = false },
            onConfirm = { date, weight, height, note ->
                viewModel.addMetric(date, weight, height, note)
                showAddDialog = false
            }
        )
    }

    editingMetric?.let { metric ->
        val weightStr = metric.weightKg?.let { UnitConverter.formatWeightValueOnly(it, uiState.weightUnit) } ?: ""
        val heightStr = metric.heightCm?.let {
            if (it % 1.0 == 0.0) String.format(Locale.US, "%.0f", it)
            else String.format(Locale.US, "%.1f", it)
        } ?: ""

        BodyMetricDialog(
            title = "Edit Body Metric",
            initialDate = metric.dateEpochMillis,
            initialWeightDisplay = weightStr,
            initialHeightCm = heightStr,
            initialNote = metric.note ?: "",
            unit = uiState.weightUnit,
            onDismiss = { editingMetric = null },
            onConfirm = { date, weight, height, note ->
                viewModel.updateMetric(metric, date, weight, height, note)
                editingMetric = null
            }
        )
    }

    deletingMetricId?.let { id ->
        AlertDialog(
            onDismissRequest = { deletingMetricId = null },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = { Text("Delete Entry?", fontWeight = FontWeight.Bold) },
            text = { Text("This body metric entry will be permanently removed.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteMetric(id)
                    deletingMetricId = null
                }) {
                    Text("Delete", color = IosRedDark, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingMetricId = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
fun BodyMetricHistoryRow(
    metric: BodyMetricEntity,
    unit: WeightUnit,
    showDivider: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }
    val dateText = remember(metric.dateEpochMillis) { dateFormat.format(Date(metric.dateEpochMillis)) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    metric.weightKg?.let { w ->
                        Text(
                            text = UnitConverter.formatWeight(w, unit),
                            style = MaterialTheme.typography.bodySmall,
                            color = IosBlueDark,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    metric.heightCm?.let { h ->
                        val hStr = if (h % 1.0 == 0.0) String.format(Locale.US, "%.0f cm", h) else String.format(Locale.US, "%.1f cm", h)
                        Text(
                            text = hStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (!metric.note.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = metric.note,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = IosRedDark) },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = IosRedDark) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun BodyMetricDialog(
    title: String,
    initialDate: Long,
    initialWeightDisplay: String,
    initialHeightCm: String,
    initialNote: String,
    unit: WeightUnit,
    onDismiss: () -> Unit,
    onConfirm: (dateEpochMillis: Long, weight: Double?, height: Double?, note: String?) -> Unit
) {
    var dateMillis by remember { mutableLongStateOf(initialDate) }
    var weightText by remember { mutableStateOf(initialWeightDisplay) }
    var heightText by remember { mutableStateOf(initialHeightCm) }
    var noteText by remember { mutableStateOf(initialNote) }

    val dateFormat = remember { SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()) }
    val isToday = remember(dateMillis) {
        val now = System.currentTimeMillis()
        val dayMillis = 24 * 60 * 60 * 1000L
        (now / dayMillis) == (dateMillis / dayMillis)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Date Section with Quick Buttons
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DATE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = dateFormat.format(Date(dateMillis)),
                            style = MaterialTheme.typography.bodySmall,
                            color = IosBlueDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val now = System.currentTimeMillis()
                        val dayMillis = 24 * 60 * 60 * 1000L
                        QuickDatePill(
                            label = "Today",
                            isSelected = isToday,
                            onClick = { dateMillis = now }
                        )
                        QuickDatePill(
                            label = "Yesterday",
                            isSelected = (now - dateMillis) in (12 * 3600 * 1000L)..(36 * 3600 * 1000L),
                            onClick = { dateMillis = now - dayMillis }
                        )
                        QuickDatePill(
                            label = "2 Days Ago",
                            isSelected = (now - dateMillis) in (36 * 3600 * 1000L)..(60 * 3600 * 1000L),
                            onClick = { dateMillis = now - (2 * dayMillis) }
                        )
                    }
                }

                // Weight Input
                Column {
                    Text(
                        text = "WEIGHT (${unit.symbol.uppercase()})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    ) {
                        BasicTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(IosBlueDark),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            decorationBox = { inner ->
                                if (weightText.isEmpty()) {
                                    Text(
                                        "e.g. 75.5",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                }
                                inner()
                            }
                        )
                    }
                }

                // Height Input
                Column {
                    Text(
                        text = "HEIGHT (CM, OPTIONAL)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    ) {
                        BasicTextField(
                            value = heightText,
                            onValueChange = { heightText = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(IosBlueDark),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            decorationBox = { inner ->
                                if (heightText.isEmpty()) {
                                    Text(
                                        "e.g. 180",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                }
                                inner()
                            }
                        )
                    }
                }

                // Note Input
                Column {
                    Text(
                        text = "NOTE (OPTIONAL)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    ) {
                        BasicTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(IosBlueDark),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            decorationBox = { inner ->
                                if (noteText.isEmpty()) {
                                    Text(
                                        "e.g. Morning fasted weigh-in",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                }
                                inner()
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsedWeight = UnitConverter.parseInputWeight(weightText)
                    val parsedHeight = UnitConverter.parseInputWeight(heightText)
                    val cleanNote = noteText.trim().ifBlank { null }
                    if (parsedWeight != null || parsedHeight != null || cleanNote != null) {
                        onConfirm(dateMillis, parsedWeight, parsedHeight, cleanNote)
                    }
                }
            ) {
                Text(
                    text = "Save",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = IosBlueDark
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

@Composable
private fun QuickDatePill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) IosBlueDark else MaterialTheme.colorScheme.outlineVariant
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
