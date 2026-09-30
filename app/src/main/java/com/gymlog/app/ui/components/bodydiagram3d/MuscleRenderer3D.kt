package com.gymlog.app.ui.components.bodydiagram3d

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.SystemClock
import com.gymlog.app.domain.model.MuscleRegion
import java.nio.Buffer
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
    var highlightedRegions: Map<MuscleRegion, MuscleRole> = emptyMap()

    // STAGE 1: Single continuous humanoid base mesh (watertight, smooth mannequin)
    private var baseBodyMesh: SingleBodyMesh? = null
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
    private var uMvpMatrixLoc = 0
    private var uMvMatrixLoc = 0
    private var uColorLoc = 0
    private var uKeyLightDirLoc = 0
    private var uFillLightDirLoc = 0

    // FPS measurement
    private var frameCount = 0
    private var lastFpsTimestamp = 0L

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // Dark background matching app dark theme (#121212)
        GLES20.glClearColor(0.07f, 0.07f, 0.07f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)
        GLES20.glDisable(GLES20.GL_CULL_FACE)

        initShaders()

        // Load the single continuous CC0 humanoid base mesh
        try {
            baseBodyMesh = GlbMuscleModelLoader.loadBaseBodyMesh(context)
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

        // STAGE 1: Render unshaded/unhighlighted smooth mannequin base mesh in clean slate tone
        GLES20.glUniform4f(uColorLoc, 0.48f, 0.50f, 0.54f, 1.0f)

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

        // Draw single continuous mesh
        mesh.indexBuffer.position(0)
        val indexType = if (mesh.isIndexInt) GLES20.GL_UNSIGNED_INT else GLES20.GL_UNSIGNED_SHORT
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, mesh.indexCount, indexType, mesh.indexBuffer)

        GLES20.glDisableVertexAttribArray(aPositionLoc)
        if (aNormalLoc >= 0) GLES20.glDisableVertexAttribArray(aNormalLoc)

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
            varying vec3 v_Normal;
            varying vec3 v_Position;
            
            void main() {
                v_Position = vec3(u_MVMatrix * a_Position);
                v_Normal = normalize(vec3(u_MVMatrix * vec4(a_Normal, 0.0)));
                gl_Position = u_MVPMatrix * a_Position;
            }
        """.trimIndent()

        val fragmentShaderCode = """
            precision mediump float;
            uniform vec4 u_Color;
            uniform vec3 u_KeyLightDir;
            uniform vec3 u_FillLightDir;
            varying vec3 v_Normal;
            varying vec3 v_Position;
            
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
                vec3 ambient = (0.24 + 0.16 * hemi) * u_Color.rgb;
                
                // 4. Fresnel Rim Lighting
                float NdotV = max(dot(normal, viewDir), 0.0);
                float fresnel = pow(1.0 - NdotV, 2.5);
                vec3 rim = fresnel * 0.22 * vec3(0.85, 0.90, 1.0);
                
                vec3 diffuse = (keyDiff * 0.60 + fillDiff * 0.22) * u_Color.rgb;
                vec3 specular = (keySpec * 0.20) * vec3(1.0);
                
                vec3 finalColor = ambient + diffuse + specular + rim;
                gl_FragColor = vec4(finalColor, u_Color.a);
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
        uMvpMatrixLoc = GLES20.glGetUniformLocation(program, "u_MVPMatrix")
        uMvMatrixLoc = GLES20.glGetUniformLocation(program, "u_MVMatrix")
        uColorLoc = GLES20.glGetUniformLocation(program, "u_Color")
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
