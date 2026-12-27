package com.ustaka.toolbox.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.PointF
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.view.Surface
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.ar.core.Anchor
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.Plane
import com.google.ar.core.Point
import com.google.ar.core.Pose
import com.google.ar.core.Session
import com.google.ar.core.TrackingState
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.roundToInt
import kotlin.math.sqrt

private val ArCard = Color(0xFF131B2A)
private val ArCyan = Color(0xFF00D1FF)
private val ArGold = Color(0xFFFFC145)
private val ArGreen = Color(0xFF2EE59D)
private val ArCoral = Color(0xFFFF6B6B)
private val ArMuted = Color(0xFF94A3B8)

private data class ArSegment(
    val id: Long,
    val startAnchor: Anchor,
    val endAnchor: Anchor
)

private data class ProjectedSegment(
    val id: Long,
    val a: PointF,
    val b: PointF,
    val meters: Float
)

private data class ArHudState(
    val hasPlaneHit: Boolean = false,
    val trackingReady: Boolean = false,
    val statusText: String = "Води камерой, чтобы найти плоскость…",
    val pendingStart2d: PointF? = null,
    val currentHit2d: PointF? = null,
    val liveMeters: Float? = null,
    val savedSegments: List<ProjectedSegment> = emptyList(),
    val errorText: String? = null
)

/**
 * True 3D ARCore Ruler (works on ARCore-supported devices, e.g. TECNO CI8n).
 * Tap to place white round 3D Point A on a floor/wall/table plane, move camera to Point B
 * while watching the live line and real-time length grow/shrink, tap to lock Point B.
 * Supports multiple saved segments with an X delete button on each line.
 * Falls back cleanly to the camera-inclinometer SmartRulerAndArTab if ARCore is unavailable.
 */
