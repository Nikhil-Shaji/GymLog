package com.gymlog.app.ui.screens.progress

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymlog.app.domain.calculations.UnitConverter
import com.gymlog.app.ui.components.ComposeLineChart
import com.gymlog.app.ui.components.EmptyState
import com.gymlog.app.ui.components.IosGroupedCard
import com.gymlog.app.ui.components.IosSegmentedControl
import com.gymlog.app.ui.components.LoadingState
import com.gymlog.app.ui.components.bodydiagram.BodyMuscleDiagramCard
import com.gymlog.app.ui.theme.IosBlueDark
import com.gymlog.app.ui.theme.IosOrangeDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExerciseProgressScreen(
    viewModel: ExerciseProgressViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            // Apple Navigation Header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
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
                                text = "Exercises",
                                style = MaterialTheme.typography.bodyLarge,
                                color = IosBlueDark
                            )
                        }

                        Text(
                            text = uiState.exercise?.name ?: "Progress",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        Spacer(modifier = Modifier.width(48.dp))
                    }
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingState(message = "Loading progress...")
        } else {
            val unit = uiState.weightUnit
            val primaryMuscles = remember(uiState.exercise) {
                uiState.exercise?.primaryMuscleRegions()?.toSet() ?: emptySet()
            }
            val secondaryMuscles = remember(uiState.exercise) {
                uiState.exercise?.secondaryMuscleRegions()?.toSet() ?: emptySet()
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { Spacer(modifier = Modifier.height(4.dp)) }

                // Muscle Activation Diagram Card
                if (primaryMuscles.isNotEmpty() || secondaryMuscles.isNotEmpty()) {
                    item {
                        BodyMuscleDiagramCard(
                            primaryMuscles = primaryMuscles,
                            secondaryMuscles = secondaryMuscles,
                            title = "TARGET MUSCLES"
                        )
                    }
                }

                // PR Highlights Inset Card
                item {
                    IosGroupedCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(IosOrangeDark.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = "PRs",
                                        tint = IosOrangeDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "PERSONAL RECORDS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = IosOrangeDark,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val maxWeight = UnitConverter.formatWeight(uiState.prs.maxWeightKg, unit)
                                val max1RM = UnitConverter.formatWeight(uiState.prs.maxEstimated1RMKg, unit)
                                val maxVol = UnitConverter.kgToDisplay(uiState.prs.maxVolumeKg, unit)

                                Column {
                                    Text("Max Weight", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(maxWeight, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Column {
                                    Text("Est. 1RM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(max1RM, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Column {
                                    Text("Set Volume", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("${maxVol.toInt()} ${unit.symbol}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }

                // Apple Segmented Control for Metric
                item {
                    val metricIndex = when (uiState.selectedMetric) {
                        ChartMetric.ESTIMATED_1RM -> 0
                        ChartMetric.MAX_WEIGHT -> 1
                        ChartMetric.WEEKLY_VOLUME -> 2
                    }
                    IosSegmentedControl(
                        items = listOf("Est. 1RM", "Max Weight", "Weekly Vol"),
                        selectedIndex = metricIndex,
                        onSelect = { idx ->
                            val metric = when (idx) {
                                1 -> ChartMetric.MAX_WEIGHT
                                2 -> ChartMetric.WEEKLY_VOLUME
                                else -> ChartMetric.ESTIMATED_1RM
                            }
                            viewModel.selectMetric(metric)
                        }
                    )
                }

                // Chart Card
                item {
                    IosGroupedCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = when (uiState.selectedMetric) {
                                    ChartMetric.ESTIMATED_1RM -> "Estimated 1RM Trend"
                                    ChartMetric.MAX_WEIGHT -> "Heaviest Weight Trend"
                                    ChartMetric.WEEKLY_VOLUME -> "Total Volume Per Week"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            ComposeLineChart(
                                points = uiState.chartPoints,
                                unitLabel = unit.symbol
                            )
                        }
                    }
                }

                // Historical Sets Header
                item {
                    Text(
                        text = "HISTORY (${uiState.historicalSets.size} SETS)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                    )
                }

                if (uiState.historicalSets.isEmpty()) {
                    item {
                        EmptyState(
                            title = "No Logged Sets",
                            message = "Sets logged in completed workouts will appear here."
                        )
                    }
                } else {
                    val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
                    item {
                        IosGroupedCard {
                            uiState.historicalSets.forEachIndexed { index, set ->
                                val dateStr = dateFormat.format(Date(set.sessionStartTime))
                                val displayWeight = UnitConverter.formatWeight(set.weightKg, unit)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dateStr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$displayWeight × ${set.reps} reps",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (index < uiState.historicalSets.size - 1) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 16.dp),
                                        thickness = 0.5.dp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}
