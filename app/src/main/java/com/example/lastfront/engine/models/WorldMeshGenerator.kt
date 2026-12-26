package com.example.lastfront.engine.models

import com.example.lastfront.engine.graphics.Mesh
import com.example.lastfront.engine.graphics.MeshBuilder

object WorldMeshGenerator {

    /**
     * Builds a destroyed brick cottage ruin with broken walls and charred rafters
     */
    fun buildDestroyedHouse(): Mesh {
        val b = MeshBuilder()

        val rw = 0.44f; val rg = 0.22f; val rb = 0.18f // Brick red
        val tw = 0.18f; val tg = 0.14f; val tb = 0.12f // Charred timber

        // Back Wall (partially standing)
        b.addBox(0f, 1.8f, -3.0f, 6.0f, 3.6f, 0.4f, rw, rg, rb)

        // Left Wall with broken window opening
        b.addBox(-3.0f, 1.2f, -1.0f, 0.4f, 2.4f, 4.0f, rw, rg, rb)
        b.addBox(-3.0f, 2.6f, -2.2f, 0.4f, 0.8f, 1.6f, rw * 0.9f, rg * 0.9f, rb * 0.9f)

        // Right Wall (shorter ruin)
        b.addBox(3.0f, 0.9f, -1.5f, 0.4f, 1.8f, 3.0f, rw, rg, rb)

        // Front Wall rubble & doorway remnants
        b.addBox(-2.0f, 0.6f, 1.0f, 2.0f, 1.2f, 0.4f, rw, rg, rb)
        b.addBox(2.2f, 0.7f, 1.0f, 1.6f, 1.4f, 0.4f, rw, rg, rb)

        // Brick Rubble piles on ground
        b.addBox(-1.0f, 0.25f, -0.5f, 2.4f, 0.5f, 2.2f, rw * 0.8f, rg * 0.8f, rb * 0.8f)
        b.addBox(1.5f, 0.20f, -1.8f, 1.8f, 0.4f, 1.8f, rw * 0.75f, rg * 0.75f, rb * 0.75f)

        // Angled Charred Beams / Rafters fallen from ceiling
        b.addBox(0.2f, 1.4f, -1.2f, 0.16f, 0.16f, 4.2f, tw, tg, tb)
        b.addBox(-1.2f, 1.1f, -0.8f, 0.14f, 0.14f, 3.6f, tw * 1.1f, tg * 1.1f, tb * 1.1f)

        return b.build()
    }

    /**
     * Builds realistic Pine Tree with brown trunk and 3 layered needle cones
     */
    fun buildPineTree(): Mesh {
        val b = MeshBuilder()

        // Tapered bark trunk
        b.addTaperedCylinder(0f, 2.5f, 0f, 0.28f, 0.14f, 5.0f, 10, 0.25f, 0.16f, 0.10f)
        // Exposed roots at base
        b.addEllipsoid(-0.24f, 0.14f, 0.10f, 0.18f, 0.14f, 0.14f, 6, 4, 0.22f, 0.14f, 0.09f)
        b.addEllipsoid(0.22f, 0.14f, -0.14f, 0.18f, 0.14f, 0.14f, 6, 4, 0.22f, 0.14f, 0.09f)

        // 4 full layered needle tiers
        b.addCone(0f, 1.5f, 0f, 2.15f, 2.4f, 11, 0.12f, 0.23f, 0.11f)
        b.addCone(0f, 2.9f, 0f, 1.72f, 2.3f, 11, 0.14f, 0.26f, 0.13f)
        b.addCone(0f, 4.2f, 0f, 1.28f, 2.1f, 10, 0.16f, 0.29f, 0.15f)
        b.addCone(0f, 5.3f, 0f, 0.80f, 1.8f, 9, 0.19f, 0.33f, 0.17f)

        return b.build()
    }

    /**
     * Builds reinforced concrete WW2 Bunker / Pillbox with machine gun slit
     */
    fun buildBunker(): Mesh {
        val b = MeshBuilder()
        val cr = 0.38f; val cg = 0.39f; val cb = 0.37f // Concrete gray

        // Lower Base Wall
        b.addBox(0f, 0.7f, 0f, 5.0f, 1.4f, 4.0f, cr, cg, cb)

        // Upper Roof Slab (heavy overhang)
        b.addBox(0f, 2.1f, -0.1f, 5.4f, 0.7f, 4.4f, cr * 1.1f, cg * 1.1f, cb * 1.1f)

        // Left & Right front pillbox supports leaving central firing slit
        b.addBox(-1.8f, 1.55f, 1.9f, 1.4f, 0.5f, 0.5f, cr * 0.9f, cg * 0.9f, cb * 0.9f)
        b.addBox(1.8f, 1.55f, 1.9f, 1.4f, 0.5f, 0.5f, cr * 0.9f, cg * 0.9f, cb * 0.9f)

        // Steel Machine Gun Barrel protruding from embrasure
        b.addCylinder(0f, 1.55f, 2.4f, 0.04f, 0.9f, 8, 0.15f, 0.16f, 0.17f, axis = 'Z')

        return b.build()
    }

