package com.example.lastfront.game.world

import com.example.lastfront.engine.math.Vec3
import com.example.lastfront.game.ai.TankEntity
import com.example.lastfront.game.core.RegionId
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class BoxCollider(val cx: Float, val cz: Float, val halfW: Float, val halfD: Float)
data class CircleCollider(val cx: Float, val cz: Float, val radius: Float)
data class FactoryPlacement(val x: Float, val z: Float, val yawDeg: Float, val scale: Float = 1f)
data class WorldPropPlacement(val x: Float, val z: Float, val yawDeg: Float, val kind: PropKind)
enum class PropKind { RUIN_HOUSE, BUNKER, FENCE, CRATES }

/**
 * Shared 3D collision & layout map matching the rendered buildings, real glTF Abandoned Factory,
 * ruins, bunkers, sandbags, fences, crates, campfires, pine trunks, water basins, and tanks
 * so rendering and physics stay strictly synchronized.
 */
object WorldCollision {

    const val WORLD_HALF_BOUND = 220f
    const val PLAYER_RADIUS = 0.58f
    const val ENEMY_RADIUS = 0.55f

    // Normalized dimensions of app/src/main/assets/factory/scene.gltf at targetWidth = 34f
    const val FACTORY_TARGET_WIDTH = 34f
    const val FACTORY_HALF_W = 15.6f
    const val FACTORY_HALF_D = 11.7f

    fun getFactoryPlacements(region: RegionId): List<FactoryPlacement> = when (region) {
        RegionId.FACTORY_CITY -> listOf(
            FactoryPlacement(x = 0f, z = -38f, yawDeg = 0f, scale = 1.0f),
            FactoryPlacement(x = 68f, z = -32f, yawDeg = 180f, scale = 0.92f),
            FactoryPlacement(x = -74f, z = -48f, yawDeg = 0f, scale = 0.85f)
        )
        RegionId.DUBOVKA -> listOf(
            // Visible as a heroic industrial landmark on the Main Menu orbit and in Dubovka's outskirts
            FactoryPlacement(x = 46f, z = -62f, yawDeg = 0f, scale = 1.0f)
        )
        RegionId.KAMENSK_CITY -> listOf(
            FactoryPlacement(x = -56f, z = -58f, yawDeg = 0f, scale = 1.0f),
            FactoryPlacement(x = 62f, z = -56f, yawDeg = 180f, scale = 0.88f)
        )
        RegionId.MILITARY_BASE -> listOf(
            FactoryPlacement(x = 52f, z = -60f, yawDeg = 0f, scale = 0.95f)
        )
        RegionId.RUDNY_SETTLEMENT -> listOf(
            FactoryPlacement(x = -46f, z = -58f, yawDeg = 0f, scale = 0.96f)
        )
        RegionId.ABANDONED_STATION -> listOf(
            FactoryPlacement(x = 48f, z = -62f, yawDeg = 180f, scale = 0.95f)
        )
        RegionId.HYDRO_DAM -> listOf(
            FactoryPlacement(x = -50f, z = -54f, yawDeg = 0f, scale = 0.95f)
        )
        else -> listOf(
            FactoryPlacement(x = 76f, z = -88f, yawDeg = 0f, scale = 0.95f)
        )
    }

    fun getOuterPinePlacements(): List<Triple<Float, Float, Float>> {
        val list = ArrayList<Triple<Float, Float, Float>>(72)
        // Ring 1 (mid valley border)
        for (i in 0 until 24) {
            val ang = i * (2.0 * Math.PI / 24.0).toFloat()
            val r = 52f + (i % 4) * 11f
            list.add(Triple(sin(ang) * r, cos(ang) * r, i * 29f))
        }
        // Ring 2 (expanded outer woods)
        for (i in 0 until 24) {
            val ang = i * (2.0 * Math.PI / 24.0).toFloat() + 0.13f
            val r = 104f + (i % 3) * 16f
            list.add(Triple(sin(ang) * r, cos(ang) * r, i * 41f))
        }
        // Ring 3 (distant foothills treeline)
        for (i in 0 until 24) {
            val ang = i * (2.0 * Math.PI / 24.0).toFloat() + 0.07f
            val r = 158f + (i % 3) * 15f
            list.add(Triple(sin(ang) * r, cos(ang) * r, i * 53f))
        }
        return list
    }

    fun getTelegraphPolePlacements(): List<Triple<Float, Float, Float>> {
        val list = ArrayList<Triple<Float, Float, Float>>(21)
        for (i in -10..10) {
            val pz = i * 19f
            val px = sin(pz * 0.032f) * 8.0f + 5.8f
            list.add(Triple(px, pz, if (i % 2 == 0) 5f else -4f))
        }
        return list
    }

