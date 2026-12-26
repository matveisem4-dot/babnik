package com.example.lastfront.engine.models

import com.example.lastfront.engine.graphics.Mesh
import com.example.lastfront.engine.graphics.MeshBuilder

object WeaponMeshGenerator {

    /**
     * Builds first-person 3D model of PPSh-41 submachine gun
     */
    fun buildPPSh41(): Mesh {
        val b = MeshBuilder()

        // Wooden Stock & Buttplate
        b.addBox(0f, -0.06f, 0.22f, 0.045f, 0.11f, 0.28f, 0.36f, 0.22f, 0.12f)
        b.addBox(0f, -0.08f, 0.34f, 0.048f, 0.13f, 0.06f, 0.18f, 0.18f, 0.20f) // steel buttplate

        // Wooden Grip / Stock transition
        b.addBox(0f, -0.04f, 0.08f, 0.042f, 0.07f, 0.12f, 0.38f, 0.24f, 0.13f)

        // Steel Receiver
        b.addBox(0f, 0.015f, 0.04f, 0.044f, 0.055f, 0.22f, 0.16f, 0.17f, 0.18f)

        // Bolt & Cocking handle on right side
        b.addBox(0.028f, 0.025f, 0.05f, 0.018f, 0.012f, 0.035f, 0.24f, 0.25f, 0.27f)

        // Perforated Barrel Shroud (cylinder along -Z)
        b.addCylinder(0f, 0.02f, -0.20f, 0.024f, 0.32f, 10, 0.14f, 0.15f, 0.16f, axis = 'Z')

        // Barrel Muzzle inside shroud
        b.addCylinder(0f, 0.02f, -0.37f, 0.012f, 0.06f, 8, 0.10f, 0.11f, 0.12f, axis = 'Z')

        // Slanted Muzzle Compensator / Baffle
        b.addBox(0f, 0.028f, -0.38f, 0.026f, 0.035f, 0.04f, 0.15f, 0.16f, 0.17f)

        // Drum Magazine (disc along Y axis)
        b.addCylinder(0f, -0.09f, -0.02f, 0.095f, 0.042f, 16, 0.15f, 0.16f, 0.17f, axis = 'X')

        // Front Post Sight
        b.addBox(0f, 0.055f, -0.35f, 0.008f, 0.025f, 0.015f, 0.18f, 0.19f, 0.20f)
        b.addCylinder(0f, 0.058f, -0.35f, 0.016f, 0.015f, 8, 0.16f, 0.17f, 0.18f, axis = 'Z') // Sight hood

        // Rear Tangent Sight
        b.addBox(0f, 0.048f, -0.05f, 0.014f, 0.018f, 0.045f, 0.20f, 0.21f, 0.22f)

        return b.build()
    }

    /**
     * Builds first-person 3D model of Mosin-Nagant 1891/30 rifle
     */
    fun buildMosinNagant(): Mesh {
        val b = MeshBuilder()

        // Long Wooden Stock
        b.addBox(0f, -0.04f, 0.05f, 0.038f, 0.06f, 0.65f, 0.42f, 0.26f, 0.14f)
        // Buttstock flare
        b.addBox(0f, -0.06f, 0.32f, 0.042f, 0.11f, 0.22f, 0.40f, 0.24f, 0.13f)
        b.addBox(0f, -0.07f, 0.43f, 0.044f, 0.12f, 0.03f, 0.22f, 0.23f, 0.25f) // steel buttplate

        // Steel Receiver & Hex chamber
        b.addBox(0f, 0.01f, 0.02f, 0.036f, 0.04f, 0.18f, 0.18f, 0.19f, 0.21f)

        // Long Barrel extending forward
        b.addCylinder(0f, 0.012f, -0.38f, 0.015f, 0.65f, 10, 0.16f, 0.17f, 0.19f, axis = 'Z')

        // Steel Barrel Bands
        b.addBox(0f, 0.005f, -0.16f, 0.040f, 0.052f, 0.02f, 0.25f, 0.26f, 0.28f)
        b.addBox(0f, 0.008f, -0.42f, 0.035f, 0.045f, 0.02f, 0.25f, 0.26f, 0.28f)

        // Bolt Handle on right side (angled up & right)
        b.addBox(0.032f, 0.018f, 0.04f, 0.04f, 0.012f, 0.012f, 0.30f, 0.31f, 0.33f)
        b.addCylinder(0.055f, 0.018f, 0.04f, 0.012f, 0.015f, 6, 0.30f, 0.31f, 0.33f, axis = 'Y')

        // Magazine Box (under receiver)
        b.addBox(0f, -0.055f, 0.02f, 0.028f, 0.055f, 0.10f, 0.18f, 0.19f, 0.20f)

        // Front Hooded Sight
        b.addBox(0f, 0.038f, -0.68f, 0.006f, 0.025f, 0.012f, 0.22f, 0.23f, 0.25f)
        b.addCylinder(0f, 0.040f, -0.68f, 0.016f, 0.014f, 8, 0.20f, 0.21f, 0.23f, axis = 'Z')

        // Rear Tangent Sight Ramp
        b.addBox(0f, 0.035f, -0.08f, 0.014f, 0.022f, 0.045f, 0.22f, 0.23f, 0.25f)

        return b.build()
    }