    /**
     * Builds Czech Hedgehog anti-tank steel obstacle
     */
    fun buildCzechHedgehog(): Mesh {
        val b = MeshBuilder()
        val sr = 0.25f; val sg = 0.24f; val sb = 0.23f // Rusted dark steel

        // 3 crossed I-beams
        b.addBox(0f, 0.8f, 0f, 0.16f, 1.8f, 0.16f, sr, sg, sb)
        b.addBox(0f, 0.8f, 0f, 1.8f, 0.16f, 0.16f, sr * 0.9f, sg * 0.9f, sb * 0.9f)
        b.addBox(0f, 0.8f, 0f, 0.16f, 0.16f, 1.8f, sr * 1.1f, sg * 1.1f, sb * 1.1f)

        return b.build()
    }

    /**
     * Builds layered Sandbag Barricade
     */
    fun buildSandbagWall(): Mesh {
        val b = MeshBuilder()
        val br = 0.48f; val bg = 0.43f; val bb = 0.33f // Burlap tan

        // Row 1 (4 plump rounded bags)
        for (i in 0..3) {
            b.addEllipsoid(-1.05f + i * 0.70f, 0.20f, 0f, 0.40f, 0.22f, 0.34f, 10, 6, br * (0.94f + (i % 2) * 0.08f), bg * (0.94f + (i % 2) * 0.08f), bb)
        }
        // Row 2 (3 staggered rounded bags)
        for (i in 0..2) {
            b.addEllipsoid(-0.72f + i * 0.72f, 0.54f, 0f, 0.42f, 0.21f, 0.32f, 10, 6, br * 0.96f, bg * 0.96f, bb * 0.96f)
        }
        // Row 3 (3 top rounded bags)
        for (i in 0..2) {
            b.addEllipsoid(-0.68f + i * 0.68f, 0.85f, 0f, 0.38f, 0.19f, 0.30f, 10, 6, br * 1.04f, bg * 1.04f, bb * 1.02f)
        }

        return b.build()
    }

    /**
     * Builds WW2 Tank (Soviet T-34-85 or German Tiger I)
     */
    fun buildTank(isSoviet: Boolean): Mesh {
        val b = MeshBuilder()

        val (tr, tg, tb) = if (isSoviet) {
            Triple(0.24f, 0.30f, 0.18f) // Soviet 4BO Dark Olive
        } else {
            Triple(0.38f, 0.36f, 0.28f) // German Dunkelgelb Dark Yellow
        }

        val trackColor = 0.15f

        // Tracks / Treads (Left and Right)
        b.addBox(-1.4f, 0.45f, 0f, 0.55f, 0.85f, 5.6f, trackColor, trackColor, trackColor)
        b.addBox(1.4f, 0.45f, 0f, 0.55f, 0.85f, 5.6f, trackColor, trackColor, trackColor)

        // Road wheels along sides
        for (i in -2..2) {
            val wz = i * 1.1f
            b.addCylinder(-1.42f, 0.42f, wz, 0.36f, 0.56f, 10, 0.20f, 0.21f, 0.22f, axis = 'X')
            b.addCylinder(1.42f, 0.42f, wz, 0.36f, 0.56f, 10, 0.20f, 0.21f, 0.22f, axis = 'X')
        }

        // Main Hull
        if (isSoviet) {
            // T-34 Sloped Hull
            b.addBox(0f, 0.95f, 0f, 2.4f, 0.70f, 5.4f, tr, tg, tb)
            b.addBox(0f, 1.25f, -0.6f, 2.2f, 0.45f, 3.8f, tr * 1.05f, tg * 1.05f, tb * 1.05f)
            // External cylindrical fuel drums on rear
            b.addCylinder(-0.85f, 1.2f, 2.6f, 0.22f, 0.8f, 8, tr * 0.9f, tg * 0.9f, tb * 0.9f, axis = 'X')
            b.addCylinder(0.85f, 1.2f, 2.6f, 0.22f, 0.8f, 8, tr * 0.9f, tg * 0.9f, tb * 0.9f, axis = 'X')

            // Rounded Turret
            b.addHemisphere(0f, 1.55f, -0.4f, 1.05f, 12, 6, tr, tg, tb)
            b.addBox(0f, 1.6f, -0.4f, 1.9f, 0.6f, 2.2f, tr, tg, tb)

            // Long 85mm ZiS-S-53 Cannon Barrel
            b.addCylinder(0f, 1.62f, -2.8f, 0.09f, 3.6f, 10, 0.16f, 0.17f, 0.18f, axis = 'Z')
            // Mantlet collar
            b.addCylinder(0f, 1.62f, -1.3f, 0.22f, 0.5f, 10, tr * 0.85f, tg * 0.85f, tb * 0.85f, axis = 'Z')
        } else {
            // Tiger I Heavy Boxy Hull
            b.addBox(0f, 1.05f, 0f, 2.6f, 0.90f, 5.6f, tr, tg, tb)
            b.addBox(0f, 1.45f, 0f, 2.4f, 0.45f, 4.8f, tr * 1.05f, tg * 1.05f, tb * 1.05f)

            // Thick Horseshoe Turret
            b.addBox(0f, 1.9f, -0.2f, 2.1f, 0.75f, 2.4f, tr, tg, tb)
            b.addCylinder(0f, 1.9f, 0.7f, 0.95f, 0.75f, 12, tr, tg, tb, axis = 'Y')

            // Heavy 88mm KwK 36 Cannon
            b.addCylinder(0f, 1.9f, -3.2f, 0.11f, 4.4f, 10, 0.16f, 0.17f, 0.18f, axis = 'Z')
            // Double-baffle muzzle brake at tip
            b.addCylinder(0f, 1.9f, -5.35f, 0.19f, 0.35f, 10, 0.20f, 0.21f, 0.22f, axis = 'Z')
        }

        return b.build()
    }

