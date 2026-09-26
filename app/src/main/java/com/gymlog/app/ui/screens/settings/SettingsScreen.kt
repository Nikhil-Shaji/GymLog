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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
    viewModel: SettingsViewModel
) {
    val settings by viewModel.settings.collectAsState()
    val backupEvent by viewModel.backupEvent.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var showImportConfirmDialog by remember { mutableStateOf(false) }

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

            // Section 2: Appearance
            item {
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
