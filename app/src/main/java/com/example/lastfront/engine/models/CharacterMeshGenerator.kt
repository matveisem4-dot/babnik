package com.example.lastfront.engine.models

import com.example.lastfront.engine.graphics.Mesh
import com.example.lastfront.engine.graphics.MeshBuilder

enum class SoldierFaction {
    SOVIET,
    GERMAN
}

object CharacterMeshGenerator {

    /**
     * Builds sculpted torso/body for a soldier with rounded shoulders, tunic taper, belt, straps and collar.
     */
    fun buildSoldierBody(faction: SoldierFaction): Mesh {
        val b = MeshBuilder()

        val (tr, tg, tb) = when (faction) {
            SoldierFaction.SOVIET -> Triple(0.35f, 0.40f, 0.25f) // Khaki Gymnasterka
            SoldierFaction.GERMAN -> Triple(0.27f, 0.31f, 0.29f) // Feldgrau Tunic
        }

        // Sculpted upper torso (wider chest tapering smoothly to waist)
        b.addTaperedCylinder(0f, 1.24f, 0f, 0.19f, 0.24f, 0.50f, 12, tr, tg, tb, scaleZ = 0.68f)
        // Rounded shoulder line / collarbone mass
        b.addEllipsoid(0f, 1.46f, 0f, 0.26f, 0.09f, 0.16f, 12, 6, tr * 1.03f, tg * 1.03f, tb * 1.03f)
        // Shoulder pads / epaulets
        b.addEllipsoid(-0.22f, 1.44f, 0f, 0.095f, 0.085f, 0.11f, 10, 6, tr * 0.96f, tg * 0.96f, tb * 0.96f)
        b.addEllipsoid(0.22f, 1.44f, 0f, 0.095f, 0.085f, 0.11f, 10, 6, tr * 0.96f, tg * 0.96f, tb * 0.96f)

        // Leather Belt (rounded)
        b.addTaperedCylinder(0f, 1.00f, 0f, 0.205f, 0.205f, 0.075f, 12, 0.20f, 0.14f, 0.09f, scaleZ = 0.72f)
        // Brass belt buckle
        b.addEllipsoid(0f, 1.00f, 0.155f, 0.036f, 0.028f, 0.015f, 8, 5, 0.68f, 0.56f, 0.26f)
        // Y-straps
        b.addTaperedCylinder(0.10f, 1.26f, 0.09f, 0.024f, 0.022f, 0.44f, 6, 0.22f, 0.15f, 0.10f)
        b.addTaperedCylinder(-0.10f, 1.26f, 0.09f, 0.024f, 0.022f, 0.44f, 6, 0.22f, 0.15f, 0.10f)

        // Rounded ammo pouches on belt
        b.addEllipsoid(0.13f, 1.00f, 0.14f, 0.055f, 0.058f, 0.035f, 8, 5, 0.22f, 0.15f, 0.10f)
        b.addEllipsoid(-0.13f, 1.00f, 0.14f, 0.055f, 0.058f, 0.035f, 8, 5, 0.22f, 0.15f, 0.10f)

        // Tunic skirt & pelvis
        b.addTaperedCylinder(0f, 0.87f, 0f, 0.225f, 0.195f, 0.24f, 12, tr * 0.90f, tg * 0.90f, tb * 0.90f, scaleZ = 0.72f)

        // Stand-up collar & natural neck
        b.addTaperedCylinder(0f, 1.50f, 0f, 0.095f, 0.088f, 0.06f, 10, tr * 0.85f, tg * 0.85f, tb * 0.85f)
        b.addTaperedCylinder(0f, 1.56f, 0.005f, 0.068f, 0.064f, 0.11f, 10, 0.79f, 0.61f, 0.49f)

        return b.build()
    }