    /**
     * Builds first-person 3D model of MP-40 submachine gun
     */
    fun buildMP40(): Mesh {
        val b = MeshBuilder()

        // Metal Folding Stock (tubular rails)
        b.addBox(0.018f, -0.05f, 0.22f, 0.008f, 0.015f, 0.24f, 0.20f, 0.21f, 0.22f)
        b.addBox(-0.018f, -0.05f, 0.22f, 0.008f, 0.015f, 0.24f, 0.20f, 0.21f, 0.22f)
        b.addBox(0f, -0.07f, 0.34f, 0.045f, 0.06f, 0.015f, 0.22f, 0.23f, 0.24f)

        // Bakelite Lower Frame & Pistol Grip
        b.addBox(0f, -0.09f, 0.08f, 0.032f, 0.10f, 0.05f, 0.24f, 0.18f, 0.14f)

        // Tubular Upper Receiver (Cylinder along Z)
        b.addCylinder(0f, 0.015f, 0.02f, 0.022f, 0.24f, 12, 0.18f, 0.19f, 0.20f, axis = 'Z')

        // Barrel extending forward
        b.addCylinder(0f, 0.015f, -0.22f, 0.013f, 0.25f, 10, 0.16f, 0.17f, 0.18f, axis = 'Z')

        // Resting bar under barrel
        b.addBox(0f, -0.012f, -0.22f, 0.010f, 0.015f, 0.18f, 0.20f, 0.21f, 0.22f)

        // Long Straight Magazine extending downwards
        b.addBox(0f, -0.16f, -0.06f, 0.024f, 0.24f, 0.045f, 0.15f, 0.16f, 0.17f)

        // Front Hooded Sight
        b.addBox(0f, 0.042f, -0.34f, 0.006f, 0.025f, 0.012f, 0.22f, 0.23f, 0.25f)
        b.addCylinder(0f, 0.045f, -0.34f, 0.015f, 0.012f, 8, 0.20f, 0.21f, 0.23f, axis = 'Z')

        // Rear Sight
        b.addBox(0f, 0.040f, 0.02f, 0.015f, 0.016f, 0.02f, 0.22f, 0.23f, 0.25f)

        return b.build()
    }

    /**
     * Builds 3D model of F-1 Frag Grenade
     */
    fun buildGrenadeF1(): Mesh {
        val b = MeshBuilder()

        // Cast-iron Pineapple Segmented Body
        b.addHemisphere(0f, 0f, 0f, 0.045f, 10, 5, 0.22f, 0.28f, 0.18f)
        b.addHemisphere(0f, 0f, 0f, 0.045f, 10, 5, 0.22f, 0.28f, 0.18f)
        b.addCylinder(0f, 0f, 0f, 0.046f, 0.04f, 10, 0.20f, 0.26f, 0.16f, axis = 'Y')

        // Fuse Cylinder (UZRG)
        b.addCylinder(0f, 0.055f, 0f, 0.012f, 0.04f, 8, 0.45f, 0.46f, 0.48f, axis = 'Y')

        // Safety Spoon Lever
        b.addBox(0.016f, 0.04f, 0f, 0.008f, 0.07f, 0.016f, 0.38f, 0.39f, 0.41f)

        return b.build()
    }

