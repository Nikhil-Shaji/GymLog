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
    var cameraDistance: Float = 2.6f
    var panY: Float = 0f

    var selectedRegion: MuscleRegion? = null
    var highlightedRegions: Map<MuscleRegion, MuscleRole> = emptyMap()

    private var meshes: List<MuscleMesh> = emptyList()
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
    private var uLightPosLoc = 0

    // FPS measurement
    private var frameCount = 0
    private var lastFpsTimestamp = 0L

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // Deep background matching app dark mode (#121212)
        GLES20.glClearColor(0.07f, 0.07f, 0.07f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        initShaders()

        // Load 3D model meshes
        try {
            meshes = GlbMuscleModelLoader.loadModel(context)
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

        if (program == 0 || meshes.isEmpty()) return

        // Set camera position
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

        // Light position in eye/camera space (slightly upper-right-front)
        GLES20.glUniform3f(uLightPosLoc, 1.0f, 2.0f, 3.0f)

        // Render each of the 17 muscle regions
        for (mesh in meshes) {
            val color = resolveMuscleColor(mesh.region)
            GLES20.glUniform4f(uColorLoc, color[0], color[1], color[2], color[3])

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

            // Draw elements
            mesh.indexBuffer.position(0)
            val indexType = if (mesh.isIndexInt) GLES20.GL_UNSIGNED_INT else GLES20.GL_UNSIGNED_SHORT
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, mesh.indexCount, indexType, mesh.indexBuffer)
        }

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

    private fun resolveMuscleColor(region: MuscleRegion): FloatArray {
        // 1. Tapped / selected region
        if (selectedRegion == region) {
            return floatArrayOf(0.0f, 0.48f, 1.0f, 1.0f) // Vibrant Apple blue
        }

        // 2. Active exercise / routine role
        val role = highlightedRegions[region]
        if (role == MuscleRole.PRIMARY) {
            return floatArrayOf(0.92f, 0.22f, 0.24f, 1.0f) // Crimson Red
        } else if (role == MuscleRole.SECONDARY) {
            return floatArrayOf(1.0f, 0.70f, 0.12f, 1.0f) // Amber Gold
        }

        // 3. Neutral muscle body (sleek dark slate gray)
        return floatArrayOf(0.38f, 0.38f, 0.42f, 1.0f)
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
                // Simple normal transformation
                v_Normal = normalize(vec3(u_MVMatrix * vec4(a_Normal, 0.0)));
                gl_Position = u_MVPMatrix * a_Position;
            }
        """.trimIndent()

        val fragmentShaderCode = """
            precision mediump float;
            uniform vec4 u_Color;
            uniform vec3 u_LightPos;
            varying vec3 v_Normal;
            varying vec3 v_Position;
            
            void main() {
                vec3 lightDir = normalize(u_LightPos - v_Position);
                vec3 normal = normalize(v_Normal);
                
                // Diffuse
                float diffuse = max(dot(normal, lightDir), 0.0);
                
                // Specular
                vec3 viewDir = normalize(-v_Position);
                vec3 reflectDir = reflect(-lightDir, normal);
                float spec = pow(max(dot(viewDir, reflectDir), 0.0), 16.0);
                
                // Ambient
                vec3 ambient = 0.35 * u_Color.rgb;
                vec3 finalColor = ambient + (diffuse * 0.65 * u_Color.rgb) + (spec * 0.25 * vec3(1.0));
                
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
        uLightPosLoc = GLES20.glGetUniformLocation(program, "u_LightPos")
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, shaderCode)
            GLES20.glCompileShader(shader)
        }
    }
}