    /**
     * Builds sculpted rounded head, facial features, ears, and historically shaped helmet (SSh-40 or Stahlhelm).
     */
    fun buildSoldierHead(faction: SoldierFaction): Mesh {
        val b = MeshBuilder()

        // Smooth oval cranium & jaw
        b.addEllipsoid(0f, 1.69f, 0.01f, 0.108f, 0.132f, 0.118f, 14, 10, 0.84f, 0.65f, 0.52f, bottomShade = 0.76f)
        // Subtle jawline / chin
        b.addEllipsoid(0f, 1.60f, 0.048f, 0.072f, 0.052f, 0.066f, 10, 6, 0.78f, 0.59f, 0.46f, bottomShade = 0.72f)
        // Nose bridge
        b.addEllipsoid(0f, 1.675f, 0.128f, 0.019f, 0.032f, 0.026f, 8, 5, 0.82f, 0.61f, 0.48f)
        // Ears
        b.addEllipsoid(-0.108f, 1.68f, -0.005f, 0.020f, 0.036f, 0.024f, 8, 5, 0.76f, 0.56f, 0.44f)
        b.addEllipsoid(0.108f, 1.68f, -0.005f, 0.020f, 0.036f, 0.024f, 8, 5, 0.76f, 0.56f, 0.44f)
        // Subtle brow shadow & eyes
        b.addEllipsoid(-0.042f, 1.702f, 0.104f, 0.018f, 0.011f, 0.012f, 6, 4, 0.16f, 0.12f, 0.10f)
        b.addEllipsoid(0.042f, 1.702f, 0.104f, 0.018f, 0.011f, 0.012f, 6, 4, 0.16f, 0.12f, 0.10f)
        b.addEllipsoid(-0.042f, 1.720f, 0.106f, 0.028f, 0.008f, 0.014f, 6, 4, 0.30f, 0.21f, 0.15f)
        b.addEllipsoid(0.042f, 1.720f, 0.106f, 0.028f, 0.008f, 0.014f, 6, 4, 0.30f, 0.21f, 0.15f)

        if (faction == SoldierFaction.SOVIET) {
            // Rounded SSh-40 Steel Helmet dome
            b.addEllipsoid(0f, 1.765f, 0.002f, 0.132f, 0.108f, 0.142f, 14, 8, 0.26f, 0.33f, 0.20f, bottomShade = 0.78f)
            // Smooth flared helmet rim
            b.addTaperedCylinder(0f, 1.732f, -0.004f, 0.142f, 0.130f, 0.046f, 14, 0.22f, 0.28f, 0.17f, scaleZ = 1.08f, capTop = false)
            // Red star emblem on forehead
            b.addEllipsoid(0f, 1.768f, 0.140f, 0.022f, 0.022f, 0.010f, 8, 5, 0.85f, 0.14f, 0.12f)
        } else {
            // Rounded German M40/M42 Stahlhelm
            b.addEllipsoid(0f, 1.772f, -0.008f, 0.134f, 0.106f, 0.144f, 14, 8, 0.24f, 0.27f, 0.26f, bottomShade = 0.75f)
            // Flared skirt protecting neck & ears
            b.addTaperedCylinder(0f, 1.718f, -0.018f, 0.152f, 0.132f, 0.072f, 14, 0.21f, 0.24f, 0.23f, scaleZ = 1.12f, capTop = false)
            // Slight front visor lip
            b.addEllipsoid(0f, 1.736f, 0.118f, 0.110f, 0.018f, 0.042f, 10, 5, 0.22f, 0.24f, 0.23f)
        }

        return b.build()
    }

    /**
     * Builds smooth tapered leg with rounded knee and leather jackboot.
     */
    fun buildSoldierLeg(faction: SoldierFaction, isLeft: Boolean): Mesh {
        val b = MeshBuilder()

        val (tr, tg, tb) = when (faction) {
            SoldierFaction.SOVIET -> Triple(0.32f, 0.36f, 0.22f)
            SoldierFaction.GERMAN -> Triple(0.24f, 0.28f, 0.26f)
        }

        val ox = if (isLeft) -0.115f else 0.115f

        // Tapered thigh
        b.addTaperedCylinder(ox, 0.62f, 0f, 0.078f, 0.098f, 0.40f, 10, tr, tg, tb)
        // Rounded knee
        b.addEllipsoid(ox, 0.43f, 0.01f, 0.076f, 0.068f, 0.078f, 8, 5, tr * 0.92f, tg * 0.92f, tb * 0.92f)
        // Leather jackboot shaft
        b.addTaperedCylinder(ox, 0.24f, 0f, 0.062f, 0.076f, 0.36f, 10, 0.12f, 0.10f, 0.09f)
        // Rounded boot toe & heel
        b.addEllipsoid(ox, 0.055f, 0.055f, 0.068f, 0.052f, 0.125f, 10, 6, 0.10f, 0.08f, 0.07f)

        return b.build()
    }