    /**
     * Builds first-person / holstered 3D model of TT-33 Tokarev personal pistol
     */
    fun buildTT33(): Mesh {
        val b = MeshBuilder()
        // Steel Slide
        b.addBox(0f, 0.025f, -0.05f, 0.028f, 0.036f, 0.21f, 0.16f, 0.17f, 0.19f)
        // Barrel muzzle slightly protruding
        b.addCylinder(0f, 0.028f, -0.16f, 0.008f, 0.03f, 8, 0.12f, 0.12f, 0.13f, axis = 'Z')
        // Lower Frame
        b.addBox(0f, 0.002f, -0.02f, 0.024f, 0.020f, 0.16f, 0.20f, 0.21f, 0.23f)
        // Grooved Bakelite Grip
        b.addBox(0f, -0.065f, 0.035f, 0.026f, 0.11f, 0.045f, 0.18f, 0.13f, 0.10f)
        // Trigger Guard
        b.addBox(0f, -0.026f, -0.015f, 0.012f, 0.028f, 0.042f, 0.19f, 0.20f, 0.22f)
        // Sights
        b.addBox(0f, 0.046f, -0.145f, 0.006f, 0.010f, 0.008f, 0.24f, 0.25f, 0.26f)
        b.addBox(0f, 0.046f, 0.045f, 0.014f, 0.010f, 0.008f, 0.24f, 0.25f, 0.26f)
        return b.build()
    }

    /**
     * Builds first-person free hands when weapons are physically holstered
     */
    fun buildFreeHands(isFemale: Boolean = false): Mesh {
        val b = MeshBuilder()
        val sleeveR = if (isFemale) 0.42f else 0.34f
        val sleeveG = if (isFemale) 0.32f else 0.39f
        val sleeveB = if (isFemale) 0.26f else 0.24f
        val skinR = 0.84f; val skinG = 0.66f; val skinB = 0.54f

        // Left forearm & hand
        b.addBox(-0.22f, -0.18f, -0.26f, 0.07f, 0.07f, 0.22f, sleeveR, sleeveG, sleeveB)
        b.addBox(-0.20f, -0.16f, -0.40f, 0.065f, 0.055f, 0.09f, skinR, skinG, skinB)
        // Right forearm & hand
        b.addBox(0.22f, -0.18f, -0.26f, 0.07f, 0.07f, 0.22f, sleeveR, sleeveG, sleeveB)
        b.addBox(0.20f, -0.16f, -0.40f, 0.065f, 0.055f, 0.09f, skinR, skinG, skinB)
        return b.build()
    }

    /**
     * Separate 3D box magazine / stripper clip mesh animated during reload
     */
    fun buildReloadBoxMag(): Mesh {
        val b = MeshBuilder()
        b.addBox(0f, -0.05f, 0f, 0.024f, 0.14f, 0.042f, 0.16f, 0.17f, 0.19f)
        b.addBox(0f, 0.024f, 0f, 0.018f, 0.016f, 0.036f, 0.68f, 0.56f, 0.22f) // brass cartridge tips
        return b.build()
    }

    /**
     * Separate 3D drum magazine mesh animated during PPSh-41 reload
     */
    fun buildReloadDrumMag(): Mesh {
        val b = MeshBuilder()
        b.addCylinder(0f, 0f, 0f, 0.095f, 0.042f, 16, 0.15f, 0.16f, 0.18f, axis = 'X')
        b.addCylinder(0f, 0f, 0.024f, 0.030f, 0.012f, 10, 0.24f, 0.25f, 0.27f, axis = 'X')
        return b.build()
    }

    /**
     * First-person left arm & hand gripping the fresh magazine / racking the bolt during reload
     */
    fun buildReloadLeftHand(isFemale: Boolean = false): Mesh {
        val b = MeshBuilder()
        val sleeveR = if (isFemale) 0.42f else 0.34f
        val sleeveG = if (isFemale) 0.32f else 0.39f
        val sleeveB = if (isFemale) 0.26f else 0.24f
        val skinR = 0.84f; val skinG = 0.66f; val skinB = 0.54f

        // Forearm coming in from bottom-left
        b.addBox(-0.09f, -0.14f, 0.11f, 0.068f, 0.066f, 0.22f, sleeveR, sleeveG, sleeveB)
        // Wrist & palm gripping magazine/bolt
        b.addBox(-0.03f, -0.05f, 0.01f, 0.062f, 0.054f, 0.088f, skinR, skinG, skinB)
        return b.build()
    }
}

