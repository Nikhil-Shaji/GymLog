package com.gymlog.app.ui.components.bodydiagram3d

import android.content.Context
import com.gymlog.app.domain.model.MuscleRegion
import org.json.JSONObject
import java.io.InputStream
import java.nio.Buffer
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

data class MuscleMesh(
    val region: MuscleRegion,
    val vertexBuffer: FloatBuffer,
    val normalBuffer: FloatBuffer?,
    val indexBuffer: Buffer,
    val indexCount: Int,
    val isIndexInt: Boolean
)

data class SingleBodyMesh(
    val vertexBuffer: FloatBuffer,
    val normalBuffer: FloatBuffer?,
    val indexBuffer: Buffer,
    val indexCount: Int,
    val isIndexInt: Boolean,
    val regionIds: ByteArray
)

object GlbMuscleModelLoader {

    @Volatile
    private var cachedMeshes: List<MuscleMesh>? = null

    @Volatile
    private var cachedBaseBodyMesh: SingleBodyMesh? = null

    @Synchronized
    fun loadBaseBodyMesh(
        context: Context,
        modelPath: String = "models/human_body_base.glb",
        regionsPath: String = "models/human_body_regions.bin"
    ): SingleBodyMesh {
        cachedBaseBodyMesh?.let { return it }
        val rawMesh = context.assets.open(modelPath).use { stream ->
            parseSingleMeshGlb(stream)
        }
        val vertexCount = rawMesh.vertexBuffer.capacity() / 3
        val regionIds = try {
            context.assets.open(regionsPath).use { it.readBytes() }
        } catch (e: Exception) {
            ByteArray(vertexCount)
        }
        val loaded = rawMesh.copy(regionIds = regionIds)
        cachedBaseBodyMesh = loaded
        return loaded
    }

    @Synchronized
    fun loadModel(context: Context, assetPath: String = "models/human_muscles_17_regions.glb"): List<MuscleMesh> {
        cachedMeshes?.let { return it }
        val loaded = context.assets.open(assetPath).use { stream ->
            parseGlb(stream)
        }
        cachedMeshes = loaded
        return loaded
    }

    fun parseGlb(inputStream: InputStream): List<MuscleMesh> {
        val bytes = inputStream.readBytes()
        val byteBuffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

        // Header (12 bytes)
        val magic = byteBuffer.int
        if (magic != 0x46546C67) { // "glTF" in hex
            throw IllegalArgumentException("Invalid GLB header magic: 0x${Integer.toHexString(magic)}")
        }
        val version = byteBuffer.int
        val totalLength = byteBuffer.int

        // Chunk 0: JSON
        val chunk0Length = byteBuffer.int
        val chunk0Type = byteBuffer.int
        val jsonBytes = ByteArray(chunk0Length)
        byteBuffer.get(jsonBytes)
        val jsonStr = String(jsonBytes, Charsets.UTF_8)
        val rootJson = JSONObject(jsonStr)

        // Chunk 1: BIN
        val chunk1Length = byteBuffer.int
        val chunk1Type = byteBuffer.int
        val binOffset = byteBuffer.position()

        val bufferViewsJson = rootJson.getJSONArray("bufferViews")
        val accessorsJson = rootJson.getJSONArray("accessors")
        val meshesJson = rootJson.getJSONArray("meshes")

        val result = mutableListOf<MuscleMesh>()

        for (i in 0 until meshesJson.length()) {
            val meshObj = meshesJson.getJSONObject(i)
            val meshName = meshObj.optString("name", "")
            val region = MuscleRegion.fromId(meshName) ?: continue

            val primitives = meshObj.getJSONArray("primitives")
            if (primitives.length() == 0) continue
            val prim = primitives.getJSONObject(0)

            val attrs = prim.getJSONObject("attributes")
            val posAccIdx = attrs.getInt("POSITION")
            val normAccIdx = if (attrs.has("NORMAL")) attrs.getInt("NORMAL") else -1
            val idxAccIdx = prim.getInt("indices")

            val (vBuffer, vCount) = readFloatAccessor(bytes, binOffset, accessorsJson, bufferViewsJson, posAccIdx)
            val nBuffer = if (normAccIdx >= 0) {
                readFloatAccessor(bytes, binOffset, accessorsJson, bufferViewsJson, normAccIdx).first
            } else null

            val (iBuffer, iCount, isInt) = readIndexAccessor(bytes, binOffset, accessorsJson, bufferViewsJson, idxAccIdx)

            result.add(
                MuscleMesh(
                    region = region,
                    vertexBuffer = vBuffer,
                    normalBuffer = nBuffer,
                    indexBuffer = iBuffer,
                    indexCount = iCount,
                    isIndexInt = isInt
                )
            )
        }

        return result
    }