    /**
     * Builds flat/tiled terrain mesh with ground vertex variations
     */
    fun buildTerrainPlane(
        width: Float,
        length: Float,
        r: Float = 0.28f,
        g: Float = 0.25f,
        b: Float = 0.18f
    ): Mesh {
        val builder = MeshBuilder()
        val halfW = width * 0.5f
        val halfL = length * 0.5f
        val segs = 56
        val stepX = width / segs
        val stepZ = length / segs

        fun sampleHeight(x: Float, z: Float): Float {
            // Keep broad playable valley flat (y=0) so buildings/characters never float, then rise into sweeping hills
            val dist = kotlin.math.sqrt(x * x + z * z)
            if (dist < 165f) return 0f
            val blend = ((dist - 165f) / 105f).coerceIn(0f, 1f)
            val hill = (kotlin.math.sin(x * 0.032f) * kotlin.math.cos(z * 0.028f) * 16.0f +
                kotlin.math.sin((x - z) * 0.021f) * 8.5f + 3.2f).coerceAtLeast(0f)
            return hill * blend * blend
        }

        for (ix in 0 until segs) {
            val x1 = -halfW + ix * stepX
            val x2 = x1 + stepX
            for (iz in 0 until segs) {
                val z1 = -halfL + iz * stepZ
                val z2 = z1 + stepZ
                val h11 = sampleHeight(x1, z2)
                val h21 = sampleHeight(x2, z2)
                val h22 = sampleHeight(x2, z1)
                val h12 = sampleHeight(x1, z1)

                val cx = (x1 + x2) * 0.5f
                val cz = (z1 + z2) * 0.5f
                val isMainRoad = kotlin.math.abs(cx - kotlin.math.sin(cz * 0.032f) * 8.0f) < 4.8f
                val isCrossRoad = kotlin.math.abs(cz - kotlin.math.sin(cx * 0.030f) * 6.5f) < 4.0f
                val isDirtRoad = isMainRoad || isCrossRoad
                val patch = ((kotlin.math.sin(cx * 0.11f) * kotlin.math.cos(cz * 0.09f)) * 0.05f)
                val cr = if (isDirtRoad) r * 1.22f + patch else r * 0.86f + patch
                val cg = if (isDirtRoad) g * 1.07f + patch else g * 1.04f + patch
                val cb = if (isDirtRoad) b * 0.88f + patch else b * 0.78f + patch

                // Approximate smooth surface normal from neighboring elevation differences
                val dx = (h21 - h11) / stepX
                val dz = (h12 - h11) / stepZ
                val len = kotlin.math.sqrt(dx * dx + 1f + dz * dz).coerceAtLeast(0.001f)
                builder.addQuad(
                    x1, h11, z2,
                    x2, h21, z2,
                    x2, h22, z1,
                    x1, h12, z1,
                    -dx / len, 1f / len, -dz / len,
                    cr, cg, cb
                )
            }
        }
        return builder.build()
    }

    /**
     * Builds atmospheric sky dome hemisphere for RDR1-style sky gradient, sun, clouds and stars
     */
    fun buildSkyDome(radius: Float = 620f): Mesh {
        val b = MeshBuilder()
        val segments = 20
        val rings = 10
        val stepS = (2.0 * kotlin.math.PI / segments).toFloat()
        val stepR = ((kotlin.math.PI * 0.55) / rings).toFloat()
        for (ring in 0 until rings) {
            val phi1 = -0.10f + ring * stepR
            val phi2 = -0.10f + (ring + 1) * stepR
            val y1 = radius * kotlin.math.sin(phi1)
            val y2 = radius * kotlin.math.sin(phi2)
            val r1 = radius * kotlin.math.cos(phi1)
            val r2 = radius * kotlin.math.cos(phi2)
            for (seg in 0 until segments) {
                val a1 = seg * stepS
                val a2 = (seg + 1) * stepS
                // Winding reversed so inside faces are visible
                b.addQuad(
                    r1 * kotlin.math.cos(a2), y1, r1 * kotlin.math.sin(a2),
                    r1 * kotlin.math.cos(a1), y1, r1 * kotlin.math.sin(a1),
                    r2 * kotlin.math.cos(a1), y2, r2 * kotlin.math.sin(a1),
                    r2 * kotlin.math.cos(a2), y2, r2 * kotlin.math.sin(a2),
                    0f, -1f, 0f,
                    1f, 1f, 1f, 1f
                )
            }
        }
        return b.build()
    }

    /**
     * Builds soft dark contact shadow quad drawn under characters, vehicles and props
     */
    fun buildContactShadow(): Mesh {
        val b = MeshBuilder()
        val segs = 12
        val step = (2.0 * kotlin.math.PI / segs).toFloat()
        for (i in 0 until segs) {
            val a1 = i * step
            val a2 = (i + 1) * step
            b.addQuad(
                0f, 0.03f, 0f,
                kotlin.math.cos(a1) * 0.65f, 0.03f, kotlin.math.sin(a1) * 0.65f,
                kotlin.math.cos(a2) * 0.65f, 0.03f, kotlin.math.sin(a2) * 0.65f,
                0f, 0.03f, 0f,
                0f, 1f, 0f,
                0.03f, 0.02f, 0.02f, 0.42f
            )
        }
        return b.build()
    }

