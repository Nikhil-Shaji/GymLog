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

    var rotX by rememberSaveable { mutableFloatStateOf(0f) }
    var rotY by rememberSaveable { mutableFloatStateOf(0f) }
    var distance by rememberSaveable { mutableFloatStateOf(2.6f) }

    LaunchedEffect(selectedRegion, highlightedRegions) {
        renderer?.selectedRegion = selectedRegion
        renderer?.highlightedRegions = highlightedRegions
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
            .pointerInput(Unit) {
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
