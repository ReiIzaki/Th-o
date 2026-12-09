package com.example.render3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.model.BodyType
import com.example.model.GarmentItem
import com.example.model.GarmentSlot
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs

/**
 * Hardware-accelerated OpenGL ES 2.0 3D Fashion Mannequin Renderer
 * with studio spotlight backdrop, 3-point lighting, specular highlights,
 * inertia rotation, and active garment slot selection glow.
 */
class MannequinRenderer : GLSurfaceView.Renderer {

    private var program = 0
    private var bgProgram = 0
    private var bgBuffer: FloatBuffer? = null
    private var vertexBuffer: FloatBuffer? = null
    private var indexBuffer: ShortBuffer? = null
    private var indexCount = 0

    @Volatile
    private var pendingMesh: MeshData? = null

    @Volatile
    var yawDeg: Float = 20f
    @Volatile
    var pitchDeg: Float = 8f
    @Volatile
    var zoom: Float = 1.0f
    @Volatile
    var autoRotate: Boolean = true
    @Volatile
    var yawVelocity: Float = 0f
    @Volatile
    var highlightedSlotTag: Float = -1f
    @Volatile
    var isDarkTheme: Boolean = false

    private val modelMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val projMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val mvMatrix = FloatArray(16)

    private var aspectRatio = 1f
    private var startTimeNs = System.nanoTime()

    private val lock = Any()
    private var currentBodyType: BodyType? = null
    private var currentOutfitSignature: String? = null

    fun updateScene(bodyType: BodyType, outfit: Map<GarmentSlot, GarmentItem>) {
        val sig = buildString {
            append(bodyType.name)
            for (slot in GarmentSlot.entries) {
                append('|').append(slot.name).append(':').append(outfit[slot]?.id ?: "none")
            }
        }
        synchronized(lock) {
            if (sig == currentOutfitSignature && bodyType == currentBodyType) return
            currentBodyType = bodyType
            currentOutfitSignature = sig
        }
        val mesh = MannequinMeshFactory.buildMannequinScene(bodyType, outfit)
        pendingMesh = mesh
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.98f, 0.96f, 0.92f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        val vs = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }

        val bgVs = compileShader(GLES20.GL_VERTEX_SHADER, BG_VERTEX_SHADER)
        val bgFs = compileShader(GLES20.GL_FRAGMENT_SHADER, BG_FRAGMENT_SHADER)
        bgProgram = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, bgVs)
            GLES20.glAttachShader(it, bgFs)
            GLES20.glLinkProgram(it)
        }

        val quad = floatArrayOf(
            -1f, -1f,
             1f, -1f,
            -1f,  1f,
             1f,  1f
        )
        bgBuffer = ByteBuffer.allocateDirect(quad.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(quad)
                position(0)
            }

        startTimeNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        aspectRatio = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMatrix, 0, 34f, aspectRatio, 0.3f, 20f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Draw studio radial spotlight backdrop first with depth writes disabled
        drawStudioBackdrop()

        pendingMesh?.let { mesh ->
            uploadMesh(mesh)
            pendingMesh = null
        }

        if (indexCount == 0 || program == 0) return

        if (abs(yawVelocity) > 0.02f) {
            yawDeg = (yawDeg + yawVelocity) % 360f
            yawVelocity *= 0.92f
        } else if (autoRotate) {
            yawDeg = (yawDeg + 0.32f) % 360f
        }

        val elapsedSec = (System.nanoTime() - startTimeNs) / 1_000_000_000f

        val dist = 3.15f / zoom.coerceIn(0.6f, 2.0f)
        val pitchRad = Math.toRadians(pitchDeg.toDouble())
        val camY = 0.86f + (dist * kotlin.math.sin(pitchRad)).toFloat()
        val camZ = (dist * kotlin.math.cos(pitchRad)).toFloat()

        Matrix.setLookAtM(
            viewMatrix, 0,
            0.08f, camY, camZ,
            0.08f, 0.84f, 0f,
            0f, 1f, 0f
        )

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)

        Matrix.multiplyMM(mvMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, mvMatrix, 0)

        GLES20.glUseProgram(program)

        val uMvp = GLES20.glGetUniformLocation(program, "uMvpMatrix")
        val uModel = GLES20.glGetUniformLocation(program, "uModelMatrix")
        val uCamPos = GLES20.glGetUniformLocation(program, "uCameraPos")
        val uHighlightSlot = GLES20.glGetUniformLocation(program, "uHighlightSlot")
        val uPulse = GLES20.glGetUniformLocation(program, "uPulse")

        GLES20.glUniformMatrix4fv(uMvp, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModel, 1, false, modelMatrix, 0)
        GLES20.glUniform3f(uCamPos, 0f, camY, camZ)
        GLES20.glUniform1f(uHighlightSlot, highlightedSlotTag)
        val pulse = 0.5f + 0.5f * kotlin.math.sin(elapsedSec * 4.5f)
        GLES20.glUniform1f(uPulse, pulse)

        val vb = vertexBuffer ?: return
        val ib = indexBuffer ?: return
        val strideBytes = MeshBuilder.FLOATS_PER_VERTEX * 4

        val aPos = GLES20.glGetAttribLocation(program, "aPosition")
        val aNormal = GLES20.glGetAttribLocation(program, "aNormal")
        val aColor = GLES20.glGetAttribLocation(program, "aColor")
        val aUv = GLES20.glGetAttribLocation(program, "aUv")
        val aSlot = GLES20.glGetAttribLocation(program, "aSlotTag")

        vb.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, strideBytes, vb)

        vb.position(3)
        GLES20.glEnableVertexAttribArray(aNormal)
        GLES20.glVertexAttribPointer(aNormal, 3, GLES20.GL_FLOAT, false, strideBytes, vb)

        vb.position(6)
        GLES20.glEnableVertexAttribArray(aColor)
        GLES20.glVertexAttribPointer(aColor, 3, GLES20.GL_FLOAT, false, strideBytes, vb)

        vb.position(9)
        GLES20.glEnableVertexAttribArray(aUv)
        GLES20.glVertexAttribPointer(aUv, 2, GLES20.GL_FLOAT, false, strideBytes, vb)

        vb.position(11)
        GLES20.glEnableVertexAttribArray(aSlot)
        GLES20.glVertexAttribPointer(aSlot, 1, GLES20.GL_FLOAT, false, strideBytes, vb)

        ib.position(0)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, ib)

        GLES20.glDisableVertexAttribArray(aPos)
        GLES20.glDisableVertexAttribArray(aNormal)
        GLES20.glDisableVertexAttribArray(aColor)
        GLES20.glDisableVertexAttribArray(aUv)
        GLES20.glDisableVertexAttribArray(aSlot)
    }

    private fun drawStudioBackdrop() {
        val buf = bgBuffer ?: return
        if (bgProgram == 0) return

        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(false)
        GLES20.glUseProgram(bgProgram)

        val uDark = GLES20.glGetUniformLocation(bgProgram, "uIsDark")
        GLES20.glUniform1f(uDark, if (isDarkTheme) 1f else 0f)

        val aPos = GLES20.glGetAttribLocation(bgProgram, "aPos")
        buf.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glVertexAttribPointer(aPos, 2, GLES20.GL_FLOAT, false, 8, buf)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GLES20.glDisableVertexAttribArray(aPos)

        GLES20.glDepthMask(true)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
    }

    private fun uploadMesh(mesh: MeshData) {
        val vBuf = ByteBuffer.allocateDirect(mesh.vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(mesh.vertices)
                position(0)
            }
        val iBuf = ByteBuffer.allocateDirect(mesh.indices.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .apply {
                put(mesh.indices)
                position(0)
            }
        vertexBuffer = vBuf
        indexBuffer = iBuf
        indexCount = mesh.indices.size
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }

    companion object {
        private const val BG_VERTEX_SHADER = """
            attribute vec2 aPos;
            varying vec2 vScreenUv;
            void main() {
                vScreenUv = aPos * 0.5 + 0.5;
                gl_Position = vec4(aPos, 0.999, 1.0);
            }
        """

        private const val BG_FRAGMENT_SHADER = """
            precision mediump float;
            uniform float uIsDark;
            varying vec2 vScreenUv;

            void main() {
                vec2 center = vec2(0.44, 0.54);
                float d = distance(vScreenUv, center);
                float glow = clamp(1.0 - d * 1.30, 0.0, 1.0);
                glow = glow * glow;

                // Bright warm cream spotlight -> soft beige studio edge
                vec3 creamInner = vec3(0.996, 0.986, 0.962);
                vec3 beigeOuter = vec3(0.948, 0.916, 0.862);
                vec3 col = mix(beigeOuter, creamInner, glow);

                gl_FragColor = vec4(col, 1.0);
            }
        """

        private const val VERTEX_SHADER = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            attribute vec3 aColor;
            attribute vec2 aUv;
            attribute float aSlotTag;

            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;
            varying vec3 vColor;
            varying vec2 vUv;
            varying float vSlotTag;

            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                vWorldPos = worldPos.xyz;
                vWorldNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz);
                vColor = aColor;
                vUv = aUv;
                vSlotTag = aSlotTag;
                gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uCameraPos;
            uniform float uHighlightSlot;
            uniform float uPulse;

            varying vec3 vWorldPos;
            varying vec3 vWorldNormal;
            varying vec3 vColor;
            varying vec2 vUv;
            varying float vSlotTag;

            void main() {
                vec3 N = normalize(vWorldNormal);
                vec3 V = normalize(uCameraPos - vWorldPos);

                vec3 keyDir = normalize(vec3(0.7, 1.1, 1.0));
                vec3 fillDir = normalize(vec3(-0.9, 0.4, 0.6));
                vec3 rimDir = normalize(vec3(0.0, 0.7, -1.0));

                float diffKey = max(dot(N, keyDir), 0.0);
                float diffFill = max(dot(N, fillDir), 0.0);
                float diffRim = max(dot(N, rimDir), 0.0);

                vec3 H = normalize(keyDir + V);
                float specPower = (vSlotTag > 3.5 || vSlotTag < 0.5) ? 36.0 : 14.0;
                float specStrength = (vSlotTag > 3.5 || vSlotTag < 0.5) ? 0.28 : 0.10;
                float spec = pow(max(dot(N, H), 0.0), specPower) * specStrength;

                float fresnel = pow(1.0 - max(dot(N, V), 0.0), 3.0) * 0.16;
                float isSkin = (vSlotTag < 0.5) ? 1.0 : 0.0;
                float weave = (1.0 - isSkin) * sin(vUv.x * 90.0) * sin(vUv.y * 90.0) * 0.016;

                vec3 baseColor = vColor + vec3(weave);
                vec3 lit = baseColor * (0.35 + diffKey * 0.64 + diffFill * 0.22 + diffRim * 0.24)
                         + vec3(1.0, 0.96, 0.90) * spec
                         + vec3(0.98, 0.95, 0.90) * fresnel;

                if (uHighlightSlot > 0.5 && abs(vSlotTag - uHighlightSlot) < 0.25) {
                    float rimHighlight = pow(1.0 - max(dot(N, V), 0.0), 2.0);
                    lit += vec3(0.85, 0.62, 0.32) * (0.14 + 0.18 * uPulse + rimHighlight * 0.22);
                }

                gl_FragColor = vec4(clamp(lit, 0.0, 1.0), 1.0);
            }
        """
    }
}