    /**
     * Builds burning barrel / campfire prop emitting flickering warm firelight
     */
    fun buildCampfireBarrel(): Mesh {
        val b = MeshBuilder()
        // Rusted iron drum
        b.addCylinder(0f, 0.48f, 0f, 0.36f, 0.96f, 10, 0.22f, 0.16f, 0.14f, axis = 'Y')
        // Glowing ember core on top
        b.addCylinder(0f, 0.98f, 0f, 0.28f, 0.08f, 8, 1.0f, 0.52f, 0.12f, axis = 'Y')
        // Stylized flame tongues
        b.addCone(0f, 1.02f, 0f, 0.22f, 0.55f, 6, 1.0f, 0.68f, 0.16f)
        b.addCone(0.08f, 1.02f, 0.05f, 0.14f, 0.42f, 5, 1.0f, 0.40f, 0.08f)
        return b.build()
    }

    /**
     * Builds weathered wooden telegraph pole for authentic RDR1-style frontier roads
     */
    fun buildTelegraphPole(): Mesh {
        val b = MeshBuilder()
        b.addCylinder(0f, 3.2f, 0f, 0.12f, 6.4f, 6, 0.28f, 0.20f, 0.14f, axis = 'Y')
        b.addBox(0f, 5.6f, 0f, 2.2f, 0.14f, 0.14f, 0.24f, 0.17f, 0.12f)
        b.addBox(-0.85f, 5.75f, 0f, 0.10f, 0.18f, 0.10f, 0.65f, 0.72f, 0.74f) // ceramic insulator
        b.addBox(0.85f, 5.75f, 0f, 0.10f, 0.18f, 0.10f, 0.65f, 0.72f, 0.74f)
        return b.build()
    }

    /**
     * Builds open-world merchant stall / shop counter
     */
    fun buildShopStall(): Mesh {
        val b = MeshBuilder()
        // Wooden counter
        b.addBox(0f, 0.55f, 0f, 3.6f, 1.1f, 1.2f, 0.42f, 0.28f, 0.16f)
        // Corner poles
        b.addBox(-1.7f, 1.5f, -0.5f, 0.14f, 3.0f, 0.14f, 0.30f, 0.20f, 0.12f)
        b.addBox(1.7f, 1.5f, -0.5f, 0.14f, 3.0f, 0.14f, 0.30f, 0.20f, 0.12f)
        b.addBox(-1.7f, 1.4f, 0.5f, 0.14f, 2.8f, 0.14f, 0.30f, 0.20f, 0.12f)
        b.addBox(1.7f, 1.4f, 0.5f, 0.14f, 2.8f, 0.14f, 0.30f, 0.20f, 0.12f)
        // Canvas awning roof
        b.addBox(0f, 2.95f, 0f, 4.0f, 0.22f, 2.1f, 0.55f, 0.48f, 0.36f)
        // Supply crates on top
        b.addBox(-0.9f, 1.25f, 0f, 0.6f, 0.35f, 0.5f, 0.28f, 0.34f, 0.22f)
        b.addBox(0.8f, 1.22f, 0.1f, 0.5f, 0.28f, 0.45f, 0.72f, 0.20f, 0.18f) // medkit box
        return b.build()
    }

    /**
     * Builds distant mountain / ridge peak for open-world horizon
     */
    fun buildMountain(radius: Float = 16f, height: Float = 18f): Mesh {
        val b = MeshBuilder()
        b.addCone(0f, 0f, 0f, radius, height, 8, 0.30f, 0.32f, 0.34f)
        // Snow cap
        b.addCone(0f, height * 0.62f, 0f, radius * 0.38f, height * 0.38f, 8, 0.85f, 0.88f, 0.92f)
        return b.build()
    }

    /**
     * Builds abandoned railway station platform & canopy
     */
    fun buildRailwayStation(): Mesh {
        val b = MeshBuilder()
        // Concrete platform
        b.addBox(0f, 0.35f, 0f, 14f, 0.7f, 4.5f, 0.36f, 0.35f, 0.34f)
        // Back wall with doorway gap
        b.addBox(-4.2f, 2.2f, -2.0f, 5.2f, 3.2f, 0.4f, 0.44f, 0.38f, 0.32f)
        b.addBox(4.2f, 2.2f, -2.0f, 5.2f, 3.2f, 0.4f, 0.44f, 0.38f, 0.32f)
        // Overhang roof
        b.addBox(0f, 3.8f, 0f, 14.5f, 0.35f, 5.2f, 0.22f, 0.24f, 0.26f)
        // Steel rails
        b.addBox(0f, 0.08f, 3.2f, 18f, 0.14f, 0.14f, 0.25f, 0.22f, 0.20f)
        b.addBox(0f, 0.08f, 4.6f, 18f, 0.14f, 0.14f, 0.25f, 0.22f, 0.20f)
        return b.build()
    }

