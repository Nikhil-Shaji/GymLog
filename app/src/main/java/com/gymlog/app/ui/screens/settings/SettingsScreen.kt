package com.gymlog.app.ui.screens.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardType
import com.gymlog.app.domain.calculations.UnitConverter
import com.gymlog.app.ui.components.getPlateColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymlog.app.domain.model.ThemeMode
import com.gymlog.app.domain.model.WeightUnit
import com.gymlog.app.ui.components.IosGroupedCard
import com.gymlog.app.ui.components.IosLargeTitleHeader
import com.gymlog.app.ui.components.IosListRow
import com.gymlog.app.ui.components.IosSegmentedControl
import com.gymlog.app.ui.theme.IosBlueDark
import com.gymlog.app.ui.theme.IosGreenDark
import com.gymlog.app.ui.theme.IosIndigoDark
import com.gymlog.app.ui.theme.IosOrangeDark
import com.gymlog.app.ui.theme.IosRedDark

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateToBodyMetrics: () -> Unit = {},
    onNavigateToSpike3D: () -> Unit = {}
) {
    val settings by viewModel.settings.collectAsState()
    val backupEvent by viewModel.backupEvent.collectAsState()
    val restTimerSoundEnabled by viewModel.restTimerSoundEnabled.collectAsState()
    val restTimerVibrationEnabled by viewModel.restTimerVibrationEnabled.collectAsState()
    val weeklySetTarget by viewModel.weeklySetTarget.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val showDailyQuote by viewModel.showDailyQuote.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var showImportConfirmDialog by remember { mutableStateOf(false) }
    var showCustomBarDialog by remember { mutableStateOf(false) }
    var customBarInput by remember { mutableStateOf("") }
    var showWeeklyTargetDialog by remember { mutableStateOf(false) }
    var weeklyTargetInput by remember { mutableStateOf("") }
    var showNameDialog by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf("") }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.exportToJson(context.contentResolver, it) }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            pendingImportUri = it
            showImportConfirmDialog = true
        }
    }

    LaunchedEffect(backupEvent) {
        backupEvent?.let { event ->
            snackbarHostState.showSnackbar(event.message)
            viewModel.clearBackupEvent()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Apple Large Title
            item {
                Spacer(modifier = Modifier.height(12.dp))
                IosLargeTitleHeader(title = "Settings")
            }

            // Section 0: Profile
            item {
                Column {
                    IosSectionHeader("PROFILE")
                    IosGroupedCard {
                        IosListRow(
                            title = "Your Name",
                            subtitle = userName ?: "Not set",
                            icon = Icons.Default.Person,
                            iconBackground = IosIndigoDark,
                            showChevron = true,
                            onClick = {
                                nameInput = userName ?: ""
                                showNameDialog = true
                            }
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(start = 60.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outline
                        )

                        IosListRow(
                            title = "Show Daily Quote",
                            subtitle = "Motivational quote on Home screen",
                            icon = Icons.Default.FormatQuote,
                            iconBackground = IosOrangeDark,
                            trailing = {
                                Switch(
                                    checked = showDailyQuote,
                                    onCheckedChange = { viewModel.setShowDailyQuote(context, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = IosGreenDark,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant
                                    )
                                )
                            }
                        )
                    }
                }
            }

            // Section 1: Workout Preferences
            item {
                Column {
                    IosSectionHeader("WORKOUT PREFERENCES")
                    IosGroupedCard {
                        // Weight Unit Picker
                        val unitIndex = if (settings.weightUnit.equals("LB", ignoreCase = true)) 1 else 0
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IosSettingsIconBox(icon = Icons.Default.Scale, color = IosBlueDark)
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = "Weight Unit",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            IosSegmentedControl(
                                items = listOf("Kilograms (kg)", "Pounds (lb)"),
                                selectedIndex = unitIndex,
                                onSelect = { idx ->
                                    viewModel.setWeightUnit(if (idx == 0) WeightUnit.KG else WeightUnit.LB)
                                }
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(start = 60.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outline
                        )

                        // Default Rest Timer Row & Slider
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IosSettingsIconBox(icon = Icons.Default.Timer, color = IosOrangeDark)
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = "Default Rest Timer",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "${settings.defaultRestSeconds}s",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = IosGreenDark
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Slider(
                                value = settings.defaultRestSeconds.toFloat(),
                                onValueChange = { viewModel.setDefaultRestSeconds(it.toInt()) },
                                valueRange = 30f..300f,
                                steps = 8,
                                colors = SliderDefaults.colors(
                                    thumbColor = IosGreenDark,
                                    activeTrackColor = IosGreenDark,
                                    inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(start = 60.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outline
                        )

                        // Rest Timer Sound Toggle
                        IosListRow(
                            title = "Rest Timer Sound",
                            subtitle = "Chime when timer finishes",
                            icon = Icons.Default.Notifications,
                            iconBackground = IosBlueDark,
                            showDivider = true,
                            trailing = {
                                Switch(
                                    checked = restTimerSoundEnabled,
                                    onCheckedChange = { viewModel.setRestTimerSoundEnabled(context, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = IosGreenDark,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant
                                    )
                                )
                            }
                        )

                        // Rest Timer Vibration Toggle
                        IosListRow(
                            title = "Rest Timer Vibration",
                            subtitle = "Double-pulse haptic alert",
                            icon = Icons.Default.Vibration,
                            iconBackground = Color(0xFF5E5CE6),
                            showDivider = true,
                            trailing = {
                                Switch(
                                    checked = restTimerVibrationEnabled,
                                    onCheckedChange = { viewModel.setRestTimerVibrationEnabled(context, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = IosGreenDark,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant
                                    )
                                )
                            }
                        )

                        // Weekly Set Target
                        IosListRow(
                            title = "Weekly Set Target",
                            subtitle = "Goal for completed sets per week",
                            icon = Icons.Default.EmojiEvents,
                            iconBackground = IosOrangeDark,
                            showChevron = true,
                            showDivider = true,
                            trailing = {
                                Text(
                                    text = "$weeklySetTarget sets",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = IosOrangeDark
                                )
                            },
                            onClick = {
                                weeklyTargetInput = weeklySetTarget.toString()
                                showWeeklyTargetDialog = true
                            }
                        )

                        // Keep Screen Awake Switch
                        IosListRow(
                            title = "Keep Screen On",
                            subtitle = "During active workouts",
                            icon = Icons.Default.StayCurrentPortrait,
                            iconBackground = IosIndigoDark,
                            showDivider = false,
                            trailing = {
                                Switch(
                                    checked = settings.keepScreenOn,
                                    onCheckedChange = { viewModel.setKeepScreenOn(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = IosGreenDark,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant
                                    )
                                )
                            }
                        )
                    }
                }
            }

            // Dedicated Section: Body Stats
            item {
                Column {
                    IosSectionHeader("BODY STATS")
                    IosGroupedCard {
                        IosListRow(
                            title = "Body Metrics",
                            subtitle = "Weight & height tracking, BMI & trends",
                            icon = Icons.Default.MonitorWeight,
                            iconBackground = IosBlueDark,
                            showChevron = true,
                            onClick = onNavigateToBodyMetrics
                        )
                    }
                }
            }

            // Section 2: Bar & Plates (Plate Calculator)
            item {
                val currentUnit = WeightUnit.fromString(settings.weightUnit)
                val availablePlates = remember(settings.availablePlatesKg) {
                    settings.getAvailablePlatesList()
                }
                val standardPlates = remember {
                    listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
                }

                val currentBarWeight = settings.barWeightKg
                val barPresetIndex = when {
                    kotlin.math.abs(currentBarWeight - 20.0) < 0.05 -> 0
                    kotlin.math.abs(currentBarWeight - 15.0) < 0.05 -> 1
                    kotlin.math.abs(currentBarWeight - 10.0) < 0.05 -> 2
                    else -> 3
                }

                val presetLabels = if (currentUnit == WeightUnit.KG) {
                    listOf("20 kg", "15 kg", "10 kg", "Custom")
                } else {
                    listOf("45 lb", "35 lb", "25 lb", "Custom")
                }

                Column {
                    IosSectionHeader("BAR & PLATES (PLATE CALCULATOR)")
                    IosGroupedCard {
                        // Barbell weight row & selector
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IosSettingsIconBox(icon = Icons.Default.FitnessCenter, color = IosOrangeDark)
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = "Barbell Weight",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = UnitConverter.formatWeight(currentBarWeight, currentUnit),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = IosOrangeDark
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            IosSegmentedControl(
                                items = presetLabels,
                                selectedIndex = barPresetIndex,
                                onSelect = { idx ->
                                    when (idx) {
                                        0 -> viewModel.setBarWeight(if (currentUnit == WeightUnit.KG) 20.0 else UnitConverter.displayToKg(45.0, WeightUnit.LB))
                                        1 -> viewModel.setBarWeight(if (currentUnit == WeightUnit.KG) 15.0 else UnitConverter.displayToKg(35.0, WeightUnit.LB))
                                        2 -> viewModel.setBarWeight(if (currentUnit == WeightUnit.KG) 10.0 else UnitConverter.displayToKg(25.0, WeightUnit.LB))
                                        3 -> {
                                            customBarInput = UnitConverter.formatWeightValueOnly(currentBarWeight, currentUnit)
                                            showCustomBarDialog = true
                                        }
                                    }
                                }
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(start = 16.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outline
                        )

                        // Subtitle for plates
                        Text(
                            text = "AVAILABLE PLATES",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp)
                        )

                        // Plate list toggles
                        standardPlates.forEachIndexed { index, plateKg ->
                            val isChecked = availablePlates.contains(plateKg)
                            val plateColor = getPlateColor(plateKg)
                            val isLast = index == standardPlates.lastIndex

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(plateColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.4f))
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = UnitConverter.formatWeight(plateKg, currentUnit),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (currentUnit == WeightUnit.LB) {
                                            Text(
                                                text = "${plateKg} kg Olympic",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Switch(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        if (!checked && availablePlates.size <= 1 && isChecked) {
                                            // Keep at least one plate enabled
                                        } else {
                                            viewModel.togglePlate(plateKg, checked)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = IosGreenDark,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = MaterialTheme.colorScheme.outlineVariant
                                    )
                                )
                            }

                            if (!isLast) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 54.dp),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            }

            // Section 3: Appearance
            item {
                val muscleMapStyle by viewModel.muscleMapStyle.collectAsState()
                val styleIndex = if (muscleMapStyle == com.gymlog.app.domain.model.MuscleMapStyle.STYLE_3D) 1 else 0

                Column {
                    IosSectionHeader("APPEARANCE")
                    IosGroupedCard {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IosSettingsIconBox(icon = Icons.Default.Brightness4, color = Color(0xFF5E5CE6))
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = "Theme Mode",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            val currentModeIndex = when (settings.themeMode.uppercase()) {
                                "LIGHT" -> 2
                                "DARK" -> 1
                                else -> 0
                            }
                            IosSegmentedControl(
                                items = listOf("System", "Dark", "Light"),
                                selectedIndex = currentModeIndex,
                                onSelect = { idx ->
                                    val mode = when (idx) {
                                        1 -> ThemeMode.DARK
                                        2 -> ThemeMode.LIGHT
                                        else -> ThemeMode.SYSTEM
                                    }
                                    viewModel.setThemeMode(mode)
                                }
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(start = 60.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outline
                        )

                        // Muscle Map Style (2D / 3D)
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IosSettingsIconBox(icon = Icons.Default.FitnessCenter, color = IosOrangeDark)
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "Muscle Map Style",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (muscleMapStyle == com.gymlog.app.domain.model.MuscleMapStyle.STYLE_3D) "3D Anatomical Viewport" else "2D Flat Anatomy Diagram",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            IosSegmentedControl(
                                items = listOf("2D Diagram", "3D Model"),
                                selectedIndex = styleIndex,
                                onSelect = { idx ->
                                    viewModel.setMuscleMapStyle(
                                        context,
                                        if (idx == 1) com.gymlog.app.domain.model.MuscleMapStyle.STYLE_3D else com.gymlog.app.domain.model.MuscleMapStyle.STYLE_2D
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Section 3: Data & Backup
            item {
                Column {
                    IosSectionHeader("DATA & BACKUP")
                    IosGroupedCard {
                        IosListRow(
                            title = "Export Backup",
                            subtitle = "Save all data to a JSON file",
                            icon = Icons.Default.Download,
                            iconBackground = IosGreenDark,
                            showChevron = true,
                            showDivider = true,
                            onClick = {
                                val timestamp = java.time.LocalDateTime.now()
                                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                                exportLauncher.launch("GymLog_Backup_$timestamp.json")
                            }
                        )

                        IosListRow(
                            title = "Import Backup",
                            subtitle = "Restore database from JSON file",
                            icon = Icons.Default.Upload,
                            iconBackground = IosBlueDark,
                            showChevron = true,
                            showDivider = false,
                            onClick = {
                                importLauncher.launch(arrayOf("application/json", "*/*"))
                            }
                        )
                    }
                }
            }

            // Section 4: Privacy & App Information
            item {
                Column {
                    IosSectionHeader("PRIVACY & STORAGE")
                    IosGroupedCard {
                        IosListRow(
                            title = "100% Offline-First",
                            subtitle = "Zero internet permission • Zero analytics",
                            icon = Icons.Default.Lock,
                            iconBackground = Color(0xFF636366),
                            showChevron = false,
                            showDivider = false
                        )
                    }
                }
            }

            // Section 5: Developer / Labs Spike
            item {
                Column {
                    IosSectionHeader("DEVELOPER / LABS")
                    IosGroupedCard {
                        IosListRow(
                            title = "3D Muscle Map Spike",
                            subtitle = "Interactive model & real-time benchmark",
                            icon = Icons.Default.FitnessCenter,
                            iconBackground = IosOrangeDark,
                            showChevron = true,
                            showDivider = false,
                            onClick = onNavigateToSpike3D
                        )
                    }
                }
            }

            // Footer Version
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "GymLog version 1.0.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showImportConfirmDialog && pendingImportUri != null) {
        AlertDialog(
            onDismissRequest = {
                showImportConfirmDialog = false
                pendingImportUri = null
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = {
                Text(
                    text = "Import Backup?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Importing will merge exercises and routines, and restore your completed sessions and PRs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val uri = pendingImportUri
                        showImportConfirmDialog = false
                        pendingImportUri = null
                        if (uri != null) {
                            viewModel.importFromJson(context.contentResolver, uri)
                        }
                    }
                ) {
                    Text(
                        text = "Import",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IosBlueDark
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showImportConfirmDialog = false
                        pendingImportUri = null
                    }
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }

    if (showCustomBarDialog) {
        var errorText by remember { mutableStateOf<String?>(null) }
        val currentUnit = WeightUnit.fromString(settings.weightUnit)

        AlertDialog(
            onDismissRequest = { showCustomBarDialog = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = {
                Text(
                    text = "Custom Barbell Weight",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column {
                    Text(
                        text = "Enter the weight of your empty bar or specialty barbell in ${currentUnit.symbol}:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customBarInput,
                        onValueChange = {
                            customBarInput = it
                            errorText = null
                        },
                        label = { Text("Bar Weight (${currentUnit.symbol})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        isError = errorText != null,
                        supportingText = errorText?.let { { Text(it, color = IosRedDark) } }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsed = UnitConverter.parseInputWeight(customBarInput)
                        if (parsed == null || parsed <= 0.0) {
                            errorText = "Please enter a valid positive weight"
                        } else {
                            val inKg = UnitConverter.displayToKg(parsed, currentUnit)
                            viewModel.setBarWeight(inKg)
                            showCustomBarDialog = false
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
                TextButton(
                    onClick = { showCustomBarDialog = false }
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }

    if (showWeeklyTargetDialog) {
        var errorText by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showWeeklyTargetDialog = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = {
                Text(
                    text = "Weekly Set Target",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column {
                    Text(
                        text = "Set your weekly target for completed working sets (default is 50):",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = weeklyTargetInput,
                        onValueChange = {
                            weeklyTargetInput = it
                            errorText = null
                        },
                        label = { Text("Target Sets") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        isError = errorText != null,
                        supportingText = errorText?.let { { Text(it, color = IosRedDark) } }
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsed = weeklyTargetInput.trim().toIntOrNull()
                        if (parsed == null || parsed <= 0) {
                            errorText = "Please enter a valid positive number"
                        } else {
                            viewModel.setWeeklySetTarget(context, parsed)
                            showWeeklyTargetDialog = false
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
                TextButton(onClick = { showWeeklyTargetDialog = false }) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            title = {
                Text(
                    text = "Your Name",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column {
                    Text(
                        text = "Set your name for a personalized greeting on the Home screen. Leave blank to clear.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        singleLine = true,
                        placeholder = { Text("e.g. Alex") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.setUserName(context, nameInput.trim().ifBlank { null })
                        showNameDialog = false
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
                TextButton(onClick = { showNameDialog = false }) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}

@Composable
private fun IosSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 0.5.sp,
        modifier = Modifier.padding(start = 16.dp, bottom = 6.dp)
    )
}

@Composable
private fun IosSettingsIconBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
        )
    }
}