    fun getOutskirtProps(): List<WorldPropPlacement> = listOf(
        // Fences
        WorldPropPlacement(-12f, 16f, 0f, PropKind.FENCE),
        WorldPropPlacement(-17.5f, 16f, 0f, PropKind.FENCE),
        WorldPropPlacement(14f, 14f, 90f, PropKind.FENCE),
        WorldPropPlacement(14f, 19.5f, 90f, PropKind.FENCE),
        WorldPropPlacement(-28f, -24f, 15f, PropKind.FENCE),
        WorldPropPlacement(30f, -22f, -20f, PropKind.FENCE),
        // Supply crates
        WorldPropPlacement(-8f, 14f, 20f, PropKind.CRATES),
        WorldPropPlacement(11f, -6f, -35f, PropKind.CRATES),
        WorldPropPlacement(28f, 18f, 45f, PropKind.CRATES),
        WorldPropPlacement(-32f, 22f, -15f, PropKind.CRATES),
        WorldPropPlacement(-24f, -38f, 75f, PropKind.CRATES),
        WorldPropPlacement(34f, -34f, 110f, PropKind.CRATES),
        WorldPropPlacement(72f, 42f, 30f, PropKind.CRATES),
        WorldPropPlacement(-82f, 58f, -60f, PropKind.CRATES),
        WorldPropPlacement(12f, 96f, 10f, PropKind.CRATES),
        // Ruined hamlets across the expanded 440x440 valley
        WorldPropPlacement(-40f, -12f, 45f, PropKind.RUIN_HOUSE),
        WorldPropPlacement(38f, -16f, -65f, PropKind.RUIN_HOUSE),
        WorldPropPlacement(-34f, 36f, 130f, PropKind.RUIN_HOUSE),
        WorldPropPlacement(42f, 30f, -110f, PropKind.RUIN_HOUSE),
        WorldPropPlacement(-88f, 22f, 25f, PropKind.RUIN_HOUSE),
        WorldPropPlacement(96f, 18f, -45f, PropKind.RUIN_HOUSE),
        WorldPropPlacement(-68f, 98f, 140f, PropKind.RUIN_HOUSE),
        WorldPropPlacement(84f, 92f, -125f, PropKind.RUIN_HOUSE),
        WorldPropPlacement(-124f, -28f, 80f, PropKind.RUIN_HOUSE),
        WorldPropPlacement(132f, -36f, -70f, PropKind.RUIN_HOUSE),
        WorldPropPlacement(18f, 128f, 180f, PropKind.RUIN_HOUSE),
        // Outer concrete watch bunkers
        WorldPropPlacement(0f, -66f, 0f, PropKind.BUNKER),
        WorldPropPlacement(46f, 4f, -90f, PropKind.BUNKER),
        WorldPropPlacement(-98f, -68f, 35f, PropKind.BUNKER),
        WorldPropPlacement(112f, -84f, -35f, PropKind.BUNKER),
        WorldPropPlacement(-6f, -138f, 0f, PropKind.BUNKER),
        WorldPropPlacement(-12f, 148f, 180f, PropKind.BUNKER)
    )