    /**
     * Builds a simple soaring bird / wildlife silhouette
     */
    fun buildBird(): Mesh {
        val b = MeshBuilder()
        b.addEllipsoid(0f, 0f, 0f, 0.10f, 0.07f, 0.26f, 8, 5, 0.13f, 0.13f, 0.15f)
        b.addEllipsoid(-0.46f, 0.06f, 0.02f, 0.44f, 0.03f, 0.13f, 8, 4, 0.16f, 0.16f, 0.18f)
        b.addEllipsoid(0.46f, 0.06f, 0.02f, 0.44f, 0.03f, 0.13f, 8, 4, 0.16f, 0.16f, 0.18f)
        return b.build()
    }

    /**
     * Builds rustic wooden split-rail fence for village roads and outposts
     */
    fun buildWoodenFence(): Mesh {
        val b = MeshBuilder()
        val wr = 0.34f; val wg = 0.25f; val wb = 0.16f
        for (px in listOf(-2.4f, 0f, 2.4f)) {
            b.addTaperedCylinder(px, 0.62f, 0f, 0.08f, 0.07f, 1.24f, 6, wr * 0.9f, wg * 0.9f, wb * 0.9f)
        }
        b.addBox(0f, 0.42f, 0f, 5.2f, 0.10f, 0.08f, wr, wg, wb)
        b.addBox(0f, 0.88f, 0f, 5.2f, 0.10f, 0.08f, wr * 1.05f, wg * 1.05f, wb * 1.05f)
        return b.build()
    }

    /**
     * Builds a military supply crate & barrel cluster for outposts and checkpoints
     */
    fun buildSupplyCrates(): Mesh {
        val b = MeshBuilder()
        b.addBox(-0.45f, 0.35f, 0f, 0.95f, 0.70f, 0.75f, 0.38f, 0.30f, 0.19f)
        b.addBox(0.55f, 0.26f, 0.20f, 0.75f, 0.52f, 0.65f, 0.28f, 0.33f, 0.22f)
        b.addTaperedCylinder(0.25f, 0.52f, -0.62f, 0.30f, 0.30f, 1.04f, 10, 0.24f, 0.27f, 0.22f)
        return b.build()
    }

    /**
     * Builds a glowing document/secret crate marker in the 3D world
     */
    fun buildPickupCrate(isSecret: Boolean = false): Mesh {
        val b = MeshBuilder()
        val (r, g, bl) = if (isSecret) Triple(0.88f, 0.68f, 0.22f) else Triple(0.46f, 0.36f, 0.22f)
        b.addBox(0f, 0.28f, 0f, 0.72f, 0.52f, 0.52f, r, g, bl)
        b.addBox(0f, 0.56f, 0f, 0.76f, 0.08f, 0.56f, r * 0.8f, g * 0.8f, bl * 0.8f)
        return b.build()
    }

    /**
     * Builds a rounded forest deer with slender legs, neck, ears and antlers
     */
    fun buildDeer(): Mesh {
        val b = MeshBuilder()
        val r = 0.56f; val g = 0.38f; val bl = 0.24f
        // Body
        b.addEllipsoid(0f, 0.92f, 0f, 0.30f, 0.28f, 0.68f, 10, 6, r, g, bl)
        // Chest lighter patch
        b.addEllipsoid(0f, 0.84f, 0.52f, 0.22f, 0.20f, 0.22f, 8, 5, r * 1.15f, g * 1.12f, bl * 1.10f)
        // Neck & head
        b.addTaperedCylinder(0f, 1.24f, 0.58f, 0.14f, 0.10f, 0.56f, 8, r, g, bl)
        b.addEllipsoid(0f, 1.54f, 0.78f, 0.14f, 0.13f, 0.24f, 8, 5, r * 0.96f, g * 0.96f, bl * 0.96f)
        // White tail
        b.addEllipsoid(0f, 0.96f, -0.72f, 0.09f, 0.11f, 0.12f, 6, 4, 0.86f, 0.82f, 0.74f)
        // Ears
        b.addEllipsoid(-0.14f, 1.66f, 0.66f, 0.04f, 0.10f, 0.06f, 6, 4, r * 0.9f, g * 0.9f, bl * 0.9f)
        b.addEllipsoid(0.14f, 1.66f, 0.66f, 0.04f, 0.10f, 0.06f, 6, 4, r * 0.9f, g * 0.9f, bl * 0.9f)
        // Antlers
        b.addTaperedCylinder(-0.16f, 1.80f, 0.66f, 0.03f, 0.02f, 0.42f, 6, 0.68f, 0.58f, 0.44f)
        b.addTaperedCylinder(0.16f, 1.80f, 0.66f, 0.03f, 0.02f, 0.42f, 6, 0.68f, 0.58f, 0.44f)
        b.addBox(-0.24f, 1.86f, 0.70f, 0.16f, 0.04f, 0.04f, 0.68f, 0.58f, 0.44f)
        b.addBox(0.24f, 1.86f, 0.70f, 0.16f, 0.04f, 0.04f, 0.68f, 0.58f, 0.44f)
        // 4 slender legs
        for ((lx, lz) in listOf(-0.18f to 0.42f, 0.18f to 0.42f, -0.18f to -0.44f, 0.18f to -0.44f)) {
            b.addTaperedCylinder(lx, 0.40f, lz, 0.07f, 0.045f, 0.80f, 6, r * 0.82f, g * 0.82f, bl * 0.82f)
        }
        return b.build()
    }

