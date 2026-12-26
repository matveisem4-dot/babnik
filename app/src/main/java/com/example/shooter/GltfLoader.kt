package com.example.shooter

import android.content.Context
import android.graphics.BitmapFactory
import android.opengl.GLES20
import android.opengl.GLUtils
import android.opengl.Matrix
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class GlMeshPrimitive(
    val vertexBuffer: FloatBuffer,
    val normalBuffer: FloatBuffer,
    val uvBuffer: FloatBuffer,
    val vertexCount: Int,
    val textureId: Int,
    val tintR: Float,
    val tintG: Float,
    val tintB: Float,
    val useTexture: Boolean,
)

data class LoadedGltfModel(
    val primitives: List<GlMeshPrimitive>,
    val width: Float,
    val height: Float,
    val depth: Float,
)

/**
 * Lightweight, zero-dependency glTF 2.0 loader for OpenGL ES 2.0.
 * Expands indexed meshes into non-indexed triangles, applies full node hierarchy
 * transforms, centers X/Z at origin, sits minY on y=0, and scales to targetWidth.
 */
object GltfLoader {

    fun loadFromAssets(
        context: Context,
        folder: String,
        targetWidth: Float = 26f,
    ): LoadedGltfModel {
        val gltfText = context.assets.open("$folder/scene.gltf").bufferedReader().use { it.readText() }
        val binBytes = context.assets.open("$folder/scene.bin").use { it.readBytes() }
        val binBuf = ByteBuffer.wrap(binBytes).order(ByteOrder.LITTLE_ENDIAN)
        val root = JSONObject(gltfText)

        val accessors = root.getJSONArray("accessors")
        val bufferViews = root.getJSONArray("bufferViews")
        val meshes = root.getJSONArray("meshes")
        val nodes = root.getJSONArray("nodes")
        val materials = root.optJSONArray("materials")
        val textures = root.optJSONArray("textures")
        val images = root.optJSONArray("images")

        // Upload each unique image URI once
        val imageTexIds = IntArray(images?.length() ?: 0)
        if (images != null) {
            for (i in 0 until images.length()) {
                val uri = images.getJSONObject(i).optString("uri", "")
                // Only load baseColor textures to stay fast and light in memory
                imageTexIds[i] = if (uri.contains("baseColor", ignoreCase = true)) {
                    loadTextureFromAsset(context, "$folder/$uri")
                } else {
                    0
                }
            }
        }

        // Map material index -> (texId, r, g, b)
        data class MatInfo(val texId: Int, val r: Float, val g: Float, val b: Float)
        val matInfos = ArrayList<MatInfo>()
        if (materials != null) {
            for (i in 0 until materials.length()) {
                val mat = materials.getJSONObject(i)
                val pbr = mat.optJSONObject("pbrMetallicRoughness")
                var texId = 0
                if (pbr != null && pbr.has("baseColorTexture") && textures != null) {
                    val texIdx = pbr.getJSONObject("baseColorTexture").getInt("index")
                    val srcIdx = textures.getJSONObject(texIdx).getInt("source")
                    if (srcIdx in imageTexIds.indices) {
                        texId = imageTexIds[srcIdx]
                    }
                }
                val factor = pbr?.optJSONArray("baseColorFactor")
                val r = factor?.optDouble(0, 1.0)?.toFloat() ?: 0.85f
                val g = factor?.optDouble(1, 1.0)?.toFloat() ?: 0.85f
                val b = factor?.optDouble(2, 1.0)?.toFloat() ?: 0.85f
                // Lift ultra-dark factors slightly so silhouette stays readable outdoors
                val lr = if (texId == 0) max(r, 0.18f) else 1f
                val lg = if (texId == 0) max(g, 0.19f) else 1f
                val lb = if (texId == 0) max(b, 0.20f) else 1f
                matInfos.add(MatInfo(texId, lr, lg, lb))
            }
        }

        data class RawPrim(
            val pos: FloatArray,
            val norm: FloatArray,
            val uv: FloatArray,
            val mat: MatInfo,
        )

        val rawPrims = ArrayList<RawPrim>()
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var minZ = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var maxZ = -Float.MAX_VALUE

        fun readFloatAt(accessorIdx: Int, elemIdx: Int, comp: Int): Float {
            val acc = accessors.getJSONObject(accessorIdx)
            val bv = bufferViews.getJSONObject(acc.getInt("bufferView"))
            val type = acc.getString("type")
            val numComp = when (type) {
                "VEC2" -> 2
                "VEC3" -> 3
                "VEC4" -> 4
                else -> 1
            }
            val bvOff = bv.optInt("byteOffset", 0)
            val accOff = acc.optInt("byteOffset", 0)
            val stride = bv.optInt("byteStride", numComp * 4)
            val offset = bvOff + accOff + elemIdx * stride + comp * 4
            return binBuf.getFloat(offset)
        }

        fun readIndexAt(accessorIdx: Int, idx: Int): Int {
            val acc = accessors.getJSONObject(accessorIdx)
            val bv = bufferViews.getJSONObject(acc.getInt("bufferView"))
            val ctype = acc.getInt("componentType")
            val bvOff = bv.optInt("byteOffset", 0)
            val accOff = acc.optInt("byteOffset", 0)
            return when (ctype) {
                5125 -> binBuf.getInt(bvOff + accOff + idx * 4)
                5123 -> binBuf.getShort(bvOff + accOff + idx * 2).toInt() and 0xFFFF
                5121 -> binBuf.get(bvOff + accOff + idx).toInt() and 0xFF
                else -> 0
            }
        }

        fun traverseNode(nodeIdx: Int, parentMat: FloatArray) {
            val node = nodes.getJSONObject(nodeIdx)
            val localMat = FloatArray(16)
            if (node.has("matrix")) {
                val arr = node.getJSONArray("matrix")
                for (k in 0 until 16) localMat[k] = arr.getDouble(k).toFloat()
            } else {
                Matrix.setIdentityM(localMat, 0)
                if (node.has("translation")) {
                    val t = node.getJSONArray("translation")
                    Matrix.translateM(
                        localMat, 0,
                        t.getDouble(0).toFloat(),
                        t.getDouble(1).toFloat(),
                        t.getDouble(2).toFloat(),
                    )
                }
                if (node.has("scale")) {
                    val s = node.getJSONArray("scale")
                    Matrix.scaleM(
                        localMat, 0,
                        s.getDouble(0).toFloat(),
                        s.getDouble(1).toFloat(),
                        s.getDouble(2).toFloat(),
                    )
                }
            }
            val worldMat = FloatArray(16)
            Matrix.multiplyMM(worldMat, 0, parentMat, 0, localMat, 0)

            if (node.has("mesh")) {
                val mesh = meshes.getJSONObject(node.getInt("mesh"))
                val prims = mesh.getJSONArray("primitives")
                for (pIdx in 0 until prims.length()) {
                    val prim = prims.getJSONObject(pIdx)
                    val attrs = prim.getJSONObject("attributes")
                    val posAccIdx = attrs.getInt("POSITION")
                    val normAccIdx = attrs.optInt("NORMAL", -1)
                    val uvAccIdx = attrs.optInt("TEXCOORD_0", -1)
                    val idxAccIdx = prim.getInt("indices")
                    val idxCount = accessors.getJSONObject(idxAccIdx).getInt("count")
                    val matIdx = prim.optInt("material", 0)
                    val matInfo = matInfos.getOrElse(matIdx) { MatInfo(0, 0.7f, 0.7f, 0.7f) }

                    val outPos = FloatArray(idxCount * 3)
                    val outNorm = FloatArray(idxCount * 3)
                    val outUv = FloatArray(idxCount * 2)
                    val vIn = FloatArray(4)
                    val vOut = FloatArray(4)

                    for (i in 0 until idxCount) {
                        val vi = readIndexAt(idxAccIdx, i)
                        vIn[0] = readFloatAt(posAccIdx, vi, 0)
                        vIn[1] = readFloatAt(posAccIdx, vi, 1)
                        vIn[2] = readFloatAt(posAccIdx, vi, 2)
                        vIn[3] = 1f
                        Matrix.multiplyMV(vOut, 0, worldMat, 0, vIn, 0)
                        outPos[i * 3] = vOut[0]
                        outPos[i * 3 + 1] = vOut[1]
                        outPos[i * 3 + 2] = vOut[2]
                        minX = min(minX, vOut[0])
                        minY = min(minY, vOut[1])
                        minZ = min(minZ, vOut[2])
                        maxX = max(maxX, vOut[0])
                        maxY = max(maxY, vOut[1])
                        maxZ = max(maxZ, vOut[2])

                        if (normAccIdx >= 0) {
                            vIn[0] = readFloatAt(normAccIdx, vi, 0)
                            vIn[1] = readFloatAt(normAccIdx, vi, 1)
                            vIn[2] = readFloatAt(normAccIdx, vi, 2)
                            vIn[3] = 0f
                            Matrix.multiplyMV(vOut, 0, worldMat, 0, vIn, 0)
                            val len = sqrt(vOut[0] * vOut[0] + vOut[1] * vOut[1] + vOut[2] * vOut[2]).coerceAtLeast(1e-5f)
                            outNorm[i * 3] = vOut[0] / len
                            outNorm[i * 3 + 1] = vOut[1] / len
                            outNorm[i * 3 + 2] = vOut[2] / len
                        } else {
                            outNorm[i * 3] = 0f
                            outNorm[i * 3 + 1] = 1f
                            outNorm[i * 3 + 2] = 0f
                        }

                        if (uvAccIdx >= 0) {
                            outUv[i * 2] = readFloatAt(uvAccIdx, vi, 0)
                            outUv[i * 2 + 1] = readFloatAt(uvAccIdx, vi, 1)
                        }
                    }
                    rawPrims.add(RawPrim(outPos, outNorm, outUv, matInfo))
                }
            }

            if (node.has("children")) {
                val children = node.getJSONArray("children")
                for (c in 0 until children.length()) {
                    traverseNode(children.getInt(c), worldMat)
                }
            }
        }

        val identity = FloatArray(16)
        Matrix.setIdentityM(identity, 0)
        val scenes = root.getJSONArray("scenes")
        val sceneNodes = scenes.getJSONObject(0).getJSONArray("nodes")
        for (i in 0 until sceneNodes.length()) {
            traverseNode(sceneNodes.getInt(i), identity)
        }

        val spanX = (maxX - minX).coerceAtLeast(0.01f)
        val spanY = (maxY - minY).coerceAtLeast(0.01f)
        val spanZ = (maxZ - minZ).coerceAtLeast(0.01f)
        val scale = targetWidth / max(spanX, spanZ)
        val centerX = (minX + maxX) * 0.5f
        val centerZ = (minZ + maxZ) * 0.5f

        val glPrims = rawPrims.map { rp ->
            val count = rp.pos.size / 3
            val shiftedPos = FloatArray(rp.pos.size)
            for (i in 0 until count) {
                shiftedPos[i * 3] = (rp.pos[i * 3] - centerX) * scale
                shiftedPos[i * 3 + 1] = (rp.pos[i * 3 + 1] - minY) * scale
                shiftedPos[i * 3 + 2] = (rp.pos[i * 3 + 2] - centerZ) * scale
            }
            GlMeshPrimitive(
                vertexBuffer = shiftedPos.toFloatBuffer(),
                normalBuffer = rp.norm.toFloatBuffer(),
                uvBuffer = rp.uv.toFloatBuffer(),
                vertexCount = count,
                textureId = rp.mat.texId,
                tintR = rp.mat.r,
                tintG = rp.mat.g,
                tintB = rp.mat.b,
                useTexture = rp.mat.texId != 0,
            )
        }

        return LoadedGltfModel(
            primitives = glPrims,
            width = spanX * scale,
            height = spanY * scale,
            depth = spanZ * scale,
        )
    }

    private fun loadTextureFromAsset(context: Context, assetPath: String): Int {
        return try {
            val bitmap = context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return 0
            val texIds = IntArray(1)
            GLES20.glGenTextures(1, texIds, 0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texIds[0])
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_REPEAT)
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
            GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
            bitmap.recycle()
            texIds[0]
        } catch (_: Exception) {
            0
        }
    }
}

fun FloatArray.toFloatBuffer(): FloatBuffer =
    ByteBuffer.allocateDirect(size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(this@toFloatBuffer)
            position(0)
        }