    fun parseSingleMeshGlb(inputStream: InputStream): SingleBodyMesh {
        val bytes = inputStream.readBytes()
        val byteBuffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

        // Header (12 bytes)
        val magic = byteBuffer.int
        if (magic != 0x46546C67) {
            throw IllegalArgumentException("Invalid GLB header magic: 0x${Integer.toHexString(magic)}")
        }
        val version = byteBuffer.int
        val totalLength = byteBuffer.int

        // Chunk 0: JSON
        val chunk0Length = byteBuffer.int
        val chunk0Type = byteBuffer.int
        val jsonBytes = ByteArray(chunk0Length)
        byteBuffer.get(jsonBytes)
        val jsonStr = String(jsonBytes, Charsets.UTF_8)
        val rootJson = JSONObject(jsonStr)

        // Chunk 1: BIN
        val chunk1Length = byteBuffer.int
        val chunk1Type = byteBuffer.int
        val binOffset = byteBuffer.position()

        val bufferViewsJson = rootJson.getJSONArray("bufferViews")
        val accessorsJson = rootJson.getJSONArray("accessors")
        val meshesJson = rootJson.getJSONArray("meshes")

        val meshObj = meshesJson.getJSONObject(0)
        val prim = meshObj.getJSONArray("primitives").getJSONObject(0)
        val attrs = prim.getJSONObject("attributes")

        val posAccIdx = attrs.getInt("POSITION")
        val normAccIdx = if (attrs.has("NORMAL")) attrs.getInt("NORMAL") else -1
        val idxAccIdx = prim.getInt("indices")

        val (vBuffer, vCount) = readFloatAccessor(bytes, binOffset, accessorsJson, bufferViewsJson, posAccIdx)
        val nBuffer = if (normAccIdx >= 0) {
            readFloatAccessor(bytes, binOffset, accessorsJson, bufferViewsJson, normAccIdx).first
        } else null

        val (iBuffer, iCount, isInt) = readIndexAccessor(bytes, binOffset, accessorsJson, bufferViewsJson, idxAccIdx)

        return SingleBodyMesh(
            vertexBuffer = vBuffer,
            normalBuffer = nBuffer,
            indexBuffer = iBuffer,
            indexCount = iCount,
            isIndexInt = isInt,
            regionIds = ByteArray(0)
        )
    }

    private fun readFloatAccessor(
        bytes: ByteArray,
        binOffset: Int,
        accessorsJson: org.json.JSONArray,
        bufferViewsJson: org.json.JSONArray,
        accessorIndex: Int
    ): Pair<FloatBuffer, Int> {
        val acc = accessorsJson.getJSONObject(accessorIndex)
        val bvIdx = acc.getInt("bufferView")
        val accByteOffset = acc.optInt("byteOffset", 0)
        val count = acc.getInt("count")
        val type = acc.getString("type")
        val numComponents = when (type) {
            "VEC3" -> 3
            "VEC2" -> 2
            "VEC4" -> 4
            else -> 1
        }

        val bv = bufferViewsJson.getJSONObject(bvIdx)
        val bvByteOffset = bv.optInt("byteOffset", 0)

        val totalOffset = binOffset + bvByteOffset + accByteOffset
        val floatCount = count * numComponents

        val directBuf = ByteBuffer.allocateDirect(floatCount * 4).order(ByteOrder.nativeOrder())
        val floatBuf = directBuf.asFloatBuffer()

        val bb = ByteBuffer.wrap(bytes, totalOffset, floatCount * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (j in 0 until floatCount) {
            floatBuf.put(bb.float)
        }
        floatBuf.position(0)
        return floatBuf to count
    }

    private fun readIndexAccessor(
        bytes: ByteArray,
        binOffset: Int,
        accessorsJson: org.json.JSONArray,
        bufferViewsJson: org.json.JSONArray,
        accessorIndex: Int
    ): Triple<Buffer, Int, Boolean> {
        val acc = accessorsJson.getJSONObject(accessorIndex)
        val bvIdx = acc.getInt("bufferView")
        val accByteOffset = acc.optInt("byteOffset", 0)
        val count = acc.getInt("count")
        val compType = acc.getInt("componentType")

        val bv = bufferViewsJson.getJSONObject(bvIdx)
        val bvByteOffset = bv.optInt("byteOffset", 0)
        val totalOffset = binOffset + bvByteOffset + accByteOffset

        if (compType == 5125) { // Unsigned Int
            val directBuf = ByteBuffer.allocateDirect(count * 4).order(ByteOrder.nativeOrder())
            val intBuf = directBuf.asIntBuffer()
            val bb = ByteBuffer.wrap(bytes, totalOffset, count * 4).order(ByteOrder.LITTLE_ENDIAN)
            for (j in 0 until count) {
                intBuf.put(bb.int)
            }
            intBuf.position(0)
            return Triple(intBuf, count, true)
        } else { // Unsigned Short (5123)
            val directBuf = ByteBuffer.allocateDirect(count * 2).order(ByteOrder.nativeOrder())
            val shortBuf = directBuf.asShortBuffer()
            val bb = ByteBuffer.wrap(bytes, totalOffset, count * 2).order(ByteOrder.LITTLE_ENDIAN)
            for (j in 0 until count) {
                shortBuf.put(bb.short)
            }
            shortBuf.position(0)
            return Triple(shortBuf, count, false)
        }
    }
}