    /**
     * Builds a sturdy wild boar with snout and tusks
     */
    fun buildBoar(): Mesh {
        val b = MeshBuilder()
        val r = 0.28f; val g = 0.22f; val bl = 0.18f
        b.addEllipsoid(0f, 0.56f, 0f, 0.34f, 0.30f, 0.60f, 10, 6, r, g, bl)
        b.addEllipsoid(0f, 0.60f, 0.56f, 0.22f, 0.21f, 0.26f, 8, 5, r * 0.92f, g * 0.92f, bl * 0.92f)
        // Snout & tusks
        b.addTaperedCylinder(0f, 0.52f, 0.80f, 0.10f, 0.09f, 0.22f, 8, 0.38f, 0.28f, 0.24f)
        b.addTaperedCylinder(-0.10f, 0.56f, 0.84f, 0.03f, 0.01f, 0.18f, 5, 0.88f, 0.85f, 0.74f)
        b.addTaperedCylinder(0.10f, 0.56f, 0.84f, 0.03f, 0.01f, 0.18f, 5, 0.88f, 0.85f, 0.74f)
        // 4 short legs
        for ((lx, lz) in listOf(-0.20f to 0.34f, 0.20f to 0.34f, -0.20f to -0.34f, 0.20f to -0.34f)) {
            b.addTaperedCylinder(lx, 0.22f, lz, 0.075f, 0.055f, 0.44f, 6, r * 0.78f, g * 0.78f, bl * 0.78f)
        }
        return b.build()
    }

    /**
     * Builds a lean grey forest wolf
     */
    fun buildWolf(): Mesh {
        val b = MeshBuilder()
        val r = 0.42f; val g = 0.42f; val bl = 0.44f
        b.addEllipsoid(0f, 0.64f, 0f, 0.22f, 0.22f, 0.56f, 10, 6, r, g, bl)
        b.addEllipsoid(0f, 0.78f, 0.56f, 0.15f, 0.15f, 0.22f, 8, 5, r * 1.06f, g * 1.06f, bl * 1.06f)
        b.addEllipsoid(0f, 0.74f, 0.76f, 0.08f, 0.07f, 0.14f, 6, 4, r * 0.82f, g * 0.82f, bl * 0.82f)
        // Pointed ears
        b.addTaperedCylinder(-0.09f, 0.94f, 0.52f, 0.05f, 0.015f, 0.16f, 5, r * 0.8f, g * 0.8f, bl * 0.8f)
        b.addTaperedCylinder(0.09f, 0.94f, 0.52f, 0.05f, 0.015f, 0.16f, 5, r * 0.8f, g * 0.8f, bl * 0.8f)
        // Bushy tail
        b.addEllipsoid(0f, 0.62f, -0.68f, 0.09f, 0.09f, 0.28f, 6, 4, r * 0.86f, g * 0.86f, bl * 0.86f)
        // 4 legs
        for ((lx, lz) in listOf(-0.14f to 0.34f, 0.14f to 0.34f, -0.14f to -0.34f, 0.14f to -0.34f)) {
            b.addTaperedCylinder(lx, 0.28f, lz, 0.06f, 0.045f, 0.56f, 6, r * 0.88f, g * 0.88f, bl * 0.88f)
        }
        return b.build()
    }

    /**
     * Builds a compact woodland hare with long ears
     */
    fun buildHare(): Mesh {
        val b = MeshBuilder()
        val r = 0.62f; val g = 0.58f; val bl = 0.52f
        b.addEllipsoid(0f, 0.22f, 0f, 0.18f, 0.18f, 0.28f, 8, 5, r, g, bl)
        b.addEllipsoid(0f, 0.34f, 0.24f, 0.11f, 0.11f, 0.13f, 8, 5, r * 1.04f, g * 1.04f, bl * 1.04f)
        b.addEllipsoid(-0.06f, 0.50f, 0.18f, 0.035f, 0.13f, 0.045f, 6, 4, r * 0.92f, g * 0.92f, bl * 0.92f)
        b.addEllipsoid(0.06f, 0.50f, 0.18f, 0.035f, 0.13f, 0.045f, 6, 4, r * 0.92f, g * 0.92f, bl * 0.92f)
        b.addEllipsoid(0f, 0.18f, -0.28f, 0.08f, 0.08f, 0.08f, 6, 4, 0.92f, 0.90f, 0.86f)
        return b.build()
    }

    /**
     * Builds a glowing fiery explosion core mesh scaled dynamically on grenade detonation
     */
    fun buildExplosionSphere(): Mesh {
        val b = MeshBuilder()
        b.addEllipsoid(0f, 0.35f, 0f, 0.72f, 0.72f, 0.72f, 12, 8, 1.0f, 0.52f, 0.10f, 0.88f)
        b.addEllipsoid(0.28f, 0.62f, 0.20f, 0.45f, 0.50f, 0.45f, 10, 6, 1.0f, 0.82f, 0.28f, 0.92f)
        b.addEllipsoid(-0.30f, 0.45f, -0.18f, 0.48f, 0.44f, 0.48f, 10, 6, 0.95f, 0.35f, 0.06f, 0.82f)
        return b.build()
    }