    private fun getStaticBoxColliders(region: RegionId): List<BoxCollider> {
        val list = mutableListOf<BoxCollider>()

        // Enterable & solid buildings from WorldContentRegistry
        for (b in WorldContentRegistry.buildings) {
            if (b.region == region) {
                list.add(BoxCollider(b.pos.x, b.pos.z, b.width * 0.45f, b.depth * 0.45f))
            }
        }

        // Real 3D glTF Abandoned Factory placements
        for (fp in getFactoryPlacements(region)) {
            list.add(
                BoxCollider(
                    fp.x,
                    fp.z,
                    FACTORY_HALF_W * fp.scale,
                    FACTORY_HALF_D * fp.scale
                )
            )
        }

        // Global perimeter fences, crates, ruined hamlets & watch bunkers drawn in every region
        for (p in getOutskirtProps()) {
            when (p.kind) {
                PropKind.FENCE -> {
                    val rot90 = kotlin.math.abs(p.yawDeg % 180f) > 45f
                    if (rot90) list.add(BoxCollider(p.x, p.z, 0.35f, 2.6f))
                    else list.add(BoxCollider(p.x, p.z, 2.6f, 0.45f))
                }
                PropKind.CRATES -> list.add(BoxCollider(p.x, p.z, 0.95f, 0.85f))
                PropKind.RUIN_HOUSE -> list.add(BoxCollider(p.x, p.z, 2.6f, 2.6f))
                PropKind.BUNKER -> {
                    val rot90 = kotlin.math.abs(p.yawDeg % 180f) > 45f
                    if (rot90) list.add(BoxCollider(p.x, p.z, 2.2f, 2.7f))
                    else list.add(BoxCollider(p.x, p.z, 2.7f, 2.2f))
                }
            }
        }

        when (region) {
            RegionId.DUBOVKA -> {
                list.add(BoxCollider(-12f, 2f, 2.6f, 2.8f))
                list.add(BoxCollider(11f, -12f, 2.8f, 2.8f))
                list.add(BoxCollider(0f, 4f, 1.55f, 0.55f))
                list.add(BoxCollider(22f, -2f, 0.55f, 1.55f))
            }
            RegionId.PINE_FOREST -> {
                list.add(BoxCollider(-3f, -6f, 1.55f, 0.65f))
                list.add(BoxCollider(14f, 8f, 1.4f, 0.9f))
            }
            RegionId.HEIGHT_194 -> {
                list.add(BoxCollider(-4f, 6f, 1.55f, 0.55f))
                list.add(BoxCollider(4f, 6f, 1.55f, 0.55f))
                list.add(BoxCollider(0f, -26f, 1.55f, 0.55f))
            }
            RegionId.FACTORY_CITY -> {
                list.add(BoxCollider(-14f, -10f, 2.8f, 2.6f))
                list.add(BoxCollider(14f, 12f, 2.8f, 2.6f))
                list.add(BoxCollider(-26f, 14f, 2.6f, 2.8f))
                list.add(BoxCollider(26f, -24f, 2.8f, 2.6f))
                list.add(BoxCollider(0f, -2f, 1.55f, 0.55f))
            }
            RegionId.MILITARY_BASE -> {
                list.add(BoxCollider(-10f, -6f, 2.7f, 2.3f))
                list.add(BoxCollider(10f, -6f, 2.7f, 2.3f))
                list.add(BoxCollider(-28f, -22f, 2.7f, 2.3f))
            }
            RegionId.NEMAN_BRIDGE -> {
                list.add(BoxCollider(-3f, 4f, 1.55f, 0.55f))
                list.add(BoxCollider(3f, 4f, 1.55f, 0.55f))
            }
            RegionId.KAMENSK_CITY -> {
                list.add(BoxCollider(-22f, -12f, 3.0f, 4.1f))
                list.add(BoxCollider(22f, -12f, 3.0f, 4.1f))
                list.add(BoxCollider(-22f, 12f, 3.0f, 4.1f))
                list.add(BoxCollider(22f, 14f, 3.0f, 4.1f))
                list.add(BoxCollider(0f, -2f, 1.55f, 0.55f))
                list.add(BoxCollider(9f, 12f, 1.55f, 0.55f))
            }
            RegionId.HYDRO_DAM -> {
                list.add(BoxCollider(0f, -16f, 18.0f, 2.8f))
                list.add(BoxCollider(12f, -4f, 2.7f, 2.3f))
            }
            RegionId.SOSNOVKA -> {
                list.add(BoxCollider(-15f, -10f, 2.8f, 2.6f))
                list.add(BoxCollider(15f, -12f, 2.8f, 2.6f))
            }
            RegionId.LAKE_GLUKHOE -> {
                // Prevent walking deep into lake basin
                list.add(BoxCollider(0f, -18f, 28.0f, 16.0f))
            }
            RegionId.POLYANSKOE -> {
                list.add(BoxCollider(-12f, -12f, 2.8f, 2.6f))
                list.add(BoxCollider(16f, 10f, 2.8f, 2.6f))
                list.add(BoxCollider(0f, 4f, 1.55f, 0.55f))
            }
            RegionId.RUDNY_SETTLEMENT -> {
                list.add(BoxCollider(14f, -6f, 2.4f, 2.2f))
                list.add(BoxCollider(-16f, -8f, 2.8f, 2.6f))
            }
            RegionId.QUIET_SWAMP -> {
                // Prevent wading through deep swamp water
                list.add(BoxCollider(6f, -16f, 24.0f, 14.0f))
            }
            RegionId.SECRET_CAVE -> {
                list.add(BoxCollider(-24f, -24f, 11.0f, 11.0f))
                list.add(BoxCollider(24f, -24f, 11.0f, 11.0f))
            }
            RegionId.ABANDONED_NII -> {
                list.add(BoxCollider(-14f, -4f, 2.7f, 2.3f))
                list.add(BoxCollider(14f, -4f, 2.7f, 2.3f))
            }
            else -> {
                list.add(BoxCollider(-14f, -14f, 2.7f, 2.3f))
            }
        }
        return list
    }

