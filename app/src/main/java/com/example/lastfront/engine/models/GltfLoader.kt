package com.example.lastfront.engine.models

import android.content.Context
import android.graphics.BitmapFactory
import android.opengl.GLES20
import android.opengl.GLUtils
import android.opengl.Matrix
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class GltfPrimitive(
    val vboId: Int,
    val iboId: Int,
    val indexCount: Int,
    val vertexCount: Int,
    val textureId: Int,
    val normalTextureId: Int,
    val mrTextureId: Int,
    val tintR: Float,
    val tintG: Float,
    val tintB: Float,
    val metallicFactor: Float,
    val roughnessFactor: Float,
    val alphaCutoff: Float,
    val useTexture: Boolean,
    val useNormalMap: Boolean,
    val useMrMap: Boolean,
    val doubleSided: Boolean
)

data class LoadedGltfModel(
    val primitives: List<GltfPrimitive>,
    val textureIds: List<Int>,
    val width: Float,
    val height: Float,
    val depth: Float
) {
    fun release() {
        val bufs = IntArray(primitives.size * 2)
        var n = 0
        for (p in primitives) {
            if (p.vboId != 0) bufs[n++] = p.vboId
            if (p.iboId != 0) bufs[n++] = p.iboId
        }
        if (n > 0) GLES20.glDeleteBuffers(n, bufs, 0)
        if (textureIds.isNotEmpty()) {
            val arr = textureIds.filter { it != 0 }.toIntArray()
            if (arr.isNotEmpty()) GLES20.glDeleteTextures(arr.size, arr, 0)
        }
    }
}

/**
 * High-performance zero-dependency glTF 2.0 PBR loader for OpenGL ES 2.0.
 * - Uploads interleaved GPU VBOs (pos3 + norm3 + tan4 + uv2 = 48B stride) + indexed Short IBOs
 * - Supports node hierarchy matrices + TRS + optional pre-rotation for upright/forward alignment
 * - Supports baseColor, KHR_materials_pbrSpecularGlossiness diffuseTexture, normalTexture,
 *   metallicRoughnessTexture, TANGENT (with mirrored-node determinant sign), doubleSided,
 *   and alpha-cutout MASK/BLEND foliage & fur.
 * - Supports node filtering (`excludeNodeNames` / `onlyNodeNames`) for multi-prop packs/pedestals.
 */
object GltfLoader {

    const val VERTEX_STRIDE_BYTES = 12 * 4 // pos(3) + norm(3) + tan(4) + uv(2)