    /**
     * Builds a billowing dark smoke cloud puff for explosions
     */
    fun buildSmokeCloud(): Mesh {
        val b = MeshBuilder()
        b.addEllipsoid(0f, 0.5f, 0f, 0.75f, 0.58f, 0.75f, 10, 6, 0.16f, 0.15f, 0.14f, 0.68f)
        b.addEllipsoid(0.32f, 0.95f, -0.18f, 0.55f, 0.48f, 0.55f, 8, 5, 0.20f, 0.19f, 0.18f, 0.56f)
        return b.build()
    }

    /**
     * Builds a flat expanding shockwave ring for explosions
     */
    fun buildExplosionRing(): Mesh {
        val b = MeshBuilder()
        val segs = 20
        for (i in 0 until segs) {
            val a0 = i * (2.0 * Math.PI / segs).toFloat()
            val x = kotlin.math.sin(a0) * 1.0f
            val z = kotlin.math.cos(a0) * 1.0f
            b.addEllipsoid(x, 0.18f, z, 0.28f, 0.10f, 0.28f, 6, 4, 1.0f, 0.74f, 0.32f, 0.65f)
        }
        return b.build()
    }

    /**
     * Builds the multi-story Kamensk Town Hall with clock tower
     */
    fun buildKamenskTownHall(): Mesh {
        val b = MeshBuilder()
        val stoneR = 0.56f; val stoneG = 0.54f; val stoneB = 0.48f
        val roofR = 0.24f; val roofG = 0.27f; val roofB = 0.25f
        // Main hall facade
        b.addBox(0f, 2.8f, 0f, 10.6f, 5.6f, 7.6f, stoneR, stoneG, stoneB)
        b.addBox(0f, 5.75f, 0f, 11.2f, 0.5f, 8.2f, roofR, roofG, roofB)
        // Portico columns
        for (px in listOf(-3.2f, -1.1f, 1.1f, 3.2f)) {
            b.addCylinder(px, 2.3f, 4.1f, 0.24f, 4.6f, 8, stoneR * 1.1f, stoneG * 1.1f, stoneB * 1.1f, axis = 'Y')
        }
        b.addBox(0f, 4.7f, 4.1f, 7.6f, 0.45f, 1.1f, roofR, roofG, roofB)
        // Central clock tower
        b.addBox(0f, 7.8f, 0.6f, 3.0f, 4.0f, 3.0f, stoneR * 0.94f, stoneG * 0.94f, stoneB * 0.94f)
        b.addCylinder(0f, 8.2f, 2.15f, 0.68f, 0.16f, 12, 0.88f, 0.85f, 0.72f, axis = 'Z')
        b.addCone(0f, 9.8f, 0.6f, 2.35f, 2.8f, 4, roofR * 0.9f, roofG * 0.9f, roofB * 0.9f)
        return b.build()
    }

    /**
     * Builds two-story stone urban apartment / tenement block for Kamensk and Factory City
     */
    fun buildCityTenement(): Mesh {
        val b = MeshBuilder()
        val wr = 0.48f; val wg = 0.42f; val wb = 0.36f
        b.addBox(0f, 2.6f, 0f, 7.8f, 5.2f, 5.6f, wr, wg, wb)
        b.addBox(0f, 5.45f, 0f, 8.2f, 0.6f, 6.0f, 0.28f, 0.22f, 0.20f)
        // Dark window bays
        for (wy in listOf(1.6f, 3.7f)) {
            for (wx in listOf(-2.4f, 0f, 2.4f)) {
                b.addBox(wx, wy, 2.83f, 0.95f, 1.15f, 0.12f, 0.14f, 0.16f, 0.18f)
                b.addBox(wx, wy, -2.83f, 0.95f, 1.15f, 0.12f, 0.14f, 0.16f, 0.18f)
            }
        }
        return b.build()
    }

    /**
     * Builds a field medical aid station (Медпункт) with crisp red cross roof/signage
     */
    fun buildMedpunktTent(): Mesh {
        val b = MeshBuilder()
        val cr = 0.72f; val cg = 0.70f; val cb = 0.64f
        b.addBox(0f, 1.4f, 0f, 5.6f, 2.8f, 4.6f, cr, cg, cb)
        b.addBox(0f, 3.05f, 0f, 6.0f, 0.55f, 5.0f, 0.55f, 0.54f, 0.50f)
        // Red Cross sign on front & roof
        b.addBox(0f, 2.15f, 2.34f, 0.96f, 0.26f, 0.08f, 0.85f, 0.14f, 0.14f)
        b.addBox(0f, 2.15f, 2.34f, 0.26f, 0.96f, 0.08f, 0.85f, 0.14f, 0.14f)
        b.addBox(0f, 3.36f, 0f, 1.6f, 0.08f, 0.44f, 0.85f, 0.14f, 0.14f)
        b.addBox(0f, 3.36f, 0f, 0.44f, 0.08f, 1.6f, 0.85f, 0.14f, 0.14f)
        return b.build()
    }

