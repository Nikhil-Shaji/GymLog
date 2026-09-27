package com.gymlog.app.ui.components.bodydiagram

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.collectAsState
import com.gymlog.app.data.preferences.UserPreferences
import com.gymlog.app.domain.model.MuscleMapStyle
import com.gymlog.app.ui.components.bodydiagram3d.MuscleMap3DView
import com.gymlog.app.ui.components.bodydiagram3d.MuscleRole
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymlog.app.domain.model.MuscleRegion
import com.gymlog.app.ui.components.IosGroupedCard
import com.gymlog.app.ui.components.IosSegmentedControl
import com.gymlog.app.ui.theme.IosGreenDark
import com.gymlog.app.ui.theme.IosOrangeDark
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min

object CachedBodyPaths {
    private val pathCache = ConcurrentHashMap<String, Path>()

    fun getOrParse(pathData: String): Path {
        return pathCache.getOrPut(pathData) {
            PathParser().parsePathString(pathData).toPath()
        }
    }
}

enum class BodyViewMode(val title: String) {
    FRONT("Front"),
    BACK("Back"),
    BOTH("Both")
}

val UntrainedMuscleColor = Color(0xFF2C2C2E)
val UntrainedMuscleStroke = Color(0xFF38383A)
val BodyOutlineColor = Color(0xFF48484A)
val NeutralLandmarkColor = Color(0xFF1C1C1E)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BodyMuscleDiagramCard(
    primaryMuscles: Set<MuscleRegion>,
    secondaryMuscles: Set<MuscleRegion>,
    modifier: Modifier = Modifier,
    title: String = "MUSCLE ACTIVATION",
    initialMode: BodyViewMode = BodyViewMode.BOTH,
    mapStyle: MuscleMapStyle = UserPreferences.muscleMapStyleFlow.collectAsState().value
) {
    var viewMode by remember { mutableStateOf(initialMode) }

    IosGroupedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with Segmented Control (in 2D mode) or 3D Indicator (in 3D mode)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.Bold
                )

                if (mapStyle == MuscleMapStyle.STYLE_2D) {
                    IosSegmentedControl(
                        items = listOf("Both", "Front", "Back"),
                        selectedIndex = when (viewMode) {
                            BodyViewMode.BOTH -> 0
                            BodyViewMode.FRONT -> 1
                            BodyViewMode.BACK -> 2
                        },
                        onSelect = { index ->
                            viewMode = when (index) {
                                0 -> BodyViewMode.BOTH
                                1 -> BodyViewMode.FRONT
                                else -> BodyViewMode.BACK
                            }
                        },
                        modifier = Modifier.width(180.dp)
                    )
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "3D VIEWPORT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (mapStyle == MuscleMapStyle.STYLE_3D) {
                // 3D Viewport View
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF141416))
                ) {
                    val highlighted = remember(primaryMuscles, secondaryMuscles) {
                        val map = mutableMapOf<MuscleRegion, MuscleRole>()
                        primaryMuscles.forEach { map[it] = MuscleRole.PRIMARY }
                        secondaryMuscles.forEach { if (!map.containsKey(it)) map[it] = MuscleRole.SECONDARY }
                        map
                    }
                    MuscleMap3DView(
                        modifier = Modifier.fillMaxSize(),
                        highlightedRegions = highlighted
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.BottomCenter)
                    ) {
                        Text(
                            text = "Drag to rotate • Pinch to zoom",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            } else {
                // Body Diagram View
                AnimatedContent(
                    targetState = viewMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "bodyViewTransition"
                ) { mode ->
                    when (mode) {
                        BodyViewMode.BOTH -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SingleBodyCanvas(
                                        isFront = true,
                                        primaryMuscles = primaryMuscles,
                                        secondaryMuscles = secondaryMuscles,
                                        modifier = Modifier
                                            .height(230.dp)
                                            .aspectRatio(0.5f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Front",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SingleBodyCanvas(
                                        isFront = false,
                                        primaryMuscles = primaryMuscles,
                                        secondaryMuscles = secondaryMuscles,
                                        modifier = Modifier
                                            .height(230.dp)
                                            .aspectRatio(0.5f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Back",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        BodyViewMode.FRONT -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(270.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                SingleBodyCanvas(
                                    isFront = true,
                                    primaryMuscles = primaryMuscles,
                                    secondaryMuscles = secondaryMuscles,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(vertical = 4.dp)
                                )
                            }
                        }
                        BodyViewMode.BACK -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(270.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                SingleBodyCanvas(
                                    isFront = false,
                                    primaryMuscles = primaryMuscles,
                                    secondaryMuscles = secondaryMuscles,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Legend & Activation Summary Badges
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Primary muscles
                if (primaryMuscles.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(IosGreenDark)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "PRIMARY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = IosGreenDark,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                primaryMuscles.forEach { muscle ->
                                    MuscleChip(name = muscle.displayName, color = IosGreenDark)
                                }
                            }
                        }
                    }
                }

                // Secondary muscles
                if (secondaryMuscles.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(IosOrangeDark)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "SECONDARY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = IosOrangeDark,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                secondaryMuscles.forEach { muscle ->
                                    MuscleChip(name = muscle.displayName, color = IosOrangeDark)
                                }
                            }
                        }
                    }
                }

                if (primaryMuscles.isEmpty() && secondaryMuscles.isEmpty()) {
                    Text(
                        text = "No muscle activation data assigned.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MuscleChip(
    name: String,
    color: Color
) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(6.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, color.copy(alpha = 0.3f))
    ) {
        Text(
            text = name,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun SingleBodyCanvas(
    isFront: Boolean,
    primaryMuscles: Set<MuscleRegion>,
    secondaryMuscles: Set<MuscleRegion>,
    modifier: Modifier = Modifier
) {
    val outlineD = remember(isFront) {
        if (isFront) BodyMusclePaths.OUTLINE_FRONT else BodyMusclePaths.OUTLINE_BACK
    }
    val outlinePath = remember(outlineD) { CachedBodyPaths.getOrParse(outlineD) }

    val neutralDs = remember(isFront) {
        if (isFront) BodyMusclePaths.NEUTRAL_FRONT else BodyMusclePaths.NEUTRAL_BACK
    }
    val neutralPaths = remember(neutralDs) {
        neutralDs.map { CachedBodyPaths.getOrParse(it) }
    }

    val muscleMap = remember(isFront) {
        if (isFront) BodyMusclePaths.FRONT_MUSCLE_PATHS else BodyMusclePaths.BACK_MUSCLE_PATHS
    }
    val parsedMuscles = remember(muscleMap) {
        muscleMap.mapValues { (_, paths) ->
            paths.map { CachedBodyPaths.getOrParse(it) }
        }
    }

    Canvas(modifier = modifier) {
        val vbWidth = 724f
        val vbHeight = 1448f
        val scale = min(size.width / vbWidth, size.height / vbHeight)
        val offsetX = (size.width - vbWidth * scale) / 2f
        val offsetY = (size.height - vbHeight * scale) / 2f

        withTransform({
            translate(offsetX, offsetY)
            scale(scale, scale, Offset.Zero)
            if (!isFront) {
                translate(-724f, 0f)
            }
        }) {
            // 1. Draw neutral anatomical landmarks
            neutralPaths.forEach { p ->
                drawPath(path = p, color = NeutralLandmarkColor)
                drawPath(
                    path = p,
                    color = Color(0xFF141416),
                    style = Stroke(width = 0.5f)
                )
            }

            // 2. Draw outer silhouette outline
            drawPath(
                path = outlinePath,
                color = BodyOutlineColor,
                style = Stroke(width = 2.0f)
            )

            // 3. Draw all muscle regions with appropriate activation color
            parsedMuscles.forEach { (region, paths) ->
                val (fillColor, strokeColor) = when {
                    region in primaryMuscles -> Pair(IosGreenDark, Color(0xFF1B6E32))
                    region in secondaryMuscles -> Pair(IosOrangeDark, Color(0xFF7A4B05))
                    else -> Pair(UntrainedMuscleColor, UntrainedMuscleStroke)
                }

                paths.forEach { path ->
                    drawPath(path = path, color = fillColor)
                    drawPath(
                        path = path,
                        color = strokeColor,
                        style = Stroke(width = 1.0f)
                    )
                }
            }
        }
    }
}