    private fun getStaticCircleColliders(region: RegionId): List<CircleCollider> {
        val list = mutableListOf<CircleCollider>()

        // Multi-ring pine grove trunks spanning the expanded valley
        for ((tx, tz, _) in getOuterPinePlacements()) {
            list.add(CircleCollider(tx, tz, 0.58f))
        }

        // Telegraph poles along road
        for ((px, pz, _) in getTelegraphPolePlacements()) {
            list.add(CircleCollider(px, pz, 0.30f))
        }

        // Campfire barrels per region
        val fires = when (region) {
            RegionId.DUBOVKA -> listOf(3.6f to 10.5f, -4.2f to -3.5f)
            RegionId.PINE_FOREST -> listOf(2.8f to 6.5f)
            RegionId.HEIGHT_194 -> listOf(-2.5f to 9.0f, 5.0f to -5.0f)
            RegionId.FACTORY_CITY -> listOf(-3.2f to 6.0f, 6.8f to -2.5f)
            RegionId.MILITARY_BASE -> listOf(4.5f to -8.5f, -5.0f to 5.5f)
            RegionId.NEMAN_BRIDGE -> listOf(0f to 9.5f, -7.0f to -2.0f)
            RegionId.KAMENSK_CITY -> listOf(2.5f to 6.0f, -6.0f to -4.0f)
            RegionId.HYDRO_DAM -> listOf(6.0f to 6.5f)
            RegionId.SOSNOVKA -> listOf(1.5f to 7.5f)
            RegionId.LAKE_GLUKHOE -> listOf(-1.5f to 10.0f)
            RegionId.POLYANSKOE -> listOf(-2.0f to 6.5f)
            RegionId.RUDNY_SETTLEMENT -> listOf(4.0f to 5.0f)
            RegionId.QUIET_SWAMP -> listOf(-5.5f to 8.5f)
            RegionId.ABANDONED_NII -> listOf(6.5f to 6.0f)
            else -> listOf(3.0f to 8.0f)
        }
        for ((fx, fz) in fires) list.add(CircleCollider(fx, fz, 0.65f))

        // Region-specific hedgehogs & pines
        when (region) {
            RegionId.DUBOVKA -> {
                list.add(CircleCollider(-18f, -22f, 0.85f))
                list.add(CircleCollider(-18f, -16f, 0.58f))
                list.add(CircleCollider(18f, -6f, 0.58f))
                list.add(CircleCollider(-28f, 6f, 0.58f))
            }
            RegionId.PINE_FOREST -> {
                for (i in 0..16) {
                    val ang = i * 0.42f
                    val r = 10f + (i % 4) * 8f
                    list.add(CircleCollider(sin(ang) * r, cos(ang) * r - 4f, 0.58f))
                }
            }
            RegionId.HEIGHT_194 -> {
                list.add(CircleCollider(-5f, -2f, 0.85f))
                list.add(CircleCollider(4f, -4f, 0.85f))
                list.add(CircleCollider(0f, -8f, 0.85f))
                list.add(CircleCollider(-18f, -18f, 0.85f))
                list.add(CircleCollider(22f, -20f, 0.85f))
            }
            RegionId.FACTORY_CITY -> list.add(CircleCollider(-4f, 12f, 0.85f))
            RegionId.MILITARY_BASE -> {
                list.add(CircleCollider(-3f, 4f, 0.85f))
                list.add(CircleCollider(3f, 4f, 0.85f))
            }
            RegionId.NEMAN_BRIDGE -> {
                list.add(CircleCollider(-6f, -5f, 0.85f))
                list.add(CircleCollider(6f, -5f, 0.85f))
                list.add(CircleCollider(-18f, -10f, 0.58f))
                list.add(CircleCollider(18f, -10f, 0.58f))
            }
            RegionId.HYDRO_DAM -> {
                list.add(CircleCollider(-4f, 2f, 0.85f))
                list.add(CircleCollider(5f, 2f, 0.85f))
            }
            RegionId.SOSNOVKA -> {
                for (i in 0..7) {
                    val a = i * 0.78f
                    list.add(CircleCollider(sin(a) * 20f, cos(a) * 18f - 6f, 0.58f))
                }
            }
            RegionId.LAKE_GLUKHOE -> {
                list.add(CircleCollider(-18f, 4f, 0.58f))
                list.add(CircleCollider(16f, 6f, 0.58f))
                list.add(CircleCollider(-24f, 16f, 0.58f))
                list.add(CircleCollider(20f, 18f, 0.58f))
            }
            RegionId.POLYANSKOE -> {
                list.add(CircleCollider(-18f, -6f, 0.58f))
                list.add(CircleCollider(18f, -14f, 0.58f))
            }
            RegionId.RUDNY_SETTLEMENT -> {
                list.add(CircleCollider(-4f, 2f, 0.85f))
                list.add(CircleCollider(6f, 4f, 0.85f))
            }
            RegionId.QUIET_SWAMP -> {
                for (i in 0..9) {
                    val a = i * 0.62f
                    list.add(CircleCollider(sin(a) * 18f, cos(a) * 16f, 0.58f))
                }
            }
            RegionId.SECRET_CAVE -> {
                list.add(CircleCollider(-12f, 4f, 0.58f))
                list.add(CircleCollider(12f, 4f, 0.58f))
            }
            RegionId.ABANDONED_NII -> {
                list.add(CircleCollider(-5f, 3f, 0.85f))
                list.add(CircleCollider(5f, 3f, 0.85f))
            }
            else -> {
                list.add(CircleCollider(-12f, -6f, 0.58f))
                list.add(CircleCollider(12f, -4f, 0.58f))
            }
        }
        return list
    }