    /**
     * Builds Northern Hydroelectric Dam (ГЭС «Северная») wall, spillways and turbine powerhouse
     */
    fun buildHydroDam(): Mesh {
        val b = MeshBuilder()
        val cr = 0.42f; val cg = 0.44f; val cb = 0.46f
        // Main concrete dam wall spanning across the north canyon
        b.addBox(0f, 4.5f, 0f, 36.0f, 9.0f, 5.2f, cr, cg, cb)
        // Top roadway parapet
        b.addBox(0f, 9.25f, 2.3f, 36.4f, 0.6f, 0.4f, cr * 1.12f, cg * 1.12f, cb * 1.12f)
        b.addBox(0f, 9.25f, -2.3f, 36.4f, 0.6f, 0.4f, cr * 1.12f, cg * 1.12f, cb * 1.12f)
        // Concrete buttress piers and spillway water plumes
        for (bx in listOf(-12f, -4f, 4f, 12f)) {
            b.addBox(bx, 4.2f, 3.2f, 1.4f, 8.4f, 2.4f, cr * 0.9f, cg * 0.9f, cb * 0.9f)
            b.addBox(bx + 4f, 3.2f, 2.8f, 5.2f, 6.2f, 0.8f, 0.48f, 0.70f, 0.82f, 0.78f)
        }
        // Turbine hall block on the left wing
        b.addBox(-11f, 3.2f, 7.0f, 9.2f, 6.4f, 6.2f, 0.34f, 0.36f, 0.38f)
        return b.build()
    }

    /**
     * Builds reflective water surface plane for Lake Glukhoe, Hydro reservoir, and Neman river
     */
    fun buildWaterBasin(width: Float = 56f, depth: Float = 38f): Mesh {
        val b = MeshBuilder()
        b.addQuad(
            -width * 0.5f, 0.04f, depth * 0.5f,
            width * 0.5f, 0.04f, depth * 0.5f,
            width * 0.5f, 0.04f, -depth * 0.5f,
            -width * 0.5f, 0.04f, -depth * 0.5f,
            0f, 1f, 0f,
            0.14f, 0.32f, 0.40f, 0.86f
        )
        return b.build()
    }

    /**
     * Builds mining headframe & ore cart frame for Rudny Settlement
     */
    fun buildMineHeadframe(): Mesh {
        val b = MeshBuilder()
        val ir = 0.28f; val ig = 0.23f; val ib = 0.20f
        b.addBox(-1.6f, 4.0f, -1.2f, 0.38f, 8.0f, 0.38f, ir, ig, ib)
        b.addBox(1.6f, 4.0f, -1.2f, 0.38f, 8.0f, 0.38f, ir, ig, ib)
        b.addBox(-1.6f, 4.0f, 1.2f, 0.38f, 8.0f, 0.38f, ir, ig, ib)
        b.addBox(1.6f, 4.0f, 1.2f, 0.38f, 8.0f, 0.38f, ir, ig, ib)
        b.addBox(0f, 8.1f, 0f, 4.2f, 0.48f, 3.2f, ir * 1.15f, ig * 1.15f, ib * 1.15f)
        b.addCylinder(0f, 8.8f, 0f, 1.1f, 0.36f, 12, 0.36f, 0.32f, 0.30f, axis = 'X')
        // Ore minecart
        b.addBox(0f, 0.7f, 3.2f, 2.2f, 1.1f, 1.4f, 0.32f, 0.26f, 0.22f)
        return b.build()
    }

    /**
     * Builds dark stone cave archway & boulders for Secret Cave
     */
    fun buildCaveMouth(): Mesh {
        val b = MeshBuilder()
        val sr = 0.28f; val sg = 0.29f; val sb = 0.31f
        b.addEllipsoid(-3.0f, 2.0f, 0f, 2.4f, 2.4f, 3.2f, 9, 6, sr, sg, sb)
        b.addEllipsoid(3.0f, 2.0f, 0f, 2.4f, 2.4f, 3.2f, 9, 6, sr, sg, sb)
        b.addEllipsoid(0f, 4.2f, -0.4f, 4.4f, 1.8f, 3.4f, 10, 6, sr * 0.92f, sg * 0.92f, sb * 0.92f)
        b.addBox(0f, 1.8f, -1.6f, 3.6f, 3.4f, 0.5f, 0.04f, 0.04f, 0.05f)
        return b.build()
    }

    /**
     * Builds secret Soviet/German concrete Research Institute (НИИ «Горизонт») with radio tower
     */
    fun buildResearchLab(): Mesh {
        val b = MeshBuilder()
        val cr = 0.44f; val cg = 0.47f; val cb = 0.45f
        b.addBox(0f, 2.7f, 0f, 10.0f, 5.4f, 7.0f, cr, cg, cb)
        b.addBox(0f, 5.65f, 0f, 10.5f, 0.5f, 7.5f, 0.24f, 0.28f, 0.26f)
        // Reinforced blast door & observation windows
        b.addBox(0f, 1.5f, 3.55f, 2.2f, 2.8f, 0.22f, 0.20f, 0.23f, 0.22f)
        b.addBox(-3.1f, 3.6f, 3.54f, 1.8f, 1.1f, 0.14f, 0.16f, 0.28f, 0.30f)
        b.addBox(3.1f, 3.6f, 3.54f, 1.8f, 1.1f, 0.14f, 0.16f, 0.28f, 0.30f)
        // Rooftop communications mast
        b.addCylinder(3.2f, 8.2f, -1.2f, 0.16f, 5.2f, 8, 0.30f, 0.32f, 0.34f, axis = 'Y')
        b.addBox(3.2f, 9.6f, -1.2f, 2.4f, 0.16f, 0.16f, 0.34f, 0.36f, 0.38f)
        return b.build()
    }
}

