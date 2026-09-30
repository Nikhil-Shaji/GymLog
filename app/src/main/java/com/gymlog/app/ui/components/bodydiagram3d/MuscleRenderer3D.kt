package com.gymlog.app.ui.components.bodydiagram3d

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.SystemClock
import com.gymlog.app.domain.model.MuscleRegion
import java.nio.Buffer
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

enum class MuscleRole {
    PRIMARY,
    SECONDARY
}

class MuscleRenderer3D(
    private val context: Context,
    private val onFpsUpdate: ((Float) -> Unit)? = null
) : GLSurfaceView.Renderer {

    var rotationX: Float = 0f
    var rotationY: Float = 0f
    var cameraDistance: Float = 2.60f
    var panY: Float = 0.0f

    var selectedRegion: MuscleRegion? = null
        set(value) {
            field = value
            updateColors()
        }

    var highlightedRegions: Map<MuscleRegion, MuscleRole> = emptyMap()
        set(value) {
            field = value
            updateColors()
        }

    // STAGE 3: Dynamic per-exercise highlighting & soft glow shader
    private var baseBodyMesh: SingleBodyMesh? = null
    private var colorBuffer: FloatBuffer? = null
    private var program: Int = 0

    // Matrix storage
    private val mvpMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvMatrix = FloatArray(16)

    // Shader attribute and uniform locations
    private var aPositionLoc = 0
    private var aNormalLoc = 0
    private var aColorLoc = 0
    private var uMvpMatrixLoc = 0
    private var uMvMatrixLoc = 0
    private var uKeyLightDirLoc = 0
    private var uFillLightDirLoc = 0

    // FPS measurement
    private var frameCount = 0
    private var lastFpsTimestamp = 0L

    companion object {
        val ID_TO_REGION = mapOf(
            1 to MuscleRegion.CHEST,
            2 to MuscleRegion.FRONT_DELTS,
            3 to MuscleRegion.SIDE_DELTS,
            4 to MuscleRegion.REAR_DELTS,
            5 to MuscleRegion.BICEPS,
            6 to MuscleRegion.TRICEPS,
            7 to MuscleRegion.FOREARMS,
            8 to MuscleRegion.ABS,
            9 to MuscleRegion.OBLIQUES,
            10 to MuscleRegion.LATS,
            11 to MuscleRegion.TRAPS,
            12 to MuscleRegion.LOWER_BACK,
            13 to MuscleRegion.GLUTES,
            14 to MuscleRegion.QUADS,
            15 to MuscleRegion.HAMSTRINGS,
            16 to MuscleRegion.CALVES,
            17 to MuscleRegion.ADDUCTORS
        )

        // Palette matching 2D map: Vibrant Green (#30D158), Amber (#FF9F0A), Neutral Slate (#7A808A)
        val PRIMARY_COLOR = floatArrayOf(0.188f, 0.820f, 0.345f)
        val SECONDARY_COLOR = floatArrayOf(1.000f, 0.624f, 0.039f)
        val NEUTRAL_BODY_COLOR = floatArrayOf(0.480f, 0.500f, 0.540f)
        val NEUTRAL_EXTREMITY_COLOR = floatArrayOf(0.240f, 0.250f, 0.280f)
    }

    private fun updateColors() {
        val mesh = baseBodyMesh ?: return
        val vCount = mesh.vertexBuffer.capacity() / 3
        var cb = colorBuffer
        if (cb == null || cb.capacity() < vCount * 4) {
            cb = ByteBuffer.allocateDirect(vCount * 4 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
            colorBuffer = cb
        }
        cb.clear()

        for (i in 0 until vCount) {
            val rId = if (i < mesh.regionIds.size) mesh.regionIds[i].toInt() and 0xFF else 0
            val region = ID_TO_REGION[rId]

            val role = if (region != null && region == selectedRegion) {
                MuscleRole.PRIMARY
            } else if (region != null) {
                highlightedRegions[region]
            } else {
                null
            }

            when (role) {
                MuscleRole.PRIMARY -> {
                    // Vibrant Green (#30D158) with highlight strength 1.0
                    cb.put(PRIMARY_COLOR[0]).put(PRIMARY_COLOR[1]).put(PRIMARY_COLOR[2]).put(1.0f)
                }
                MuscleRole.SECONDARY -> {
                    // Amber (#FF9F0A) with highlight strength 0.65
                    cb.put(SECONDARY_COLOR[0]).put(SECONDARY_COLOR[1]).put(SECONDARY_COLOR[2]).put(0.65f)
                }
                null -> {
                    // Neutral unhighlighted (highlight strength 0.0)
                    if (rId == 0) {
                        cb.put(NEUTRAL_EXTREMITY_COLOR[0]).put(NEUTRAL_EXTREMITY_COLOR[1]).put(NEUTRAL_EXTREMITY_COLOR[2]).put(0.0f)
                    } else {
                        cb.put(NEUTRAL_BODY_COLOR[0]).put(NEUTRAL_BODY_COLOR[1]).put(NEUTRAL_BODY_COLOR[2]).put(0.0f)
                    }
                }
            }
        }
        cb.position(0)
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // Dark background matching app dark theme (#121212)
        GLES20.glClearColor(0.07f, 0.07f, 0.07f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)
        GLES20.glDisable(GLES20.GL_CULL_FACE)

        initShaders()

        // Load the single continuous CC0 humanoid base mesh and region mapping
        try {
            baseBodyMesh = GlbMuscleModelLoader.loadBaseBodyMesh(context)
            updateColors()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        lastFpsTimestamp = SystemClock.elapsedRealtime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        // 45 degrees FOV perspective
        Matrix.perspectiveM(projectionMatrix, 0, 45f, aspect, 0.1f, 10f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val mesh = baseBodyMesh ?: return
        if (program == 0) return

        // Set camera position (framing full figure head-to-toe with panY = 0.0f)
        Matrix.setLookAtM(
            viewMatrix, 0,
            0f, panY, cameraDistance,
            0f, panY, 0f,
            0f, 1f, 0f
        )

        // Set model transform with user rotation
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, rotationX, 1f, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, rotationY, 0f, 1f, 0f)

        // ModelView matrix
        Matrix.multiplyMM(mvMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        // ModelViewProjection matrix
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, mvMatrix, 0)

        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(uMvpMatrixLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvMatrixLoc, 1, false, mvMatrix, 0)

        // 3-Point Studio Lighting vectors in eye space (normalized)
        GLES20.glUniform3f(uKeyLightDirLoc, 0.368f, 0.613f, 0.700f)
        GLES20.glUniform3f(uFillLightDirLoc, -0.743f, -0.297f, 0.594f)

        // Position attribute
        mesh.vertexBuffer.position(0)
        GLES20.glEnableVertexAttribArray(aPositionLoc)
        GLES20.glVertexAttribPointer(aPositionLoc, 3, GLES20.GL_FLOAT, false, 0, mesh.vertexBuffer)

        // Normal attribute
        if (mesh.normalBuffer != null && aNormalLoc >= 0) {
            mesh.normalBuffer.position(0)
            GLES20.glEnableVertexAttribArray(aNormalLoc)
            GLES20.glVertexAttribPointer(aNormalLoc, 3, GLES20.GL_FLOAT, false, 0, mesh.normalBuffer)
        }

        // Color attribute (Dynamic highlighting with glow weight in alpha)
        val cb = colorBuffer
        if (cb != null && aColorLoc >= 0) {
            cb.position(0)
            GLES20.glEnableVertexAttribArray(aColorLoc)
            GLES20.glVertexAttribPointer(aColorLoc, 4, GLES20.GL_FLOAT, false, 0, cb)
        }

        // Draw single continuous mesh (1 draw call)
        mesh.indexBuffer.position(0)
        val indexType = if (mesh.isIndexInt) GLES20.GL_UNSIGNED_INT else GLES20.GL_UNSIGNED_SHORT
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, mesh.indexCount, indexType, mesh.indexBuffer)

        GLES20.glDisableVertexAttribArray(aPositionLoc)
        if (aNormalLoc >= 0) GLES20.glDisableVertexAttribArray(aNormalLoc)
        if (aColorLoc >= 0) GLES20.glDisableVertexAttribArray(aColorLoc)

        // Update FPS counter
        frameCount++
        val now = SystemClock.elapsedRealtime()
        val delta = now - lastFpsTimestamp
        if (delta >= 1000) {
            val fps = (frameCount * 1000f) / delta
            frameCount = 0
            lastFpsTimestamp = now
            onFpsUpdate?.invoke(fps)
        }
    }

    private fun initShaders() {
        val vertexShaderCode = """
            uniform mat4 u_MVPMatrix;
            uniform mat4 u_MVMatrix;
            attribute vec4 a_Position;
            attribute vec3 a_Normal;
            attribute vec4 a_Color;
            varying vec3 v_Normal;
            varying vec3 v_Position;
            varying vec4 v_Color;
            
            void main() {
                v_Position = vec3(u_MVMatrix * a_Position);
                v_Normal = normalize(vec3(u_MVMatrix * vec4(a_Normal, 0.0)));
                v_Color = a_Color;
                gl_Position = u_MVPMatrix * a_Position;
            }
        """.trimIndent()

        val fragmentShaderCode = """
            precision mediump float;
            uniform vec3 u_KeyLightDir;
            uniform vec3 u_FillLightDir;
            varying vec3 v_Normal;
            varying vec3 v_Position;
            varying vec4 v_Color;
            
            void main() {
                vec3 normal = normalize(v_Normal);
                if (!gl_FrontFacing) {
                    normal = -normal;
                }
                
                vec3 viewDir = normalize(-v_Position);
                
                // 1. Key Light (upper-right-front)
                float keyDiff = max(dot(normal, u_KeyLightDir), 0.0);
                vec3 keyReflect = reflect(-u_KeyLightDir, normal);
                float keySpec = pow(max(dot(viewDir, keyReflect), 0.0), 20.0);
                
                // 2. Fill Light (lower-left-front)
                float fillDiff = max(dot(normal, u_FillLightDir), 0.0);
                
                // 3. Hemisphere Ambient
                float hemi = 0.5 + 0.5 * normal.y;
                vec3 ambient = (0.26 + 0.14 * hemi) * v_Color.rgb;
                
                // 4. Diffuse
                vec3 diffuse = (keyDiff * 0.60 + fillDiff * 0.22) * v_Color.rgb;
                
                // 5. Specular
                vec3 specular = (keySpec * 0.15) * vec3(1.0);
                
                // 6. Highlighted Glow & Rim Lighting (Fresnel term on highlighted regions only)
                float highlight = v_Color.a; // 1.0 for PRIMARY, 0.65 for SECONDARY, 0.0 for neutral
                float NdotV = max(dot(normal, viewDir), 0.0);
                float fresnel = pow(1.0 - NdotV, 2.5);
                
                // Glow: vibrant colored rim glow for active muscles, subtle neutral rim for unhighlighted body
                vec3 rimGlow = v_Color.rgb * fresnel * (0.85 * highlight + 0.12 * (1.0 - highlight));
                
                // Emissive core luminance for highlighted muscles to pop clearly against dark background
                vec3 emissive = v_Color.rgb * (0.30 * highlight);
                
                vec3 finalColor = ambient + diffuse + specular + rimGlow + emissive;
                gl_FragColor = vec4(finalColor, 1.0);
            }
        """.trimIndent()

        val vs = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fs = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)

        program = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }

        aPositionLoc = GLES20.glGetAttribLocation(program, "a_Position")
        aNormalLoc = GLES20.glGetAttribLocation(program, "a_Normal")
        aColorLoc = GLES20.glGetAttribLocation(program, "a_Color")
        uMvpMatrixLoc = GLES20.glGetUniformLocation(program, "u_MVPMatrix")
        uMvMatrixLoc = GLES20.glGetUniformLocation(program, "u_MVMatrix")
        uKeyLightDirLoc = GLES20.glGetUniformLocation(program, "u_KeyLightDir")
        uFillLightDirLoc = GLES20.glGetUniformLocation(program, "u_FillLightDir")
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, shaderCode)
            GLES20.glCompileShader(shader)
        }
    }
}
