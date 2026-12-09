package com.example.render3d

import android.opengl.GLSurfaceView
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.BodyType
import com.example.model.GarmentItem
import com.example.model.GarmentSlot
import kotlin.math.abs

@Composable
fun Mannequin3DViewport(
    bodyType: BodyType,
    outfit: Map<GarmentSlot, GarmentItem>,
    selectedSlot: GarmentSlot?,
    autoRotate: Boolean,
    zoomLevel: Float,
    snapRequestToken: Int,
    targetYawDeg: Float,
    onAutoRotateChanged: (Boolean) -> Unit,
    onZoomChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember { MannequinRenderer() }

    val glView = remember {
        object : GLSurfaceView(context) {
            private var lastX = 0f
            private var lastY = 0f
            private var isDragging = false

            private val scaleDetector = ScaleGestureDetector(
                context,
                object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    override fun onScale(detector: ScaleGestureDetector): Boolean {
                        val nextZoom = (renderer.zoom * detector.scaleFactor).coerceIn(0.68f, 1.85f)
                        renderer.zoom = nextZoom
                        onZoomChanged(nextZoom)
                        return true
                    }
                }
            )

            override fun onTouchEvent(event: MotionEvent): Boolean {
                parent?.requestDisallowInterceptTouchEvent(true)
                scaleDetector.onTouchEvent(event)

                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        lastX = event.x
                        lastY = event.y
                        isDragging = true
                        renderer.yawVelocity = 0f
                        onAutoRotateChanged(false)
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (!scaleDetector.isInProgress && isDragging && event.pointerCount == 1) {
                            val dx = event.x - lastX
                            val dy = event.y - lastY
                            lastX = event.x
                            lastY = event.y
                            renderer.yawDeg = (renderer.yawDeg + dx * 0.48f) % 360f
                            renderer.pitchDeg = (renderer.pitchDeg + dy * 0.24f).coerceIn(-18f, 38f)
                            if (abs(dx) > 1.5f) {
                                renderer.yawVelocity = (dx * 0.28f).coerceIn(-12f, 12f)
                            }
                        }
                    }
                    MotionEvent.ACTION_POINTER_DOWN -> {
                        isDragging = false
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        isDragging = false
                    }
                }
                return true
            }
        }.apply {
            setEGLContextClientVersion(2)
            setEGLConfigChooser(8, 8, 8, 8, 16, 0)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }

    LaunchedEffect(bodyType, outfit) {
        renderer.updateScene(bodyType, outfit)
    }

    LaunchedEffect(autoRotate) {
        renderer.autoRotate = autoRotate
    }

    LaunchedEffect(zoomLevel) {
        renderer.zoom = zoomLevel
    }

    LaunchedEffect(snapRequestToken) {
        if (snapRequestToken > 0) {
            renderer.yawVelocity = 0f
            renderer.yawDeg = targetYawDeg
            renderer.pitchDeg = 8f
        }
    }

    LaunchedEffect(selectedSlot) {
        renderer.highlightedSlotTag = when (selectedSlot) {
            GarmentSlot.TOP -> 1f
            GarmentSlot.OUTERWEAR -> 2f
            GarmentSlot.BOTTOM -> 3f
            GarmentSlot.FOOTWEAR -> 4f
            GarmentSlot.ACCESSORY -> 5f
            null -> -1f
        }
    }

    DisposableEffect(glView) {
        onDispose {
            glView.onPause()
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { glView },
            modifier = Modifier.fillMaxSize(),
            onRelease = { view -> view.onPause() }
        )
    }
}
