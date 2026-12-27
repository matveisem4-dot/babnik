package com.example.lastfront.engine.graphics

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MeshBuilder {
    private val vertexData = ArrayList<Float>()
    private val indexData = ArrayList<Short>()
    private var currentIndex = 0

    fun addVertex(
        x: Float, y: Float, z: Float,
        nx: Float, ny: Float, nz: Float,
        r: Float, g: Float, b: Float, a: Float = 1.0f
    ) {
        vertexData.add(x)
        vertexData.add(y)
        vertexData.add(z)
        vertexData.add(nx)
        vertexData.add(ny)
        vertexData.add(nz)
        vertexData.add(r)
        vertexData.add(g)
        vertexData.add(b)
        vertexData.add(a)
    }

    fun addTriangleIndices(i1: Int, i2: Int, i3: Int) {
        indexData.add(i1.toShort())
        indexData.add(i2.toShort())
        indexData.add(i3.toShort())
    }

    fun addBox(
        cx: Float, cy: Float, cz: Float,
        w: Float, h: Float, d: Float,
        r: Float, g: Float, b: Float, a: Float = 1.0f
    ): MeshBuilder {
        val hw = w * 0.5f
        val hh = h * 0.5f
        val hd = d * 0.5f

        // Front Face (+Z)
        addQuad(
            cx - hw, cy - hh, cz + hd,
            cx + hw, cy - hh, cz + hd,
            cx + hw, cy + hh, cz + hd,
            cx - hw, cy + hh, cz + hd,
            0f, 0f, 1f,
            r, g, b, a
        )

        // Back Face (-Z)
        addQuad(
            cx + hw, cy - hh, cz - hd,
            cx - hw, cy - hh, cz - hd,
            cx - hw, cy + hh, cz - hd,
            cx + hw, cy + hh, cz - hd,
            0f, 0f, -1f,
            r * 0.85f, g * 0.85f, b * 0.85f, a
        )

        // Top Face (+Y)
        addQuad(
            cx - hw, cy + hh, cz + hd,
            cx + hw, cy + hh, cz + hd,
            cx + hw, cy + hh, cz - hd,
            cx - hw, cy + hh, cz - hd,
            0f, 1f, 0f,
            r * 1.15f, g * 1.15f, b * 1.15f, a
        )

        // Bottom Face (-Y)
        addQuad(
            cx - hw, cy - hh, cz - hd,
            cx + hw, cy - hh, cz - hd,
            cx + hw, cy - hh, cz + hd,
            cx - hw, cy - hh, cz + hd,
            0f, -1f, 0f,
            r * 0.6f, g * 0.6f, b * 0.6f, a
        )

        // Right Face (+X)
        addQuad(
            cx + hw, cy - hh, cz + hd,
            cx + hw, cy - hh, cz - hd,
            cx + hw, cy + hh, cz - hd,
            cx + hw, cy + hh, cz + hd,
            1f, 0f, 0f,
            r * 0.95f, g * 0.95f, b * 0.95f, a
        )

        // Left Face (-X)
        addQuad(
            cx - hw, cy - hh, cz - hd,
            cx - hw, cy - hh, cz + hd,
            cx - hw, cy + hh, cz + hd,
            cx - hw, cy + hh, cz - hd,
            -1f, 0f, 0f,
            r * 0.75f, g * 0.75f, b * 0.75f, a
        )

        return this
    }

    fun addQuad(
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        x4: Float, y4: Float, z4: Float,
        nx: Float, ny: Float, nz: Float,
        r: Float, g: Float, b: Float, a: Float = 1.0f
    ): MeshBuilder {
        val startIdx = currentIndex
        val cr = r.coerceIn(0f, 1f)
        val cg = g.coerceIn(0f, 1f)
        val cb = b.coerceIn(0f, 1f)

        addVertex(x1, y1, z1, nx, ny, nz, cr, cg, cb, a)
        addVertex(x2, y2, z2, nx, ny, nz, cr, cg, cb, a)
        addVertex(x3, y3, z3, nx, ny, nz, cr, cg, cb, a)
        addVertex(x4, y4, z4, nx, ny, nz, cr, cg, cb, a)

        addTriangleIndices(startIdx, startIdx + 1, startIdx + 2)
        addTriangleIndices(startIdx, startIdx + 2, startIdx + 3)

        currentIndex += 4
        return this
    }

    fun addCylinder(
        cx: Float, cy: Float, cz: Float,
        radius: Float, height: Float,
        segments: Int = 10,
        r: Float, g: Float, b: Float, a: Float = 1.0f,
        axis: Char = 'Y'
    ): MeshBuilder {
        val halfH = height * 0.5f
        val step = (2.0 * PI / segments).toFloat()

        for (i in 0 until segments) {
            val angle1 = i * step
            val angle2 = (i + 1) * step
            val cos1 = cos(angle1)
            val sin1 = sin(angle1)
            val cos2 = cos(angle2)
            val sin2 = sin(angle2)

            when (axis) {
                'Y' -> {
                    val p1x = cx + radius * cos1; val p1z = cz + radius * sin1
                    val p2x = cx + radius * cos2; val p2z = cz + radius * sin2

                    // Side quad
                    val n1x = cos1; val n1z = sin1
                    val n2x = cos2; val n2z = sin2
                    val avgNx = (n1x + n2x) * 0.5f
                    val avgNz = (n1z + n2z) * 0.5f

                    addQuad(
                        p1x, cy - halfH, p1z,
                        p2x, cy - halfH, p2z,
                        p2x, cy + halfH, p2z,
                        p1x, cy + halfH, p1z,
                        avgNx, 0f, avgNz,
                        r, g, b, a
                    )

                    // Top cap
                    val start = currentIndex
                    addVertex(cx, cy + halfH, cz, 0f, 1f, 0f, r * 1.1f, g * 1.1f, b * 1.1f, a)
                    addVertex(p1x, cy + halfH, p1z, 0f, 1f, 0f, r * 1.1f, g * 1.1f, b * 1.1f, a)
                    addVertex(p2x, cy + halfH, p2z, 0f, 1f, 0f, r * 1.1f, g * 1.1f, b * 1.1f, a)
                    addTriangleIndices(start, start + 1, start + 2)
                    currentIndex += 3
                }
                'Z' -> {
                    val p1x = cx + radius * cos1; val p1y = cy + radius * sin1
                    val p2x = cx + radius * cos2; val p2y = cy + radius * sin2

                    addQuad(
                        p1x, p1y, cz - halfH,
                        p2x, p2y, cz - halfH,
                        p2x, p2y, cz + halfH,
                        p1x, p1y, cz + halfH,
                        (cos1 + cos2) * 0.5f, (sin1 + sin2) * 0.5f, 0f,
                        r, g, b, a
                    )
                }
                'X' -> {
                    val p1y = cy + radius * cos1; val p1z = cz + radius * sin1
                    val p2y = cy + radius * cos2; val p2z = cz + radius * sin2

                    addQuad(
                        cx - halfH, p1y, p1z,
                        cx + halfH, p1y, p1z,
                        cx + halfH, p2y, p2z,
                        cx - halfH, p2y, p2z,
                        0f, (cos1 + cos2) * 0.5f, (sin1 + sin2) * 0.5f,
                        r, g, b, a
                    )
                }
            }
        }
        return this
    }

    fun addCone(
        cx: Float, cy: Float, cz: Float,
        radius: Float, height: Float,
        segments: Int = 8,
        r: Float, g: Float, b: Float, a: Float = 1.0f
    ): MeshBuilder {
        val step = (2.0 * PI / segments).toFloat()
        val apexY = cy + height
        for (i in 0 until segments) {
            val a1 = i * step
            val a2 = (i + 1) * step
            val x1 = cx + radius * cos(a1)
            val z1 = cz + radius * sin(a1)
            val x2 = cx + radius * cos(a2)
            val z2 = cz + radius * sin(a2)

            val start = currentIndex
            addVertex(cx, apexY, cz, 0f, 0.7f, 0.7f, r, g, b, a)
            addVertex(x1, cy, z1, cos(a1), 0.3f, sin(a1), r * 0.8f, g * 0.8f, b * 0.8f, a)
            addVertex(x2, cy, z2, cos(a2), 0.3f, sin(a2), r * 0.8f, g * 0.8f, b * 0.8f, a)
            addTriangleIndices(start, start + 1, start + 2)
            currentIndex += 3
        }
        return this
    }

    fun addHemisphere(
        cx: Float, cy: Float, cz: Float,
        radius: Float,
        segments: Int = 8,
        rings: Int = 4,
        r: Float, g: Float, b: Float, a: Float = 1.0f
    ): MeshBuilder {
        val stepS = (2.0 * PI / segments).toFloat()
        val stepR = ((PI * 0.5) / rings).toFloat()

        for (ring in 0 until rings) {
            val phi1 = ring * stepR
            val phi2 = (ring + 1) * stepR
            val y1 = cy + radius * sin(phi1)
            val y2 = cy + radius * sin(phi2)
            val r1 = radius * cos(phi1)
            val r2 = radius * cos(phi2)

            for (seg in 0 until segments) {
                val a1 = seg * stepS
                val a2 = (seg + 1) * stepS

                val x11 = cx + r1 * cos(a1); val z11 = cz + r1 * sin(a1)
                val x12 = cx + r1 * cos(a2); val z12 = cz + r1 * sin(a2)
                val x21 = cx + r2 * cos(a1); val z21 = cz + r2 * sin(a1)
                val x22 = cx + r2 * cos(a2); val z22 = cz + r2 * sin(a2)

                val nx = cos(a1) * cos(phi1)
                val ny = sin(phi1)
                val nz = sin(a1) * cos(phi1)

                addQuad(
                    x11, y1, z11,
                    x12, y1, z12,
                    x22, y2, z22,
                    x21, y2, z21,
                    nx, ny, nz,
                    r, g, b, a
                )
            }
        }
        return this
    }

    /**
     * Smooth UV ellipsoid with per-vertex outward normals for organic heads, faces, shoulders, sandbags, and hats.
     */
    fun addEllipsoid(
        cx: Float, cy: Float, cz: Float,
        rx: Float, ry: Float, rz: Float,
        segments: Int = 14,
        rings: Int = 9,
        r: Float, g: Float, b: Float, a: Float = 1.0f,
        bottomShade: Float = 0.78f
    ): MeshBuilder {
        val stepS = (2.0 * PI / segments).toFloat()
        val stepR = (PI / rings).toFloat()

        for (ring in 0 until rings) {
            val phi1 = (-PI * 0.5).toFloat() + ring * stepR
            val phi2 = (-PI * 0.5).toFloat() + (ring + 1) * stepR
            val c1 = cos(phi1); val s1 = sin(phi1)
            val c2 = cos(phi2); val s2 = sin(phi2)
            val shade1 = bottomShade + (1f - bottomShade) * ((s1 + 1f) * 0.5f)
            val shade2 = bottomShade + (1f - bottomShade) * ((s2 + 1f) * 0.5f)

            for (seg in 0 until segments) {
                val a1 = seg * stepS
                val a2 = (seg + 1) * stepS
                val ca1 = cos(a1); val sa1 = sin(a1)
                val ca2 = cos(a2); val sa2 = sin(a2)

                val p11x = cx + rx * c1 * ca1; val p11y = cy + ry * s1; val p11z = cz + rz * c1 * sa1
                val p12x = cx + rx * c1 * ca2; val p12y = cy + ry * s1; val p12z = cz + rz * c1 * sa2
                val p22x = cx + rx * c2 * ca2; val p22y = cy + ry * s2; val p22z = cz + rz * c2 * sa2
                val p21x = cx + rx * c2 * ca1; val p21y = cy + ry * s2; val p21z = cz + rz * c2 * sa1

                val n11x = c1 * ca1 / rx; val n11y = s1 / ry; val n11z = c1 * sa1 / rz
                val n11l = kotlin.math.sqrt(n11x * n11x + n11y * n11y + n11z * n11z).coerceAtLeast(0.0001f)
                val n12x = c1 * ca2 / rx; val n12y = s1 / ry; val n12z = c1 * sa2 / rz
                val n12l = kotlin.math.sqrt(n12x * n12x + n12y * n12y + n12z * n12z).coerceAtLeast(0.0001f)
                val n22x = c2 * ca2 / rx; val n22y = s2 / ry; val n22z = c2 * sa2 / rz
                val n22l = kotlin.math.sqrt(n22x * n22x + n22y * n22y + n22z * n22z).coerceAtLeast(0.0001f)
                val n21x = c2 * ca1 / rx; val n21y = s2 / ry; val n21z = c2 * sa1 / rz
                val n21l = kotlin.math.sqrt(n21x * n21x + n21y * n21y + n21z * n21z).coerceAtLeast(0.0001f)

                val start = currentIndex
                // Counter-clockwise outward winding matching GL_BACK culling
                addVertex(p11x, p11y, p11z, n11x / n11l, n11y / n11l, n11z / n11l, (r * shade1).coerceIn(0f, 1f), (g * shade1).coerceIn(0f, 1f), (b * shade1).coerceIn(0f, 1f), a)
                addVertex(p21x, p21y, p21z, n21x / n21l, n21y / n21l, n21z / n21l, (r * shade2).coerceIn(0f, 1f), (g * shade2).coerceIn(0f, 1f), (b * shade2).coerceIn(0f, 1f), a)
                addVertex(p22x, p22y, p22z, n22x / n22l, n22y / n22l, n22z / n22l, (r * shade2).coerceIn(0f, 1f), (g * shade2).coerceIn(0f, 1f), (b * shade2).coerceIn(0f, 1f), a)
                addVertex(p12x, p12y, p12z, n12x / n12l, n12y / n12l, n12z / n12l, (r * shade1).coerceIn(0f, 1f), (g * shade1).coerceIn(0f, 1f), (b * shade1).coerceIn(0f, 1f), a)
                addTriangleIndices(start, start + 1, start + 2)
                addTriangleIndices(start, start + 2, start + 3)
                currentIndex += 4
            }
        }
        return this
    }

    /**
     * Smooth tapered vertical cylinder (frustum) with smooth per-vertex normals for natural torsos, limbs, boots, and flared helmets.
     */
    fun addTaperedCylinder(
        cx: Float, cy: Float, cz: Float,
        bottomRadius: Float, topRadius: Float, height: Float,
        segments: Int = 12,
        r: Float, g: Float, b: Float, a: Float = 1.0f,
        scaleZ: Float = 1.0f,
        capTop: Boolean = true,
        capBottom: Boolean = true
    ): MeshBuilder {
        val halfH = height * 0.5f
        val yBot = cy - halfH
        val yTop = cy + halfH
        val step = (2.0 * PI / segments).toFloat()
        val slope = (bottomRadius - topRadius) / height.coerceAtLeast(0.001f)

        for (i in 0 until segments) {
            val a1 = i * step
            val a2 = (i + 1) * step
            val ca1 = cos(a1); val sa1 = sin(a1)
            val ca2 = cos(a2); val sa2 = sin(a2)

            val b1x = cx + bottomRadius * ca1; val b1z = cz + bottomRadius * sa1 * scaleZ
            val b2x = cx + bottomRadius * ca2; val b2z = cz + bottomRadius * sa2 * scaleZ
            val t1x = cx + topRadius * ca1; val t1z = cz + topRadius * sa1 * scaleZ
            val t2x = cx + topRadius * ca2; val t2z = cz + topRadius * sa2 * scaleZ

            val n1l = kotlin.math.sqrt(ca1 * ca1 + slope * slope + (sa1 / scaleZ) * (sa1 / scaleZ)).coerceAtLeast(0.001f)
            val n2l = kotlin.math.sqrt(ca2 * ca2 + slope * slope + (sa2 / scaleZ) * (sa2 / scaleZ)).coerceAtLeast(0.001f)

            val start = currentIndex
            addVertex(b1x, yBot, b1z, ca1 / n1l, slope / n1l, (sa1 / scaleZ) / n1l, (r * 0.88f).coerceIn(0f, 1f), (g * 0.88f).coerceIn(0f, 1f), (b * 0.88f).coerceIn(0f, 1f), a)
            addVertex(b2x, yBot, b2z, ca2 / n2l, slope / n2l, (sa2 / scaleZ) / n2l, (r * 0.88f).coerceIn(0f, 1f), (g * 0.88f).coerceIn(0f, 1f), (b * 0.88f).coerceIn(0f, 1f), a)
            addVertex(t2x, yTop, t2z, ca2 / n2l, slope / n2l, (sa2 / scaleZ) / n2l, (r * 1.06f).coerceIn(0f, 1f), (g * 1.06f).coerceIn(0f, 1f), (b * 1.06f).coerceIn(0f, 1f), a)
            addVertex(t1x, yTop, t1z, ca1 / n1l, slope / n1l, (sa1 / scaleZ) / n1l, (r * 1.06f).coerceIn(0f, 1f), (g * 1.06f).coerceIn(0f, 1f), (b * 1.06f).coerceIn(0f, 1f), a)
            addTriangleIndices(start, start + 2, start + 1)
            addTriangleIndices(start, start + 3, start + 2)
            currentIndex += 4

            if (capTop && topRadius > 0.001f) {
                val cap = currentIndex
                addVertex(cx, yTop, cz, 0f, 1f, 0f, (r * 1.1f).coerceIn(0f, 1f), (g * 1.1f).coerceIn(0f, 1f), (b * 1.1f).coerceIn(0f, 1f), a)
                addVertex(t1x, yTop, t1z, 0f, 1f, 0f, (r * 1.08f).coerceIn(0f, 1f), (g * 1.08f).coerceIn(0f, 1f), (b * 1.08f).coerceIn(0f, 1f), a)
                addVertex(t2x, yTop, t2z, 0f, 1f, 0f, (r * 1.08f).coerceIn(0f, 1f), (g * 1.08f).coerceIn(0f, 1f), (b * 1.08f).coerceIn(0f, 1f), a)
                addTriangleIndices(cap, cap + 2, cap + 1)
                currentIndex += 3
            }
            if (capBottom && bottomRadius > 0.001f) {
                val cap = currentIndex
                addVertex(cx, yBot, cz, 0f, -1f, 0f, (r * 0.65f).coerceIn(0f, 1f), (g * 0.65f).coerceIn(0f, 1f), (b * 0.65f).coerceIn(0f, 1f), a)
                addVertex(b2x, yBot, b2z, 0f, -1f, 0f, (r * 0.65f).coerceIn(0f, 1f), (g * 0.65f).coerceIn(0f, 1f), (b * 0.65f).coerceIn(0f, 1f), a)
                addVertex(b1x, yBot, b1z, 0f, -1f, 0f, (r * 0.65f).coerceIn(0f, 1f), (g * 0.65f).coerceIn(0f, 1f), (b * 0.65f).coerceIn(0f, 1f), a)
                addTriangleIndices(cap, cap + 2, cap + 1)
                currentIndex += 3
            }
        }
        return this
    }

    fun build(): Mesh {
        val vertexBuffer = ByteBuffer.allocateDirect(vertexData.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
        for (f in vertexData) {
            vertexBuffer.put(f)
        }
        vertexBuffer.position(0)

        val indexBuffer = ByteBuffer.allocateDirect(indexData.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
        for (s in indexData) {
            indexBuffer.put(s)
        }
        indexBuffer.position(0)

        return Mesh(
            vertexBuffer = vertexBuffer,
            indexBuffer = indexBuffer,
            vertexCount = vertexData.size / 10,
            indexCount = indexData.size
        )
    }
}