    /**
     * Builds rounded arms holding weapon in combat posture.
     */
    fun buildSoldierArms(faction: SoldierFaction): Mesh {
        val b = MeshBuilder()

        val (tr, tg, tb) = when (faction) {
            SoldierFaction.SOVIET -> Triple(0.35f, 0.40f, 0.25f)
            SoldierFaction.GERMAN -> Triple(0.27f, 0.31f, 0.29f)
        }

        // Left upper arm, elbow, forearm & rounded hand
        b.addTaperedCylinder(-0.255f, 1.32f, 0.05f, 0.058f, 0.072f, 0.28f, 8, tr, tg, tb)
        b.addEllipsoid(-0.23f, 1.19f, 0.11f, 0.056f, 0.055f, 0.058f, 8, 5, tr * 0.92f, tg * 0.92f, tb * 0.92f)
        b.addEllipsoid(-0.14f, 1.18f, 0.24f, 0.052f, 0.052f, 0.15f, 8, 5, tr, tg, tb)
        b.addEllipsoid(-0.05f, 1.17f, 0.35f, 0.042f, 0.036f, 0.048f, 8, 5, 0.82f, 0.63f, 0.50f)

        // Right upper arm, elbow, forearm & rounded hand
        b.addTaperedCylinder(0.255f, 1.32f, 0.03f, 0.058f, 0.072f, 0.28f, 8, tr, tg, tb)
        b.addEllipsoid(0.22f, 1.19f, 0.09f, 0.056f, 0.055f, 0.058f, 8, 5, tr * 0.92f, tg * 0.92f, tb * 0.92f)
        b.addEllipsoid(0.14f, 1.17f, 0.19f, 0.052f, 0.052f, 0.12f, 8, 5, tr, tg, tb)
        b.addEllipsoid(0.05f, 1.15f, 0.27f, 0.042f, 0.036f, 0.048f, 8, 5, 0.82f, 0.63f, 0.50f)

        // Detailed mini weapon held in hands
        if (faction == SoldierFaction.SOVIET) {
            b.addBox(0f, 1.18f, 0.32f, 0.04f, 0.058f, 0.46f, 0.16f, 0.17f, 0.18f)
            b.addBox(0f, 1.16f, 0.10f, 0.038f, 0.065f, 0.22f, 0.36f, 0.22f, 0.13f) // wooden stock
            b.addCylinder(0f, 1.10f, 0.30f, 0.07f, 0.036f, 12, 0.15f, 0.15f, 0.16f, axis = 'X') // drum
        } else {
            b.addBox(0f, 1.18f, 0.32f, 0.038f, 0.058f, 0.42f, 0.18f, 0.19f, 0.20f)
            b.addBox(0f, 1.05f, 0.28f, 0.025f, 0.17f, 0.038f, 0.14f, 0.14f, 0.15f) // straight mag
        }

        return b.build()
    }