@Composable
fun ArRulerOrFallbackTab(
    onSave: (String) -> Unit
) {
    val context = LocalContext.current
    val arAvailable = remember {
        try {
            ArCoreApk.getInstance().checkAvailability(context) == ArCoreApk.Availability.SUPPORTED_INSTALLED
        } catch (_: Exception) {
            false
        }
    }
    var useFallback by remember { mutableStateOf(!arAvailable) }

    if (useFallback) {
        Column(Modifier.fillMaxSize()) {
            if (arAvailable) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                    FilterChip(
                        selected = false,
                        onClick = { useFallback = false },
                        label = { Text("Вернуться к 3D AR-рулетке") }
                    )
                }
            }
            SmartRulerAndArTab(onSave)
        }
        return
    }

    var cameraGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        cameraGranted = it
    }

    if (!cameraGranted) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Для 3D AR-рулетки нужен доступ к камере", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Button(onClick = { permLauncher.launch(Manifest.permission.CAMERA) }, shape = RoundedCornerShape(12.dp)) {
                Text("Разрешить камеру")
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { useFallback = true }, shape = RoundedCornerShape(12.dp)) {
                Text("Открыть угловую рулетку", color = ArCyan)
            }
        }
        return
    }

    val renderer = remember { ArRulerRenderer(context) }
    var hud by remember { mutableStateOf(ArHudState()) }
    var segCount by remember { mutableIntStateOf(0) }
    var hasPending by remember { mutableStateOf(false) }

    val surfaceView = remember {
        GLSurfaceView(context).apply {
            preserveEGLContextOnPause = true
            setEGLContextClientVersion(2)
            setEGLConfigChooser(8, 8, 8, 8, 16, 0)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }

    LaunchedEffect(Unit) {
        renderer.onHudUpdate = { next ->
            hud = next
            segCount = next.savedSegments.size
        }
    }

    DisposableEffect(Unit) {
        renderer.resume()
        surfaceView.onResume()
        onDispose {
            surfaceView.onPause()
            renderer.pause()
            renderer.release()
        }
    }

    val density = LocalDensity.current

    Column(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color.Black)
                .border(1.dp, if (hud.hasPlaneHit) ArGreen.copy(alpha = 0.7f) else ArCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
        ) {
            AndroidView(
                factory = { surfaceView },
                modifier = Modifier.fillMaxSize()
            )

            // Crisp vector overlay: white round dots, live rubber-band line, saved lines, center crosshair
            Canvas(Modifier.fillMaxSize()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f)

                // Saved 3D segments
                hud.savedSegments.forEach { seg ->
                    val pa = Offset(seg.a.x, seg.a.y)
                    val pb = Offset(seg.b.x, seg.b.y)
                    drawLine(
                        color = Color.White,
                        start = pa,
                        end = pb,
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )
                    // White round anchor dot A
                    drawCircle(color = Color.White, radius = 14f, center = pa)
                    drawCircle(color = ArCyan, radius = 14f, center = pa, style = Stroke(width = 3f))
                    // White round anchor dot B
                    drawCircle(color = Color.White, radius = 14f, center = pb)
                    drawCircle(color = ArCyan, radius = 14f, center = pb, style = Stroke(width = 3f))
                }

                // Active rubber-band segment from Point A -> current crosshair hit point
                val start2d = hud.pendingStart2d
                val hit2d = hud.currentHit2d
                if (start2d != null) {
                    val pa = Offset(start2d.x, start2d.y)
                    if (hit2d != null) {
                        val pb = Offset(hit2d.x, hit2d.y)
                        drawLine(
                            color = ArGold,
                            start = pa,
                            end = pb,
                            strokeWidth = 6f,
                            cap = StrokeCap.Round,
                            pathEffect = dash
                        )
                    }
                    // White round dot A
                    drawCircle(color = Color.White, radius = 16f, center = pa)
                    drawCircle(color = ArGold, radius = 16f, center = pa, style = Stroke(width = 4f))
                }

                // Center aiming crosshair
                val cx = size.width / 2f
                val cy = size.height / 2f
                val retColor = if (hud.hasPlaneHit) ArGreen else Color.White.copy(alpha = 0.85f)
                drawCircle(retColor, radius = 24f, center = Offset(cx, cy), style = Stroke(width = 3f))
                drawCircle(if (hud.hasPlaneHit) Color.White else retColor, radius = 6f, center = Offset(cx, cy))
                drawLine(retColor, Offset(cx - 34f, cy), Offset(cx - 18f, cy), strokeWidth = 2.5f)
                drawLine(retColor, Offset(cx + 18f, cy), Offset(cx + 34f, cy), strokeWidth = 2.5f)
                drawLine(retColor, Offset(cx, cy - 34f), Offset(cx, cy - 18f), strokeWidth = 2.5f)
                drawLine(retColor, Offset(cx, cy + 18f), Offset(cx, cy + 34f), strokeWidth = 2.5f)
            }

            // Length pill + X delete button pinned at the midpoint of each saved segment
            hud.savedSegments.forEach { seg ->
                val midX = ((seg.a.x + seg.b.x) / 2f).roundToInt()
                val midY = ((seg.a.y + seg.b.y) / 2f).roundToInt()
                val label = formatMeters(seg.meters)
                Surface(
                    color = Color(0xE00C121C),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ArCyan.copy(alpha = 0.8f)),
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (midX - with(density) { 48.dp.roundToPx() }).coerceAtLeast(8),
                            y = (midY - with(density) { 30.dp.roundToPx() }).coerceAtLeast(8)
                        )
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 3.dp, bottom = 3.dp)
                    ) {
                        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(ArCoral.copy(alpha = 0.25f))
                                .clickable { renderer.deleteSegment(seg.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, "Удалить", tint = ArCoral, modifier = Modifier.size(13.dp))
                        }
                    }
                }
            }

            // Live rubber-band length pill above the active line
            val liveStart = hud.pendingStart2d
            val liveHit = hud.currentHit2d
            val liveM = hud.liveMeters
            if (liveStart != null && liveHit != null && liveM != null) {
                val midX = ((liveStart.x + liveHit.x) / 2f).roundToInt()
                val midY = ((liveStart.y + liveHit.y) / 2f).roundToInt()
                Surface(
                    color = Color(0xE6141B29),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, ArGold),
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (midX - with(density) { 42.dp.roundToPx() }).coerceAtLeast(8),
                            y = (midY - with(density) { 36.dp.roundToPx() }).coerceAtLeast(8)
                        )
                    }
                ) {
                    Text(
                        formatMeters(liveM),
                        color = ArGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Top status pill
            Surface(
                color = Color(0xCC0C121C),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)
            ) {
                Text(
                    text = hud.errorText ?: hud.statusText,
                    color = if (hud.errorText != null) ArCoral else if (hud.hasPlaneHit) ArGreen else Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Bottom control panel
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    enabled = hud.hasPlaneHit,
                    onClick = {
                        if (!hasPending) {
                            if (renderer.placePointA()) hasPending = true
                        } else {
                            if (renderer.placePointB()) hasPending = false
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(
                        if (!hasPending) "● Поставить точку A" else "● Поставить точку B",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
                if (hasPending) {
                    OutlinedButton(
                        onClick = {
                            renderer.cancelPointA()
                            hasPending = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) { Text("Отмена A", color = ArCoral, fontSize = 12.sp) }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    enabled = segCount > 0,
                    onClick = {
                        val summary = hud.savedSegments.joinToString(" · ") { formatMeters(it.meters) }
                        onSave("3D AR-рулетка ($segCount зам.): $summary")
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) { Text("Сохранить ($segCount)", color = ArCyan, fontSize = 12.sp) }
                OutlinedButton(
                    enabled = segCount > 0 || hasPending,
                    onClick = {
                        renderer.clearAll()
                        hasPending = false
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Очистить", color = ArMuted, fontSize = 12.sp) }
                OutlinedButton(
                    onClick = { useFallback = true },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Угол", color = ArGold, fontSize = 12.sp) }
            }
        }
    }
}

private fun formatMeters(meters: Float): String =
    if (meters < 1.0f) "${(meters * 100f).roundToInt()} см"
    else "%.2f м".format(meters)

private fun distance3d(a: Pose, b: Pose): Float {
    val dx = a.tx() - b.tx()
    val dy = a.ty() - b.ty()
    val dz = a.tz() - b.tz()
    return sqrt(dx * dx + dy * dy + dz * dz)
}

/**
 * Minimal OpenGL ES 2.0 camera-background renderer wired to ARCore Session.
 * Handles 3D plane hit-testing, anchor lifecycle, and 3D->2D projection for Compose overlay.
 */
private class ArRulerRenderer(private val context: android.content.Context) : GLSurfaceView.Renderer {
    @Volatile var onHudUpdate: (ArHudState) -> Unit = {}

    private var session: Session? = null
    private var textureId = -1
    private var program = 0
    private var posAttr = 0
    private var texAttr = 0
    private var viewW = 1
    private var viewH = 1
    private val shouldPlaceA = AtomicBoolean(false)
    private val shouldPlaceB = AtomicBoolean(false)
    private val shouldCancelA = AtomicBoolean(false)
    private val shouldClear = AtomicBoolean(false)
    private val segmentsToDelete = CopyOnWriteArrayList<Long>()

    private var pendingAnchor: Anchor? = null
    private val savedSegments = mutableListOf<ArSegment>()
    private var nextId = 1L

    private val quadCoords: FloatBuffer = createFloatBuffer(
        floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f)
    )
    private val quadTexCoords: FloatBuffer = createFloatBuffer(
        floatArrayOf(0f, 1f, 1f, 1f, 0f, 0f, 1f, 0f)
    )
    private val transformedTexCoords: FloatBuffer = createFloatBuffer(FloatArray(8))

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val worldVec = FloatArray(4)
    private val clipVec = FloatArray(4)

    fun resume() {
        if (session == null) {
            try {
                val s = Session(context)
                val cfg = Config(s).apply {
                    planeFindingMode = Config.PlaneFindingMode.HORIZONTAL_AND_VERTICAL
                    focusMode = Config.FocusMode.AUTO
                    updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE
                }
                s.configure(cfg)
                session = s
            } catch (e: Exception) {
                onHudUpdate(ArHudState(errorText = "ARCore ошибка: ${e.message}"))
            }
        }
        try {
            session?.resume()
        } catch (_: Exception) {
        }
    }

    fun pause() {
        try {
            session?.pause()
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            pendingAnchor?.detach()
            pendingAnchor = null
            savedSegments.forEach {
                it.startAnchor.detach()
                it.endAnchor.detach()
            }
            savedSegments.clear()
            session?.close()
            session = null
        } catch (_: Exception) {
        }
    }

    fun placePointA(): Boolean {
        shouldPlaceA.set(true)
        return true
    }

    fun placePointB(): Boolean {
        shouldPlaceB.set(true)
        return true
    }

    fun cancelPointA() {
        shouldCancelA.set(true)
    }

    fun clearAll() {
        shouldClear.set(true)
    }

    fun deleteSegment(id: Long) {
        segmentsToDelete.add(id)
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)
        textureId = textures[0]
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, textureId)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)

        val vs = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }
        posAttr = GLES20.glGetAttribLocation(program, "a_Position")
        texAttr = GLES20.glGetAttribLocation(program, "a_TexCoord")
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewW = width.coerceAtLeast(1)
        viewH = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewW, viewH)
        val wm = context.getSystemService(WindowManager::class.java)
        @Suppress("DEPRECATION")
        val rot = wm?.defaultDisplay?.rotation ?: Surface.ROTATION_0
        session?.setDisplayGeometry(rot, viewW, viewH)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        val s = session ?: return
        try {
            s.setCameraTextureName(textureId)
            val frame = s.update()
            val camera = frame.camera

            // Render camera background
            frame.transformDisplayUvCoords(quadTexCoords, transformedTexCoords)
            GLES20.glDisable(GLES20.GL_DEPTH_TEST)
            GLES20.glUseProgram(program)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, textureId)
            GLES20.glEnableVertexAttribArray(posAttr)
            GLES20.glVertexAttribPointer(posAttr, 2, GLES20.GL_FLOAT, false, 0, quadCoords)
            GLES20.glEnableVertexAttribArray(texAttr)
            GLES20.glVertexAttribPointer(texAttr, 2, GLES20.GL_FLOAT, false, 0, transformedTexCoords)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
            GLES20.glDisableVertexAttribArray(posAttr)
            GLES20.glDisableVertexAttribArray(texAttr)

            // Pending queue operations
            if (shouldClear.compareAndSet(true, false)) {
                pendingAnchor?.detach()
                pendingAnchor = null
                savedSegments.forEach {
                    it.startAnchor.detach()
                    it.endAnchor.detach()
                }
                savedSegments.clear()
            }
            if (shouldCancelA.compareAndSet(true, false)) {
                pendingAnchor?.detach()
                pendingAnchor = null
            }
            if (segmentsToDelete.isNotEmpty()) {
                val toDel = segmentsToDelete.toSet()
                segmentsToDelete.clear()
                val it = savedSegments.iterator()
                while (it.hasNext()) {
                    val seg = it.next()
                    if (seg.id in toDel) {
                        seg.startAnchor.detach()
                        seg.endAnchor.detach()
                        it.remove()
                    }
                }
            }

            if (camera.trackingState != TrackingState.TRACKING) {
                onHudUpdate(
                    ArHudState(
                        trackingReady = false,
                        hasPlaneHit = false,
                        statusText = "Медленно поводи камерой для сканирования плоскости…"
                    )
                )
                return
            }

            camera.getProjectionMatrix(projMatrix, 0, 0.05f, 50f)
            camera.getViewMatrix(viewMatrix, 0)
            Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

            val hits = frame.hitTest(viewW / 2f, viewH / 2f)
            val bestHit = hits.firstOrNull { hit ->
                val tr = hit.trackable
                (tr is Plane && tr.isPoseInPolygon(hit.hitPose)) ||
                    (tr is Point && tr.orientationMode == Point.OrientationMode.ESTIMATED_SURFACE_NORMAL)
            }

            if (shouldPlaceA.compareAndSet(true, false) && bestHit != null) {
                pendingAnchor?.detach()
                pendingAnchor = bestHit.createAnchor()
            }
            if (shouldPlaceB.compareAndSet(true, false) && bestHit != null) {
                val startA = pendingAnchor
                if (startA != null) {
                    val endB = bestHit.createAnchor()
                    savedSegments.add(ArSegment(nextId++, startA, endB))
                    pendingAnchor = null
                }
            }

            val projectedSaved = savedSegments.mapNotNull { seg ->
                if (seg.startAnchor.trackingState != TrackingState.TRACKING ||
                    seg.endAnchor.trackingState != TrackingState.TRACKING
                ) return@mapNotNull null
                val pA = seg.startAnchor.pose
                val pB = seg.endAnchor.pose
                val sA = projectToScreen(pA) ?: return@mapNotNull null
                val sB = projectToScreen(pB) ?: return@mapNotNull null
                ProjectedSegment(seg.id, sA, sB, distance3d(pA, pB))
            }

            val pending = pendingAnchor
            val pending2d = if (pending != null && pending.trackingState == TrackingState.TRACKING) {
                projectToScreen(pending.pose)
            } else null
            val current2d = bestHit?.let { projectToScreen(it.hitPose) }
            val liveM = if (pending != null && bestHit != null && pending.trackingState == TrackingState.TRACKING) {
                distance3d(pending.pose, bestHit.hitPose)
            } else null

            val status = when {
                bestHit == null -> "Наведи на пол, стол или стену — ждём захват плоскости"
                pending != null -> "Двигай камеру к точке B и нажми «Поставить точку B»"
                else -> "Плоскость найдена! Нажми «Поставить точку A»"
            }

            onHudUpdate(
                ArHudState(
                    hasPlaneHit = bestHit != null,
                    trackingReady = true,
                    statusText = status,
                    pendingStart2d = pending2d,
                    currentHit2d = current2d,
                    liveMeters = liveM,
                    savedSegments = projectedSaved
                )
            )
        } catch (_: Exception) {
        }
    }

    private fun projectToScreen(pose: Pose): PointF? {
        worldVec[0] = pose.tx()
        worldVec[1] = pose.ty()
        worldVec[2] = pose.tz()
        worldVec[3] = 1f
        Matrix.multiplyMV(clipVec, 0, vpMatrix, 0, worldVec, 0)
        val w = clipVec[3]
        if (w <= 0.05f) return null
        val ndcX = clipVec[0] / w
        val ndcY = clipVec[1] / w
        val sx = (ndcX * 0.5f + 0.5f) * viewW
        val sy = (1f - (ndcY * 0.5f + 0.5f)) * viewH
        return PointF(sx, sy)
    }

    private fun compileShader(type: Int, code: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, code)
        GLES20.glCompileShader(shader)
        return shader
    }

    private fun createFloatBuffer(data: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(data.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply { put(data); position(0) }

    companion object {
        private const val VERTEX_SHADER =
            "attribute vec4 a_Position;\n" +
            "attribute vec2 a_TexCoord;\n" +
            "varying vec2 v_TexCoord;\n" +
            "void main() {\n" +
            "  gl_Position = a_Position;\n" +
            "  v_TexCoord = a_TexCoord;\n" +
            "}\n"

        private const val FRAGMENT_SHADER =
            "#extension GL_OES_EGL_image_external : require\n" +
            "precision mediump float;\n" +
            "varying vec2 v_TexCoord;\n" +
            "uniform samplerExternalOES sTexture;\n" +
            "void main() {\n" +
            "  gl_FragColor = texture2D(sTexture, v_TexCoord);\n" +
            "}\n"
    }
}