    fun loadFromAssets(
        context: Context,
        folder: String,
        targetWidth: Float = 34f,
        targetHeight: Float? = null,
        preRotateXDeg: Float = 0f,
        preRotateYDeg: Float = 0f,
        preRotateZDeg: Float = 0f,
        centerY: Boolean = false,
        excludeNodeNames: Set<String> = emptySet(),
        onlyNodeNames: Set<String>? = null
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

        // Collect only image indices referenced by baseColor / specularGlossiness.diffuse / normal / MR
        val referencedImageIndices = HashSet<Int>()
        if (materials != null && textures != null) {
            fun markTexObj(obj: JSONObject?) {
                if (obj == null) return
                val texIdx = obj.optInt("index", -1)
                if (texIdx in 0 until textures.length()) {
                    val srcIdx = textures.getJSONObject(texIdx).optInt("source", -1)
                    if (srcIdx >= 0) referencedImageIndices.add(srcIdx)
                }
            }
            for (i in 0 until materials.length()) {
                val mat = materials.getJSONObject(i)
                val pbr = mat.optJSONObject("pbrMetallicRoughness")
                val sg = mat.optJSONObject("extensions")?.optJSONObject("KHR_materials_pbrSpecularGlossiness")
                markTexObj(pbr?.optJSONObject("baseColorTexture"))
                markTexObj(sg?.optJSONObject("diffuseTexture"))
                markTexObj(pbr?.optJSONObject("metallicRoughnessTexture"))
                markTexObj(mat.optJSONObject("normalTexture"))
            }
        }

        val imageTexIds = IntArray(images?.length() ?: 0)
        val uploadedTexIds = mutableListOf<Int>()
        if (images != null) {
            for (i in 0 until images.length()) {
                if (i !in referencedImageIndices) continue
                val uri = images.getJSONObject(i).optString("uri", "")
                val texId = if (uri.isNotEmpty()) loadTextureFromAsset(context, "$folder/$uri") else 0
                imageTexIds[i] = texId
                if (texId != 0) uploadedTexIds.add(texId)
            }
        }

        fun resolveTextureId(texObj: JSONObject?): Int {
            if (texObj == null || textures == null) return 0
            val texIdx = texObj.optInt("index", -1)
            if (texIdx !in 0 until textures.length()) return 0
            val srcIdx = textures.getJSONObject(texIdx).optInt("source", -1)
            return if (srcIdx in imageTexIds.indices) imageTexIds[srcIdx] else 0
        }

        data class MatInfo(
            val baseTexId: Int,
            val normalTexId: Int,
            val mrTexId: Int,
            val r: Float,
            val g: Float,
            val b: Float,
            val metallicFactor: Float,
            val roughnessFactor: Float,
            val alphaCutoff: Float,
            val doubleSided: Boolean
        )

        val matInfos = ArrayList<MatInfo>()
        if (materials != null) {
            for (i in 0 until materials.length()) {
                val mat = materials.getJSONObject(i)
                val pbr = mat.optJSONObject("pbrMetallicRoughness")
                val sg = mat.optJSONObject("extensions")?.optJSONObject("KHR_materials_pbrSpecularGlossiness")

                var baseTexId = resolveTextureId(pbr?.optJSONObject("baseColorTexture"))
                if (baseTexId == 0) baseTexId = resolveTextureId(sg?.optJSONObject("diffuseTexture"))
                val mrTexId = resolveTextureId(pbr?.optJSONObject("metallicRoughnessTexture"))
                val normalTexId = resolveTextureId(mat.optJSONObject("normalTexture"))

                val factor = pbr?.optJSONArray("baseColorFactor") ?: sg?.optJSONArray("diffuseFactor")
                val r = factor?.optDouble(0, 1.0)?.toFloat() ?: 1.0f
                val g = factor?.optDouble(1, 1.0)?.toFloat() ?: 1.0f
                val b = factor?.optDouble(2, 1.0)?.toFloat() ?: 1.0f

                val metallicFactor = pbr?.optDouble("metallicFactor", if (mrTexId != 0) 1.0 else 0.05)?.toFloat() ?: 0.05f
                val roughnessFactor = if (pbr != null && pbr.has("roughnessFactor")) {
                    pbr.optDouble("roughnessFactor", 0.85).toFloat()
                } else if (sg != null && sg.has("glossinessFactor")) {
                    (1.0 - sg.optDouble("glossinessFactor", 0.2)).toFloat()
                } else if (mrTexId != 0) {
                    1.0f
                } else {
                    0.82f
                }

                val alphaMode = mat.optString("alphaMode", "OPAQUE")
                val alphaCutoff = when (alphaMode) {
                    "MASK" -> mat.optDouble("alphaCutoff", 0.45).toFloat()
                    "BLEND" -> 0.36f
                    else -> 0.0f
                }
                val doubleSided = mat.optBoolean("doubleSided", false) || alphaMode != "OPAQUE"

                val lr = if (baseTexId == 0) max(r, 0.14f) else r.coerceIn(0.68f, 1.0f)
                val lg = if (baseTexId == 0) max(g, 0.15f) else g.coerceIn(0.68f, 1.0f)
                val lb = if (baseTexId == 0) max(b, 0.16f) else b.coerceIn(0.68f, 1.0f)
                matInfos.add(
                    MatInfo(
                        baseTexId = baseTexId,
                        normalTexId = normalTexId,
                        mrTexId = mrTexId,
                        r = lr,
                        g = lg,
                        b = lb,
                        metallicFactor = metallicFactor.coerceIn(0f, 1f),
                        roughnessFactor = roughnessFactor.coerceIn(0.10f, 1f),
                        alphaCutoff = alphaCutoff,
                        doubleSided = doubleSided
                    )
                )
            }
        }

        data class RawPrim(
            val pos: FloatArray,
            val norm: FloatArray,
            val tan: FloatArray,
            val uv: FloatArray,
            val indices: ShortArray?,
            val hasTangents: Boolean,
            val mat: MatInfo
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
            val numComp = when (acc.getString("type")) {
                "VEC2" -> 2
                "VEC3" -> 3
                "VEC4" -> 4
                else -> 1
            }
            val bvOff = bv.optInt("byteOffset", 0)
            val accOff = acc.optInt("byteOffset", 0)
            val stride = bv.optInt("byteStride", numComp * 4)
            return binBuf.getFloat(bvOff + accOff + elemIdx * stride + comp * 4)
        }

        fun readIndexAt(accessorIdx: Int, idx: Int): Int {
            val acc = accessors.getJSONObject(accessorIdx)
            val bv = bufferViews.getJSONObject(acc.getInt("bufferView"))
            val bvOff = bv.optInt("byteOffset", 0)
            val accOff = acc.optInt("byteOffset", 0)
            return when (acc.getInt("componentType")) {
                5125 -> binBuf.getInt(bvOff + accOff + idx * 4)
                5123 -> binBuf.getShort(bvOff + accOff + idx * 2).toInt() and 0xFFFF
                5121 -> binBuf.get(bvOff + accOff + idx).toInt() and 0xFF
                else -> 0
            }
        }

        fun quaternionToMatrix(qx: Float, qy: Float, qz: Float, qw: Float, out: FloatArray) {
            val xx = qx * qx; val yy = qy * qy; val zz = qz * qz
            val xy = qx * qy; val xz = qx * qz; val yz = qy * qz
            val wx = qw * qx; val wy = qw * qy; val wz = qw * qz
            Matrix.setIdentityM(out, 0)
            out[0] = 1f - 2f * (yy + zz)
            out[1] = 2f * (xy + wz)
            out[2] = 2f * (xz - wy)
            out[4] = 2f * (xy - wz)
            out[5] = 1f - 2f * (xx + zz)
            out[6] = 2f * (yz + wx)
            out[8] = 2f * (xz + wy)
            out[9] = 2f * (yz - wx)
            out[10] = 1f - 2f * (xx + yy)
        }

        fun traverseNode(nodeIdx: Int, parentMat: FloatArray) {
            val node = nodes.getJSONObject(nodeIdx)
            val nodeName = node.optString("name", "")
            if (nodeName in excludeNodeNames) return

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
                        t.getDouble(2).toFloat()
                    )
                }
                if (node.has("rotation")) {
                    val q = node.getJSONArray("rotation")
                    val rotMat = FloatArray(16)
                    quaternionToMatrix(
                        q.getDouble(0).toFloat(),
                        q.getDouble(1).toFloat(),
                        q.getDouble(2).toFloat(),
                        q.getDouble(3).toFloat(),
                        rotMat
                    )
                    val tmp = FloatArray(16)
                    Matrix.multiplyMM(tmp, 0, localMat, 0, rotMat, 0)
                    System.arraycopy(tmp, 0, localMat, 0, 16)
                }
                if (node.has("scale")) {
                    val s = node.getJSONArray("scale")
                    Matrix.scaleM(
                        localMat, 0,
                        s.getDouble(0).toFloat(),
                        s.getDouble(1).toFloat(),
                        s.getDouble(2).toFloat()
                    )
                }
            }
            val worldMat = FloatArray(16)
            Matrix.multiplyMM(worldMat, 0, parentMat, 0, localMat, 0)

            val normalMat = FloatArray(16)
            val invOk = Matrix.invertM(normalMat, 0, worldMat, 0)
            val normalMatT = FloatArray(16)
            if (invOk) Matrix.transposeM(normalMatT, 0, normalMat, 0)
            else System.arraycopy(worldMat, 0, normalMatT, 0, 16)

            val det3 = worldMat[0] * (worldMat[5] * worldMat[10] - worldMat[9] * worldMat[6]) -
                worldMat[4] * (worldMat[1] * worldMat[10] - worldMat[9] * worldMat[2]) +
                worldMat[8] * (worldMat[1] * worldMat[6] - worldMat[5] * worldMat[2])
            val detSign = if (det3 < 0f) -1f else 1f

            if (node.has("mesh") && (onlyNodeNames == null || nodeName in onlyNodeNames)) {
                val mesh = meshes.getJSONObject(node.getInt("mesh"))
                val prims = mesh.getJSONArray("primitives")
                for (pIdx in 0 until prims.length()) {
                    val prim = prims.getJSONObject(pIdx)
                    val attrs = prim.getJSONObject("attributes")
                    val posAccIdx = attrs.getInt("POSITION")
                    val normAccIdx = attrs.optInt("NORMAL", -1)
                    val tanAccIdx = attrs.optInt("TANGENT", -1)
                    val uvAccIdx = attrs.optInt("TEXCOORD_0", -1)
                    val idxAccIdx = prim.optInt("indices", -1)
                    val posVertCount = accessors.getJSONObject(posAccIdx).getInt("count")

                    val matIdx = prim.optInt("material", 0)
                    val matInfo = matInfos.getOrElse(matIdx) {
                        MatInfo(0, 0, 0, 0.7f, 0.7f, 0.7f, 0.05f, 0.85f, 0f, false)
                    }

                    // Prefer indexed UShort IBO whenever unique vertices fit inside 0..65535
                    val canUseIndexed = idxAccIdx >= 0 && posVertCount <= 65535
                    val vCount = if (canUseIndexed) posVertCount else if (idxAccIdx >= 0) {
                        accessors.getJSONObject(idxAccIdx).getInt("count")
                    } else posVertCount

                    val outPos = FloatArray(vCount * 3)
                    val outNorm = FloatArray(vCount * 3)
                    val outTan = FloatArray(vCount * 4)
                    val outUv = FloatArray(vCount * 2)
                    val vIn = FloatArray(4)
                    val vOut = FloatArray(4)

                    for (i in 0 until vCount) {
                        val vi = if (!canUseIndexed && idxAccIdx >= 0) readIndexAt(idxAccIdx, i) else i
                        vIn[0] = readFloatAt(posAccIdx, vi, 0)
                        vIn[1] = readFloatAt(posAccIdx, vi, 1)
                        vIn[2] = readFloatAt(posAccIdx, vi, 2)
                        vIn[3] = 1f
                        Matrix.multiplyMV(vOut, 0, worldMat, 0, vIn, 0)
                        outPos[i * 3] = vOut[0]
                        outPos[i * 3 + 1] = vOut[1]
                        outPos[i * 3 + 2] = vOut[2]
                        minX = min(minX, vOut[0]); maxX = max(maxX, vOut[0])
                        minY = min(minY, vOut[1]); maxY = max(maxY, vOut[1])
                        minZ = min(minZ, vOut[2]); maxZ = max(maxZ, vOut[2])

                        if (normAccIdx >= 0) {
                            vIn[0] = readFloatAt(normAccIdx, vi, 0)
                            vIn[1] = readFloatAt(normAccIdx, vi, 1)
                            vIn[2] = readFloatAt(normAccIdx, vi, 2)
                            vIn[3] = 0f
                            Matrix.multiplyMV(vOut, 0, normalMatT, 0, vIn, 0)
                            val len = sqrt(vOut[0] * vOut[0] + vOut[1] * vOut[1] + vOut[2] * vOut[2]).coerceAtLeast(1e-5f)
                            outNorm[i * 3] = vOut[0] / len
                            outNorm[i * 3 + 1] = vOut[1] / len
                            outNorm[i * 3 + 2] = vOut[2] / len
                        } else {
                            outNorm[i * 3] = 0f
                            outNorm[i * 3 + 1] = 1f
                            outNorm[i * 3 + 2] = 0f
                        }

                        if (tanAccIdx >= 0) {
                            vIn[0] = readFloatAt(tanAccIdx, vi, 0)
                            vIn[1] = readFloatAt(tanAccIdx, vi, 1)
                            vIn[2] = readFloatAt(tanAccIdx, vi, 2)
                            vIn[3] = 0f
                            val wHand = readFloatAt(tanAccIdx, vi, 3)
                            Matrix.multiplyMV(vOut, 0, worldMat, 0, vIn, 0)
                            val len = sqrt(vOut[0] * vOut[0] + vOut[1] * vOut[1] + vOut[2] * vOut[2]).coerceAtLeast(1e-5f)
                            outTan[i * 4] = vOut[0] / len
                            outTan[i * 4 + 1] = vOut[1] / len
                            outTan[i * 4 + 2] = vOut[2] / len
                            outTan[i * 4 + 3] = (if (wHand < 0f) -1f else 1f) * detSign
                        } else {
                            outTan[i * 4] = 1f
                            outTan[i * 4 + 1] = 0f
                            outTan[i * 4 + 2] = 0f
                            outTan[i * 4 + 3] = 1f
                        }

                        if (uvAccIdx >= 0) {
                            outUv[i * 2] = readFloatAt(uvAccIdx, vi, 0)
                            outUv[i * 2 + 1] = readFloatAt(uvAccIdx, vi, 1)
                        }
                    }

                    val outIndices = if (canUseIndexed) {
                        val idxCount = accessors.getJSONObject(idxAccIdx).getInt("count")
                        ShortArray(idxCount) { k -> readIndexAt(idxAccIdx, k).toShort() }
                    } else null

                    rawPrims.add(
                        RawPrim(
                            pos = outPos,
                            norm = outNorm,
                            tan = outTan,
                            uv = outUv,
                            indices = outIndices,
                            hasTangents = tanAccIdx >= 0,
                            mat = matInfo
                        )
                    )
                }
            }

            if (node.has("children")) {
                val children = node.getJSONArray("children")
                for (c in 0 until children.length()) {
                    traverseNode(children.getInt(c), worldMat)
                }
            }
        }

        val rootMat = FloatArray(16)
        Matrix.setIdentityM(rootMat, 0)
        if (preRotateYDeg != 0f) Matrix.rotateM(rootMat, 0, preRotateYDeg, 0f, 1f, 0f)
        if (preRotateXDeg != 0f) Matrix.rotateM(rootMat, 0, preRotateXDeg, 1f, 0f, 0f)
        if (preRotateZDeg != 0f) Matrix.rotateM(rootMat, 0, preRotateZDeg, 0f, 0f, 1f)

        val scenes = root.getJSONArray("scenes")
        val sceneNodes = scenes.getJSONObject(0).getJSONArray("nodes")
        for (i in 0 until sceneNodes.length()) {
            traverseNode(sceneNodes.getInt(i), rootMat)
        }

        val spanX = (maxX - minX).coerceAtLeast(0.01f)
        val spanY = (maxY - minY).coerceAtLeast(0.01f)
        val spanZ = (maxZ - minZ).coerceAtLeast(0.01f)
        val scale = if (targetHeight != null) targetHeight / spanY else targetWidth / max(spanX, spanZ)
        val centerX = (minX + maxX) * 0.5f
        val offsetY = if (centerY) (minY + maxY) * 0.5f else minY
        val centerZ = (minZ + maxZ) * 0.5f

        val glPrims = rawPrims.map { rp ->
            val count = rp.pos.size / 3
            val interleaved = FloatArray(count * 12)
            for (i in 0 until count) {
                val o = i * 12
                interleaved[o] = (rp.pos[i * 3] - centerX) * scale
                interleaved[o + 1] = (rp.pos[i * 3 + 1] - offsetY) * scale
                interleaved[o + 2] = (rp.pos[i * 3 + 2] - centerZ) * scale
                interleaved[o + 3] = rp.norm[i * 3]
                interleaved[o + 4] = rp.norm[i * 3 + 1]
                interleaved[o + 5] = rp.norm[i * 3 + 2]
                interleaved[o + 6] = rp.tan[i * 4]
                interleaved[o + 7] = rp.tan[i * 4 + 1]
                interleaved[o + 8] = rp.tan[i * 4 + 2]
                interleaved[o + 9] = rp.tan[i * 4 + 3]
                interleaved[o + 10] = rp.uv[i * 2]
                interleaved[o + 11] = rp.uv[i * 2 + 1]
            }

            val vboIds = IntArray(1)
            GLES20.glGenBuffers(1, vboIds, 0)
            val vboBuf = interleaved.toDirectFloatBuffer()
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboIds[0])
            GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, interleaved.size * 4, vboBuf, GLES20.GL_STATIC_DRAW)
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)

            var iboId = 0
            var indexCount = 0
            if (rp.indices != null && rp.indices.isNotEmpty()) {
                val iboIds = IntArray(1)
                GLES20.glGenBuffers(1, iboIds, 0)
                val iboBuf = rp.indices.toDirectShortBuffer()
                GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, iboIds[0])
                GLES20.glBufferData(GLES20.GL_ELEMENT_ARRAY_BUFFER, rp.indices.size * 2, iboBuf, GLES20.GL_STATIC_DRAW)
                GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
                iboId = iboIds[0]
                indexCount = rp.indices.size
            }

            GltfPrimitive(
                vboId = vboIds[0],
                iboId = iboId,
                indexCount = indexCount,
                vertexCount = count,
                textureId = rp.mat.baseTexId,
                normalTextureId = rp.mat.normalTexId,
                mrTextureId = rp.mat.mrTexId,
                tintR = rp.mat.r,
                tintG = rp.mat.g,
                tintB = rp.mat.b,
                metallicFactor = rp.mat.metallicFactor,
                roughnessFactor = rp.mat.roughnessFactor,
                alphaCutoff = rp.mat.alphaCutoff,
                useTexture = rp.mat.baseTexId != 0,
                useNormalMap = rp.mat.normalTexId != 0 && rp.hasTangents,
                useMrMap = rp.mat.mrTexId != 0,
                doubleSided = rp.mat.doubleSided
            )
        }

        return LoadedGltfModel(
            primitives = glPrims,
            textureIds = uploadedTexIds,
            width = spanX * scale,
            height = spanY * scale,
            depth = spanZ * scale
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

private fun FloatArray.toDirectFloatBuffer(): FloatBuffer =
    ByteBuffer.allocateDirect(size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(this@toDirectFloatBuffer)
            position(0)
        }

private fun ShortArray.toDirectShortBuffer(): ShortBuffer =
    ByteBuffer.allocateDirect(size * 2)
        .order(ByteOrder.nativeOrder())
        .asShortBuffer()
        .apply {
            put(this@toDirectShortBuffer)
            position(0)
        }
