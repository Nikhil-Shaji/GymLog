package com.gymlog.app.ui.components.bodydiagram3d

import android.annotation.SuppressLint
import android.opengl.GLSurfaceView
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.viewinterop.AndroidView
import com.gymlog.app.domain.model.MuscleRegion

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private val POSTERIOR_REGIONS = setOf(
    MuscleRegion.TRAPS,
    MuscleRegion.LATS,
    MuscleRegion.LOWER_BACK,
    MuscleRegion.GLUTES,
    MuscleRegion.HAMSTRINGS,
    MuscleRegion.CALVES,
    MuscleRegion.REAR_DELTS,
    MuscleRegion.TRICEPS
)

fun isPosteriorOriented(highlighted: Map<MuscleRegion, MuscleRole>, selected: MuscleRegion?): Boolean {
    if (selected != null) {
        return selected in POSTERIOR_REGIONS
    }
    val primaries = highlighted.filter { it.value == MuscleRole.PRIMARY }.keys
    if (primaries.isNotEmpty()) {
        val posteriorCount = primaries.count { it in POSTERIOR_REGIONS }
        return posteriorCount * 2 >= primaries.size
    }
    val secondaries = highlighted.filter { it.value == MuscleRole.SECONDARY }.keys
    if (secondaries.isNotEmpty()) {
        val posteriorCount = secondaries.count { it in POSTERIOR_REGIONS }
        return posteriorCount * 2 >= secondaries.size
    }
    return false
}

private const val DEFAULT_CAMERA_DISTANCE = 2.55f
private const val DEFAULT_PAN_Y = 0.0f

@SuppressLint("ClickableViewAccessibility")
@Composable
fun MuscleMap3DView(
    modifier: Modifier = Modifier,
    selectedRegion: MuscleRegion? = null,
    highlightedRegions: Map<MuscleRegion, MuscleRole> = emptyMap(),
    onFpsUpdate: ((Float) -> Unit)? = null
) {
    var renderer by remember { mutableStateOf<MuscleRenderer3D?>(null) }
    var glView by remember { mutableStateOf<GLSurfaceView?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Target-aware camera orientation: 0° for anterior (chest/abs/quads), 180° for posterior (back/glutes/hams)
    val defaultRotY = remember(highlightedRegions, selectedRegion) {
        if (isPosteriorOriented(highlightedRegions, selectedRegion)) 180f else 0f
    }

    var rotX by remember(highlightedRegions, selectedRegion) { mutableFloatStateOf(0f) }
    var rotY by remember(highlightedRegions, selectedRegion) { mutableFloatStateOf(defaultRotY) }
    var distance by remember(highlightedRegions, selectedRegion) { mutableFloatStateOf(DEFAULT_CAMERA_DISTANCE) }

    LaunchedEffect(selectedRegion, highlightedRegions) {
        renderer?.let { r ->
            r.selectedRegion = selectedRegion
            r.highlightedRegions = highlightedRegions
            r.rotationX = rotX
            r.rotationY = rotY
            r.cameraDistance = distance
            r.panY = DEFAULT_PAN_Y
        }
        glView?.requestRender()
    }

    DisposableEffect(lifecycleOwner, glView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glView?.onResume()
                Lifecycle.Event.ON_PAUSE -> glView?.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glView?.onPause()
        }
    }

    Box(
        modifier = modifier
            .pointerInput(highlightedRegions, selectedRegion) {
                detectTransformGestures { _, pan, zoom, _ ->
                    // Drag rotation
                    rotY += pan.x * 0.5f
                    rotX = (rotX + pan.y * 0.5f).coerceIn(-60f, 60f)

                    // Zoom
                    distance = (distance / zoom).coerceIn(1.5f, 4.5f)

                    renderer?.let {
                        it.rotationY = rotY
                        it.rotationX = rotX
                        it.cameraDistance = distance
                    }
                    glView?.requestRender()
                }
            }
    ) {
        AndroidView(
            factory = { context ->
                GLSurfaceView(context).apply {
                    setEGLContextClientVersion(2)
                    preserveEGLContextOnPause = true
                    val r = MuscleRenderer3D(context, onFpsUpdate).also {
                        it.rotationX = rotX
                        it.rotationY = rotY
                        it.cameraDistance = distance
                        it.panY = DEFAULT_PAN_Y
                        it.selectedRegion = selectedRegion
                        it.highlightedRegions = highlightedRegions
                    }
                    renderer = r
                    setRenderer(r)
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    glView = this
                }
            },
            onRelease = { view ->
                view.onPause()
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