    /**
     * Builds civilian / merchant / wife / stranger NPC body with smooth sculpted head, natural coat, arms, scarf and boots.
     */
    fun buildStyledNPCBody(coatR: Float, coatG: Float, coatB: Float, hasScarvesOrApron: Boolean = false): Mesh {
        val b = MeshBuilder()

        // Smooth tailored coat & lower skirt
        b.addTaperedCylinder(0f, 1.24f, 0f, 0.19f, 0.23f, 0.52f, 12, coatR, coatG, coatB, scaleZ = 0.70f)
        b.addTaperedCylinder(0f, 0.78f, 0f, 0.26f, 0.19f, 0.44f, 12, coatR * 0.92f, coatG * 0.92f, coatB * 0.92f, scaleZ = 0.74f)
        // Rounded shoulders
        b.addEllipsoid(0f, 1.46f, 0f, 0.25f, 0.088f, 0.155f, 12, 6, coatR * 1.04f, coatG * 1.04f, coatB * 1.04f)

        // Relaxed hanging arms with rounded hands
        b.addTaperedCylinder(-0.245f, 1.18f, 0.01f, 0.054f, 0.068f, 0.50f, 8, coatR * 0.95f, coatG * 0.95f, coatB * 0.95f)
        b.addEllipsoid(-0.245f, 0.91f, 0.02f, 0.044f, 0.046f, 0.044f, 8, 5, 0.84f, 0.65f, 0.53f)
        b.addTaperedCylinder(0.245f, 1.18f, 0.01f, 0.054f, 0.068f, 0.50f, 8, coatR * 0.95f, coatG * 0.95f, coatB * 0.95f)
        b.addEllipsoid(0.245f, 0.91f, 0.02f, 0.044f, 0.046f, 0.044f, 8, 5, 0.84f, 0.65f, 0.53f)

        // Warm knitted scarf
        if (hasScarvesOrApron) {
            b.addEllipsoid(0f, 1.495f, 0.02f, 0.165f, 0.055f, 0.145f, 12, 6, 0.68f, 0.22f, 0.18f)
            b.addEllipsoid(0.06f, 1.38f, 0.14f, 0.038f, 0.105f, 0.022f, 8, 5, 0.62f, 0.19f, 0.16f)
        }
        // Leather hip belt & holster
        b.addTaperedCylinder(0f, 1.00f, 0f, 0.205f, 0.205f, 0.065f, 12, 0.20f, 0.13f, 0.09f, scaleZ = 0.72f)
        b.addEllipsoid(0.225f, 0.92f, 0.02f, 0.042f, 0.075f, 0.055f, 8, 5, 0.20f, 0.13f, 0.09f)

        // Natural neck
        b.addTaperedCylinder(0f, 1.56f, 0.005f, 0.066f, 0.062f, 0.11f, 10, 0.82f, 0.63f, 0.51f)

        // Sculpted smooth oval head & face
        b.addEllipsoid(0f, 1.69f, 0.01f, 0.106f, 0.130f, 0.115f, 14, 10, 0.86f, 0.67f, 0.54f, bottomShade = 0.76f)
        b.addEllipsoid(0f, 1.60f, 0.046f, 0.068f, 0.048f, 0.062f, 10, 6, 0.80f, 0.61f, 0.48f)
        b.addEllipsoid(0f, 1.675f, 0.125f, 0.018f, 0.030f, 0.024f, 8, 5, 0.84f, 0.63f, 0.50f)
        b.addEllipsoid(-0.105f, 1.68f, -0.005f, 0.019f, 0.034f, 0.022f, 8, 5, 0.78f, 0.58f, 0.46f)
        b.addEllipsoid(0.105f, 1.68f, -0.005f, 0.019f, 0.034f, 0.022f, 8, 5, 0.78f, 0.58f, 0.46f)
        b.addEllipsoid(-0.040f, 1.702f, 0.102f, 0.017f, 0.011f, 0.012f, 6, 4, 0.16f, 0.12f, 0.10f)
        b.addEllipsoid(0.040f, 1.702f, 0.102f, 0.017f, 0.011f, 0.012f, 6, 4, 0.16f, 0.12f, 0.10f)

        // Rounded winter cap / ushanka / hair
        b.addEllipsoid(0f, 1.765f, -0.005f, 0.122f, 0.095f, 0.130f, 14, 8, coatR * 0.58f, coatG * 0.55f, coatB * 0.52f)
        b.addTaperedCylinder(0f, 1.735f, 0.002f, 0.128f, 0.124f, 0.048f, 12, coatR * 0.48f, coatG * 0.45f, coatB * 0.42f, scaleZ = 1.05f, capTop = false)

        // Tapered boots with rounded toes
        b.addTaperedCylinder(-0.11f, 0.30f, 0f, 0.062f, 0.075f, 0.52f, 10, 0.14f, 0.12f, 0.11f)
        b.addEllipsoid(-0.11f, 0.055f, 0.055f, 0.066f, 0.050f, 0.120f, 10, 6, 0.11f, 0.09f, 0.08f)
        b.addTaperedCylinder(0.11f, 0.30f, 0f, 0.062f, 0.075f, 0.52f, 10, 0.14f, 0.12f, 0.11f)
        b.addEllipsoid(0.11f, 0.055f, 0.055f, 0.066f, 0.050f, 0.120f, 10, 6, 0.11f, 0.09f, 0.08f)

        return b.build()
    }
}