    /**
     * Resolves an entity's desired XZ position against all region colliders & dynamic tanks,
     * pushing out smoothly so the entity slides cleanly along walls, vehicles, and trees.
     */
    fun resolveEntityPosition(
        pos: Vec3,
        radius: Float,
        region: RegionId,
        tanks: List<TankEntity>
    ) {
        var x = pos.x.coerceIn(-WORLD_HALF_BOUND, WORLD_HALF_BOUND)
        var z = pos.z.coerceIn(-WORLD_HALF_BOUND, WORLD_HALF_BOUND)

        val boxes = getStaticBoxColliders(region)
        val circles = getStaticCircleColliders(region)

        // Two relaxation passes handle corners cleanly
        repeat(2) {
            for (b in boxes) {
                val closestX = x.coerceIn(b.cx - b.halfW, b.cx + b.halfW)
                val closestZ = z.coerceIn(b.cz - b.halfD, b.cz + b.halfD)
                val dx = x - closestX
                val dz = z - closestZ
                val distSq = dx * dx + dz * dz
                if (distSq < radius * radius) {
                    if (distSq > 0.00001f) {
                        val dist = sqrt(distSq)
                        val push = radius - dist
                        x += (dx / dist) * push
                        z += (dz / dist) * push
                    } else {
                        val penX = b.halfW - kotlin.math.abs(x - b.cx)
                        val penZ = b.halfD - kotlin.math.abs(z - b.cz)
                        if (penX < penZ) {
                            x += if (x >= b.cx) (penX + radius) else -(penX + radius)
                        } else {
                            z += if (z >= b.cz) (penZ + radius) else -(penZ + radius)
                        }
                    }
                }
            }

            for (c in circles) {
                val dx = x - c.cx
                val dz = z - c.cz
                val minDist = radius + c.radius
                val distSq = dx * dx + dz * dz
                if (distSq < minDist * minDist) {
                    if (distSq > 0.00001f) {
                        val dist = sqrt(distSq)
                        val push = minDist - dist
                        x += (dx / dist) * push
                        z += (dz / dist) * push
                    } else {
                        z += minDist
                    }
                }
            }

            for (tank in tanks) {
                val halfW = 1.9f
                val halfD = 3.0f
                val closestX = x.coerceIn(tank.pos.x - halfW, tank.pos.x + halfW)
                val closestZ = z.coerceIn(tank.pos.z - halfD, tank.pos.z + halfD)
                val dx = x - closestX
                val dz = z - closestZ
                val distSq = dx * dx + dz * dz
                if (distSq < radius * radius) {
                    if (distSq > 0.00001f) {
                        val dist = sqrt(distSq)
                        val push = radius - dist
                        x += (dx / dist) * push
                        z += (dz / dist) * push
                    } else {
                        val penX = halfW - kotlin.math.abs(x - tank.pos.x)
                        val penZ = halfD - kotlin.math.abs(z - tank.pos.z)
                        if (penX < penZ) {
                            x += if (x >= tank.pos.x) (penX + radius) else -(penX + radius)
                        } else {
                            z += if (z >= tank.pos.z) (penZ + radius) else -(penZ + radius)
                        }
                    }
                }
            }
        }

        pos.x = x.coerceIn(-WORLD_HALF_BOUND, WORLD_HALF_BOUND)
        pos.z = z.coerceIn(-WORLD_HALF_BOUND, WORLD_HALF_BOUND)
    }
}
