package com.example.shooter

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Full 3D OpenGL ES 2.0 First-Person Shooter renderer.
 * Loads the user-provided Abandoned Factory glTF 2.0 model + textures directly
 * from assets/factory/, surrounds it with tactical cover, T-34/KV-2 silhouettes,
 * animated enemy soldiers, tracers, and a live 3D weapon viewmodel.
 */
class FactoryShooterRenderer(
    private val context: Context,
    private val input: ShooterInputBridge,
    private val soundEngine: ShooterSoundEngine,
    private val onHudUpdate: (ShooterHudSnapshot) -> Unit,
) : GLSurfaceView.Renderer {

    private var program = 0
    private var aPos = 0
    private var aNorm = 0
    private var aUv = 0
    private var uMvp = 0
    private var uModel = 0
    private var uColor = 0
    private var uUseTex = 0
    private var uTex = 0
    private var uFogColor = 0
    private var uFogDensity = 0
    private var uLightDir = 0
    private var uUnlit = 0

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val tempMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var screenWidth = 1280
    private var screenHeight = 720

    private var factoryModel: LoadedGltfModel? = null
    private lateinit var cubePos: FloatBuffer
    private lateinit var cubeNorm: FloatBuffer
    private lateinit var cubeUv: FloatBuffer
    private lateinit var groundPos: FloatBuffer
    private lateinit var groundNorm: FloatBuffer
    private lateinit var groundUv: FloatBuffer

    // Player state
    private var playerX = 0f
    private var playerY = 1.72f
    private var playerZ = 22f
    private var yawDeg = 0f     // 0 looks along -Z toward the factory
    private var pitchDeg = -2f
    private var hp = 100
    private var walkBobPhase = 0f

    // Weapon state
    private var weapon = WeaponType.PPSH
    private var ammoInMag = weapon.magSize
    private var reserveAmmo = 140
    private var fireCooldown = 0f
    private var reloadTimer = 0f
    private var recoilAmount = 0f
    private var muzzleFlashTimer = 0f

    // Match state
    private var status = ShooterStatus.LOADING
    private var wave = 1
    private val totalWaves = 3
    private var kills = 0
    private var headshots = 0
    private var score = 0
    private var hitMarkerAlpha = 0f
    private var lastHitHeadshot = false
    private var damageFlashAlpha = 0f
    private var lastFrameNanos = 0L
    private var lastHudPushMs = 0L

    private data class CoverBox(val x: Float, val z: Float, val halfW: Float, val halfD: Float, val height: Float, val r: Float, val g: Float, val b: Float)
    private data class Enemy(
        var x: Float,
        var z: Float,
        var homeX: Float,
        var homeZ: Float,
        var patrolPhase: Float,
        var speed: Float,
        var hp: Int,
        var maxHp: Int,
        var alive: Boolean = true,
        var fallProgress: Float = 0f,
        var shootCooldown: Float = 1.5f,
        var flashTimer: Float = 0f,
        var hitFlashTimer: Float = 0f,
    )
    private data class Tracer(
        val sx: Float, val sy: Float, val sz: Float,
        val ex: Float, val ey: Float, val ez: Float,
        var life: Float,
        val maxLife: Float,
        val isPlayer: Boolean,
    )

    private val covers = listOf(
        // Front courtyard sandbags
        CoverBox(-6.5f, 14.5f, 2.2f, 0.55f, 1.15f, 0.52f, 0.47f, 0.36f),
        CoverBox(6.8f, 14.0f, 2.2f, 0.55f, 1.15f, 0.52f, 0.47f, 0.36f),
        CoverBox(0.0f, 11.0f, 1.6f, 0.55f, 1.1f, 0.50f, 0.45f, 0.35f),
        // Wooden crates flanking the factory
        CoverBox(-11.5f, 7.5f, 1.1f, 1.1f, 1.4f, 0.44f, 0.33f, 0.21f),
        CoverBox(11.5f, 6.5f, 1.2f, 1.2f, 1.45f, 0.44f, 0.33f, 0.21f),
        CoverBox(-15.5f, -3.5f, 2.0f, 0.6f, 1.2f, 0.50f, 0.46f, 0.37f),
        CoverBox(15.5f, -2.5f, 2.0f, 0.6f, 1.2f, 0.50f, 0.46f, 0.37f),
        // Rear yard cover
        CoverBox(-8.0f, -15.5f, 2.1f, 0.6f, 1.2f, 0.49f, 0.44f, 0.35f),
        CoverBox(7.5f, -15.0f, 2.1f, 0.6f, 1.2f, 0.49f, 0.44f, 0.35f),
    )

    private val enemies = ArrayList<Enemy>()
    private val tracers = ArrayList<Tracer>()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.22f, 0.25f, 0.27f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)

        program = createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        aPos = GLES20.glGetAttribLocation(program, "aPos")
        aNorm = GLES20.glGetAttribLocation(program, "aNorm")
        aUv = GLES20.glGetAttribLocation(program, "aUv")
        uMvp = GLES20.glGetUniformLocation(program, "uMvp")
        uModel = GLES20.glGetUniformLocation(program, "uModel")
        uColor = GLES20.glGetUniformLocation(program, "uColor")
        uUseTex = GLES20.glGetUniformLocation(program, "uUseTex")
        uTex = GLES20.glGetUniformLocation(program, "uTex")
        uFogColor = GLES20.glGetUniformLocation(program, "uFogColor")
        uFogDensity = GLES20.glGetUniformLocation(program, "uFogDensity")
        uLightDir = GLES20.glGetUniformLocation(program, "uLightDir")
        uUnlit = GLES20.glGetUniformLocation(program, "uUnlit")

        buildUnitCube()
        buildGroundPlane()

        factoryModel = try {
            GltfLoader.loadFromAssets(context, "factory", targetWidth = 22f)
        } catch (_: Exception) {
            null
        }

        resetMatch()
        lastFrameNanos = System.nanoTime()
        pushHud(force = true)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        screenWidth = width.coerceAtLeast(1)
        screenHeight = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, screenWidth, screenHeight)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastFrameNanos = now

        if (input.pendingRestart) {
            input.pendingRestart = false
            resetMatch()
        }

        updateGame(dt)
        renderScene()

        val nowMs = System.currentTimeMillis()
        if (nowMs - lastHudPushMs >= 50L) {
            lastHudPushMs = nowMs
            pushHud(force = false)
        }
    }

    private fun resetMatch() {
        playerX = 0f
        playerY = 1.72f
        playerZ = 22.5f
        yawDeg = 0f
        pitchDeg = -2f
        hp = 100
        weapon = WeaponType.PPSH
        ammoInMag = weapon.magSize
        reserveAmmo = 140
        fireCooldown = 0f
        reloadTimer = 0f
        recoilAmount = 0f
        muzzleFlashTimer = 0f
        wave = 1
        kills = 0
        headshots = 0
        score = 0
        hitMarkerAlpha = 0f
        damageFlashAlpha = 0f
        tracers.clear()
        spawnWave(1)
        status = ShooterStatus.PLAYING
    }

    private fun spawnWave(waveNum: Int) {
        enemies.clear()
        val baseSpawns = listOf(
            -9.5f to 10.5f,
            9.5f to 9.5f,
            -14.5f to 0.5f,
            14.5f to 1.0f,
            -6.0f to 13.0f,
            6.0f to 12.2f,
            -12.5f to -13.0f,
            12.0f to -12.5f,
        )
        val count = when (waveNum) {
            1 -> 4
            2 -> 5
            else -> 6
        }
        val enemyHp = when (waveNum) {
            1 -> 85
            2 -> 100
            else -> 120
        }
        for (i in 0 until count) {
            val (sx, sz) = baseSpawns[i % baseSpawns.size]
            enemies.add(
                Enemy(
                    x = sx,
                    z = sz,
                    homeX = sx,
                    homeZ = sz,
                    patrolPhase = i * 1.37f,
                    speed = 1.6f + (i % 3) * 0.4f + waveNum * 0.2f,
                    hp = enemyHp,
                    maxHp = enemyHp,
                    shootCooldown = 1.4f + Random.nextFloat() * 1.6f,
                )
            )
        }
    }

    private fun updateGame(dt: Float) {
        hitMarkerAlpha = max(0f, hitMarkerAlpha - dt * 3.8f)
        damageFlashAlpha = max(0f, damageFlashAlpha - dt * 2.5f)
        recoilAmount = max(0f, recoilAmount - dt * 7.5f)
        muzzleFlashTimer = max(0f, muzzleFlashTimer - dt)
        fireCooldown = max(0f, fireCooldown - dt)

        // Update tracers
        val it = tracers.iterator()
        while (it.hasNext()) {
            val tr = it.next()
            tr.life -= dt
            if (tr.life <= 0f) it.remove()
        }

        if (status != ShooterStatus.PLAYING) return

        // Weapon switch
        if (input.pendingWeaponSwitch) {
            input.pendingWeaponSwitch = false
            weapon = if (weapon == WeaponType.PPSH) WeaponType.MOSIN else WeaponType.PPSH
            ammoInMag = weapon.magSize
            reloadTimer = 0f
            soundEngine.playReload()
        }

        // Reload
        if (input.pendingReload && reloadTimer <= 0f && ammoInMag < weapon.magSize && reserveAmmo > 0) {
            input.pendingReload = false
            reloadTimer = weapon.reloadSec
            soundEngine.playReload()
        } else {
            input.pendingReload = false
        }

        if (reloadTimer > 0f) {
            reloadTimer -= dt
            if (reloadTimer <= 0f) {
                val needed = weapon.magSize - ammoInMag
                val taken = min(needed, reserveAmmo)
                ammoInMag += taken
                reserveAmmo -= taken
            }
        }

        // Camera look
        val (lookX, lookY) = input.consumeLook()
        val sens = if (input.isAds) 0.14f else 0.24f
        yawDeg = (yawDeg + lookX * sens) % 360f
        pitchDeg = (pitchDeg - lookY * sens).coerceIn(-48f, 52f)

        // Player movement in XZ plane relative to camera yaw
        val rad = Math.toRadians(yawDeg.toDouble())
        val fwdX = sin(rad).toFloat()
        val fwdZ = -cos(rad).toFloat()
        val rightX = cos(rad).toFloat()
        val rightZ = sin(rad).toFloat()

        val speed = if (input.isAds) 3.8f else 6.6f
        val mx = input.moveX
        val my = input.moveY
        val moveLen = sqrt(mx * mx + my * my)
        if (moveLen > 0.08f) {
            val dx = (rightX * mx + fwdX * my) * speed * dt
            val dz = (rightZ * mx + fwdZ * my) * speed * dt
            val nextX = (playerX + dx).coerceIn(-25f, 25f)
            val nextZ = (playerZ + dz).coerceIn(-25f, 26f)
            if (!isBlocked(nextX, playerZ, 0.7f)) playerX = nextX
            if (!isBlocked(playerX, nextZ, 0.7f)) playerZ = nextZ
            walkBobPhase += dt * (if (input.isAds) 6f else 10f)
        }

        // Shooting
        if (input.firing && reloadTimer <= 0f && fireCooldown <= 0f) {
            if (ammoInMag > 0) {
                fireWeapon(fwdX, fwdZ)
            } else if (reserveAmmo > 0) {
                reloadTimer = weapon.reloadSec
                soundEngine.playReload()
            }
        }

        // Update enemies
        var aliveCount = 0
        for (e in enemies) {
            if (!e.alive) {
                e.fallProgress = min(1f, e.fallProgress + dt * 3.0f)
                continue
            }
            aliveCount++
            e.flashTimer = max(0f, e.flashTimer - dt)
            e.hitFlashTimer = max(0f, e.hitFlashTimer - dt)
            e.patrolPhase += dt * e.speed * 0.55f
            val tx = e.homeX + sin(e.patrolPhase) * 2.8f
            val tz = e.homeZ + cos(e.patrolPhase * 0.7f) * 1.4f
            if (!isBlocked(tx, tz, 0.55f)) {
                e.x = tx
                e.z = tz
            }

            // Enemy firing logic
            val dx = playerX - e.x
            val dz = playerZ - e.z
            val dist = sqrt(dx * dx + dz * dz)
            e.shootCooldown -= dt
            if (e.shootCooldown <= 0f && dist < 34f) {
                e.shootCooldown = (2.1f - wave * 0.25f).coerceAtLeast(1.1f) + Random.nextFloat() * 1.2f
                e.flashTimer = 0.14f
                val spread = (Random.nextFloat() - 0.5f) * 1.6f
                tracers.add(
                    Tracer(
                        sx = e.x, sy = 1.32f, sz = e.z,
                        ex = playerX + spread, ey = playerY - 0.2f, ez = playerZ,
                        life = 0.16f, maxLife = 0.16f, isPlayer = false,
                    )
                )
                val hitChance = when (wave) {
                    1 -> 0.30f
                    2 -> 0.40f
                    else -> 0.48f
                }
                if (Random.nextFloat() < hitChance && dist < 30f) {
                    val dmg = if (wave >= 3) 9 else 7
                    hp = (hp - dmg).coerceAtLeast(0)
                    damageFlashAlpha = 0.85f
                    if (hp <= 0) {
                        status = ShooterStatus.DEFEAT
                        pushHud(force = true)
                    }
                }
            }
        }

        if (aliveCount == 0 && status == ShooterStatus.PLAYING) {
            if (wave < totalWaves) {
                wave++
                hp = (hp + 25).coerceAtMost(100)
                reserveAmmo += weapon.magSize * 2
                spawnWave(wave)
            } else {
                status = ShooterStatus.VICTORY
            }
            pushHud(force = true)
        }
    }

    private fun fireWeapon(fwdX: Float, fwdZ: Float) {
        ammoInMag--
        fireCooldown = weapon.fireCooldownSec
        recoilAmount = if (weapon.isHeavy) 1.0f else 0.55f
        muzzleFlashTimer = 0.06f
        soundEngine.playGunshot(weapon.isHeavy)

        val yawRad = Math.toRadians(yawDeg.toDouble())
        val pitchRad = Math.toRadians(pitchDeg.toDouble())
        val cosP = cos(pitchRad).toFloat()
        val dirX = sin(yawRad).toFloat() * cosP
        val dirY = sin(pitchRad).toFloat()
        val dirZ = -cos(yawRad).toFloat() * cosP

        val rightX = cos(yawRad).toFloat()
        val rightZ = sin(yawRad).toFloat()
        val muzzleX = playerX + dirX * 0.8f + rightX * 0.18f
        val muzzleY = playerY - 0.14f + dirY * 0.8f
        val muzzleZ = playerZ + dirZ * 0.8f + rightZ * 0.18f

        // Ray-capsule test against all live enemies
        var bestEnemy: Enemy? = null
        var bestDist = 60f
        var bestIsHeadshot = false

        for (e in enemies) {
            if (!e.alive) continue
            val ex = e.x - playerX
            val ez = e.z - playerZ
            val t = ex * dirX + ez * dirZ
            if (t <= 0.5f || t >= bestDist) continue
            val px = playerX + dirX * t
            val py = playerY + dirY * t
            val pz = playerZ + dirZ * t
            val horizDist = sqrt((px - e.x) * (px - e.x) + (pz - e.z) * (pz - e.z))
            if (horizDist <= 0.62f && py in 0.05f..2.0f) {
                bestDist = t
                bestEnemy = e
                bestIsHeadshot = py >= 1.48f
            }
        }

        val endX = playerX + dirX * bestDist
        val endY = playerY + dirY * bestDist
        val endZ = playerZ + dirZ * bestDist
        tracers.add(Tracer(muzzleX, muzzleY, muzzleZ, endX, endY, endZ, life = 0.09f, maxLife = 0.09f, isPlayer = true))

        if (bestEnemy != null) {
            val dmg = if (bestIsHeadshot) weapon.damage * 2 else weapon.damage
            bestEnemy.hp -= dmg
            bestEnemy.hitFlashTimer = 0.14f
            hitMarkerAlpha = 1f
            lastHitHeadshot = bestIsHeadshot
            soundEngine.playHitMarker(bestIsHeadshot)
            if (bestEnemy.hp <= 0) {
                bestEnemy.alive = false
                kills++
                if (bestIsHeadshot) headshots++
                score += if (bestIsHeadshot) 250 else 150
            } else {
                score += 25
            }
        }
        pitchDeg = (pitchDeg + if (weapon.isHeavy) 1.5f else 0.45f).coerceAtMost(52f)
    }

    private fun isBlocked(x: Float, z: Float, radius: Float): Boolean {
        // Central Abandoned Factory solid core so player fights around its exterior halls
        val fw = (factoryModel?.width ?: 22f) * 0.40f
        val fd = (factoryModel?.depth ?: 16f) * 0.36f
        if (abs(x) < fw + radius && abs(z) < fd + radius) return true
        for (c in covers) {
            if (abs(x - c.x) < c.halfW + radius && abs(z - c.z) < c.halfD + radius) return true
        }
        return false
    }

    private fun renderScene() {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        val aspect = screenWidth.toFloat() / screenHeight.toFloat()
        val fov = if (input.isAds) 42f else 62f
        Matrix.perspectiveM(projMatrix, 0, fov, aspect, 0.15f, 140f)

        val bobY = if (sqrt(input.moveX * input.moveX + input.moveY * input.moveY) > 0.1f) sin(walkBobPhase) * 0.045f else 0f
        val yawRad = Math.toRadians(yawDeg.toDouble())
        val pitchRad = Math.toRadians(pitchDeg.toDouble())
        val lookX = playerX + sin(yawRad).toFloat() * cos(pitchRad).toFloat()
        val lookY = playerY + bobY + sin(pitchRad).toFloat()
        val lookZ = playerZ - cos(yawRad).toFloat() * cos(pitchRad).toFloat()

        Matrix.setLookAtM(viewMatrix, 0, playerX, playerY + bobY, playerZ, lookX, lookY, lookZ, 0f, 1f, 0f)

        // Atmosphere: overcast Eastern Front dusk fog
        GLES20.glUniform3f(uFogColor, 0.22f, 0.25f, 0.27f)
        GLES20.glUniform1f(uFogDensity, 0.020f)
        GLES20.glUniform3f(uLightDir, 0.48f, 0.78f, 0.39f)

        // 1. Ground plane
        Matrix.setIdentityM(modelMatrix, 0)
        drawBuffer(groundPos, groundNorm, groundUv, 6, 0, 0.24f, 0.23f, 0.19f, useTex = false, unlit = false)

        // Dirt road leading into factory courtyard
        drawBox(0f, 0.02f, 14f, 6.2f, 0.04f, 26f, 0.28f, 0.25f, 0.20f)

        // 2. USER'S REAL 3D ABANDONED FACTORY GLTF MODEL
        factoryModel?.let { model ->
            Matrix.setIdentityM(modelMatrix, 0)
            drawMvpUniforms()
            for (prim in model.primitives) {
                drawBuffer(
                    prim.vertexBuffer, prim.normalBuffer, prim.uvBuffer,
                    prim.vertexCount, prim.textureId,
                    prim.tintR, prim.tintG, prim.tintB,
                    useTex = prim.useTexture, unlit = false,
                )
            }
        }

        // 3. Tactical courtyard cover (sandbags, crates)
        for (c in covers) {
            drawBox(c.x, c.height * 0.5f, c.z, c.halfW * 2f, c.height, c.halfD * 2f, c.r, c.g, c.b)
        }

        // 4. Eastern Front armored silhouettes flanking the courtyard (T-34-76 & KV-2)
        drawTankT34(-15.5f, 15.5f, 28f)
        drawTankKv2(16.0f, 14.5f, -35f)

        // 5. Perimeter walls / ruined industrial fence posts
        for (i in -24..24 step 8) {
            drawBox(i.toFloat(), 1.4f, -26f, 0.45f, 2.8f, 0.45f, 0.30f, 0.28f, 0.26f)
            drawBox(i.toFloat(), 1.1f, 27f, 0.45f, 2.2f, 0.45f, 0.30f, 0.28f, 0.26f)
        }

        // 6. Animated Enemy Soldiers
        for (e in enemies) {
            drawEnemy(e)
        }

        // 7. 3D Bullet Tracers
        for (tr in tracers) {
            val mx = (tr.sx + tr.ex) * 0.5f
            val my = (tr.sy + tr.ey) * 0.5f
            val mz = (tr.sz + tr.ez) * 0.5f
            val dx = tr.ex - tr.sx
            val dy = tr.ey - tr.sy
            val dz = tr.ez - tr.sz
            val len = sqrt(dx * dx + dy * dy + dz * dz).coerceAtLeast(0.1f)
            drawTracerBeam(mx, my, mz, dx, dy, dz, len, tr.isPlayer)
        }

        // 8. First-Person 3D Weapon Viewmodel (drawn on top with cleared depth buffer)
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT)
        drawFirstPersonWeapon(bobY)
    }

    private fun drawEnemy(e: Enemy) {
        val base = FloatArray(16)
        Matrix.setIdentityM(base, 0)
        Matrix.translateM(base, 0, e.x, 0f, e.z)
        val faceAngle = Math.toDegrees(kotlin.math.atan2((playerX - e.x).toDouble(), (playerZ - e.z).toDouble())).toFloat()
        Matrix.rotateM(base, 0, faceAngle, 0f, 1f, 0f)
        if (!e.alive) {
            Matrix.rotateM(base, 0, -90f * e.fallProgress, 1f, 0f, 0f)
        }

        val hit = e.hitFlashTimer > 0f
        val coatR = if (hit) 0.95f else 0.31f
        val coatG = if (hit) 0.85f else 0.35f
        val coatB = if (hit) 0.72f else 0.30f

        // Legs
        drawPartOn(base, -0.15f, 0.42f, 0f, 0.18f, 0.84f, 0.18f, 0.22f, 0.24f, 0.21f)
        drawPartOn(base, 0.15f, 0.42f, 0f, 0.18f, 0.84f, 0.18f, 0.22f, 0.24f, 0.21f)
        // Torso
        drawPartOn(base, 0f, 1.12f, 0f, 0.52f, 0.68f, 0.28f, coatR, coatG, coatB)
        // Head + Helmet
        drawPartOn(base, 0f, 1.62f, 0f, 0.28f, 0.28f, 0.28f, 0.78f, 0.63f, 0.51f)
        drawPartOn(base, 0f, 1.77f, 0f, 0.34f, 0.18f, 0.34f, 0.24f, 0.27f, 0.24f)
        // Arms + Rifle
        drawPartOn(base, 0.26f, 1.24f, 0.28f, 0.11f, 0.11f, 0.58f, 0.16f, 0.15f, 0.14f)
        if (e.flashTimer > 0f) {
            drawPartOn(base, 0.26f, 1.25f, 0.66f, 0.24f, 0.24f, 0.24f, 1.0f, 0.78f, 0.25f, unlit = true)
        }
    }

    private fun drawTankT34(x: Float, z: Float, rotY: Float) {
        val base = FloatArray(16)
        Matrix.setIdentityM(base, 0)
        Matrix.translateM(base, 0, x, 0f, z)
        Matrix.rotateM(base, 0, rotY, 0f, 1f, 0f)
        // Tracks & hull
        drawPartOn(base, 0f, 0.65f, 0f, 2.9f, 0.95f, 5.6f, 0.27f, 0.32f, 0.22f)
        drawPartOn(base, -1.35f, 0.42f, 0f, 0.5f, 0.75f, 5.5f, 0.16f, 0.15f, 0.13f)
        drawPartOn(base, 1.35f, 0.42f, 0f, 0.5f, 0.75f, 5.5f, 0.16f, 0.15f, 0.13f)
        // Turret + 76mm barrel
        drawPartOn(base, 0f, 1.50f, 0.35f, 1.75f, 0.75f, 2.15f, 0.30f, 0.36f, 0.24f)
        drawPartOn(base, 0f, 1.52f, 2.75f, 0.16f, 0.16f, 3.1f, 0.20f, 0.23f, 0.17f)
    }

    private fun drawTankKv2(x: Float, z: Float, rotY: Float) {
        val base = FloatArray(16)
        Matrix.setIdentityM(base, 0)
        Matrix.translateM(base, 0, x, 0f, z)
        Matrix.rotateM(base, 0, rotY, 0f, 1f, 0f)
        // Heavy hull
        drawPartOn(base, 0f, 0.78f, 0f, 3.25f, 1.1f, 6.2f, 0.28f, 0.31f, 0.22f)
        // Iconic boxy KV-2 turret + short 152mm howitzer
        drawPartOn(base, 0f, 2.02f, 0.2f, 1.95f, 1.45f, 2.45f, 0.32f, 0.35f, 0.25f)
        drawPartOn(base, 0f, 2.02f, 2.15f, 0.34f, 0.34f, 1.9f, 0.22f, 0.24f, 0.18f)
    }

    private fun drawFirstPersonWeapon(bobY: Float) {
        // Draw weapon in pure camera space
        Matrix.setIdentityM(viewMatrix, 0)
        val adsLerp = if (input.isAds) 1f else 0f
        val xOff = (1f - adsLerp) * 0.24f
        val yOff = -0.22f + adsLerp * 0.06f + bobY * 0.35f - (if (reloadTimer > 0f) 0.18f else 0f)
        val zOff = -0.46f + recoilAmount * 0.07f

        val base = FloatArray(16)
        Matrix.setIdentityM(base, 0)
        Matrix.translateM(base, 0, xOff, yOff, zOff)
        Matrix.rotateM(base, 0, recoilAmount * 6.5f, 1f, 0f, 0f)
        if (reloadTimer > 0f) {
            Matrix.rotateM(base, 0, -28f, 0f, 0f, 1f)
        }

        if (weapon == WeaponType.PPSH) {
            // Wooden stock
            drawPartOn(base, 0f, -0.04f, 0.18f, 0.07f, 0.09f, 0.34f, 0.48f, 0.30f, 0.15f)
            // Receiver & perforated steel barrel shroud
            drawPartOn(base, 0f, 0.02f, -0.14f, 0.07f, 0.07f, 0.46f, 0.18f, 0.19f, 0.21f)
            // Drum magazine
            drawPartOn(base, 0f, -0.09f, -0.06f, 0.13f, 0.13f, 0.06f, 0.15f, 0.16f, 0.18f)
            if (muzzleFlashTimer > 0f) {
                drawPartOn(base, 0f, 0.02f, -0.44f, 0.15f, 0.15f, 0.15f, 1.0f, 0.85f, 0.32f, unlit = true)
            }
        } else {
            // Mosin-Nagant rifle wooden body
            drawPartOn(base, 0f, -0.03f, 0.04f, 0.065f, 0.085f, 0.62f, 0.44f, 0.26f, 0.13f)
            // Long steel barrel
            drawPartOn(base, 0f, 0.02f, -0.32f, 0.035f, 0.035f, 0.66f, 0.17f, 0.18f, 0.20f)
            // Bolt handle
            drawPartOn(base, 0.045f, 0.02f, 0.05f, 0.06f, 0.02f, 0.02f, 0.65f, 0.66f, 0.68f)
            if (muzzleFlashTimer > 0f) {
                drawPartOn(base, 0f, 0.02f, -0.70f, 0.22f, 0.22f, 0.22f, 1.0f, 0.82f, 0.30f, unlit = true)
            }
        }
    }

    private fun drawTracerBeam(mx: Float, my: Float, mz: Float, dx: Float, dy: Float, dz: Float, len: Float, isPlayer: Boolean) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, mx, my, mz)
        val yaw = Math.toDegrees(kotlin.math.atan2(dx.toDouble(), dz.toDouble())).toFloat()
        Matrix.rotateM(modelMatrix, 0, yaw, 0f, 1f, 0f)
        val pitch = -Math.toDegrees(kotlin.math.asin((dy / len).toDouble().coerceIn(-1.0, 1.0))).toFloat()
        Matrix.rotateM(modelMatrix, 0, pitch, 1f, 0f, 0f)
        Matrix.scaleM(modelMatrix, 0, 0.045f, 0.045f, min(len, 18f))
        if (isPlayer) {
            drawBuffer(cubePos, cubeNorm, cubeUv, 36, 0, 1.0f, 0.92f, 0.55f, useTex = false, unlit = true)
        } else {
            drawBuffer(cubePos, cubeNorm, cubeUv, 36, 0, 1.0f, 0.45f, 0.20f, useTex = false, unlit = true)
        }
    }

    private fun drawPartOn(
        parent: FloatArray,
        tx: Float, ty: Float, tz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        unlit: Boolean = false,
    ) {
        val local = FloatArray(16)
        Matrix.setIdentityM(local, 0)
        Matrix.translateM(local, 0, tx, ty, tz)
        Matrix.scaleM(local, 0, sx, sy, sz)
        Matrix.multiplyMM(modelMatrix, 0, parent, 0, local, 0)
        drawBuffer(cubePos, cubeNorm, cubeUv, 36, 0, r, g, b, useTex = false, unlit = unlit)
    }

    private fun drawBox(cx: Float, cy: Float, cz: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy, cz)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        drawBuffer(cubePos, cubeNorm, cubeUv, 36, 0, r, g, b, useTex = false, unlit = false)
    }

    private fun drawMvpUniforms() {
        Matrix.multiplyMM(tempMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, tempMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvp, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModel, 1, false, modelMatrix, 0)
    }

    private fun drawBuffer(
        pos: FloatBuffer,
        norm: FloatBuffer,
        uv: FloatBuffer,
        count: Int,
        texId: Int,
        r: Float,
        g: Float,
        b: Float,
        useTex: Boolean,
        unlit: Boolean,
    ) {
        drawMvpUniforms()
        GLES20.glUniform4f(uColor, r, g, b, 1f)
        GLES20.glUniform1i(uUseTex, if (useTex && texId != 0) 1 else 0)
        GLES20.glUniform1i(uUnlit, if (unlit) 1 else 0)
        if (useTex && texId != 0) {
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
            GLES20.glUniform1i(uTex, 0)
        }
        pos.position(0)
        norm.position(0)
        uv.position(0)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glEnableVertexAttribArray(aNorm)
        GLES20.glEnableVertexAttribArray(aUv)
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 0, pos)
        GLES20.glVertexAttribPointer(aNorm, 3, GLES20.GL_FLOAT, false, 0, norm)
        GLES20.glVertexAttribPointer(aUv, 2, GLES20.GL_FLOAT, false, 0, uv)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, count)
    }

    private fun pushHud(force: Boolean) {
        val alive = enemies.count { it.alive }
        val info = factoryModel?.let { "glTF: ${it.primitives.size} мешей (Abandoned Factory)" } ?: "Базовая сцена"
        if (force || status == ShooterStatus.PLAYING) {
            onHudUpdate(
                ShooterHudSnapshot(
                    status = status,
                    hp = hp,
                    maxHp = 100,
                    weapon = weapon,
                    ammoInMag = ammoInMag,
                    reserveAmmo = reserveAmmo,
                    isReloading = reloadTimer > 0f,
                    isAds = input.isAds,
                    wave = wave,
                    totalWaves = totalWaves,
                    enemiesAlive = alive,
                    kills = kills,
                    headshots = headshots,
                    score = score,
                    hitMarkerAlpha = hitMarkerAlpha,
                    lastHitHeadshot = lastHitHeadshot,
                    damageFlashAlpha = damageFlashAlpha,
                    modelLoaded = factoryModel != null,
                    factoryMeshInfo = info,
                )
            )
        }
    }

    private fun buildUnitCube() {
        val p = floatArrayOf(
            // Front (+Z)
            -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 0.5f,
            -0.5f, -0.5f, 0.5f, 0.5f, 0.5f, 0.5f, -0.5f, 0.5f, 0.5f,
            // Back (-Z)
            0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f, 0.5f, -0.5f,
            0.5f, -0.5f, -0.5f, -0.5f, 0.5f, -0.5f, 0.5f, 0.5f, -0.5f,
            // Left (-X)
            -0.5f, -0.5f, -0.5f, -0.5f, -0.5f, 0.5f, -0.5f, 0.5f, 0.5f,
            -0.5f, -0.5f, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 0.5f, -0.5f,
            // Right (+X)
            0.5f, -0.5f, 0.5f, 0.5f, -0.5f, -0.5f, 0.5f, 0.5f, -0.5f,
            0.5f, -0.5f, 0.5f, 0.5f, 0.5f, -0.5f, 0.5f, 0.5f, 0.5f,
            // Top (+Y)
            -0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, -0.5f,
            -0.5f, 0.5f, 0.5f, 0.5f, 0.5f, -0.5f, -0.5f, 0.5f, -0.5f,
            // Bottom (-Y)
            -0.5f, -0.5f, -0.5f, 0.5f, -0.5f, -0.5f, 0.5f, -0.5f, 0.5f,
            -0.5f, -0.5f, -0.5f, 0.5f, -0.5f, 0.5f, -0.5f, -0.5f, 0.5f,
        )
        val n = floatArrayOf(
            0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f,
            0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f,
            -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f,
            1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f,
            0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f,
            0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f,
        )
        val u = FloatArray(36 * 2)
        cubePos = p.toFloatBuffer()
        cubeNorm = n.toFloatBuffer()
        cubeUv = u.toFloatBuffer()
    }

    private fun buildGroundPlane() {
        val s = 68f
        val p = floatArrayOf(
            -s, 0f, -s, -s, 0f, s, s, 0f, s,
            -s, 0f, -s, s, 0f, s, s, 0f, -s,
        )
        val n = floatArrayOf(
            0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f,
            0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f,
        )
        val u = FloatArray(12)
        groundPos = p.toFloatBuffer()
        groundNorm = n.toFloatBuffer()
        groundUv = u.toFloatBuffer()
    }

    private fun createProgram(vsCode: String, fsCode: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsCode)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsCode)
        return GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }
    }

    private fun compileShader(type: Int, code: String): Int =
        GLES20.glCreateShader(type).also {
            GLES20.glShaderSource(it, code)
            GLES20.glCompileShader(it)
        }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvp;
            uniform mat4 uModel;
            attribute vec3 aPos;
            attribute vec3 aNorm;
            attribute vec2 aUv;
            varying vec3 vNormal;
            varying vec2 vUv;
            varying float vViewDist;
            void main() {
                vec4 worldPos = uModel * vec4(aPos, 1.0);
                vNormal = mat3(uModel) * aNorm;
                vUv = aUv;
                gl_Position = uMvp * vec4(aPos, 1.0);
                vViewDist = gl_Position.z;
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            uniform int uUseTex;
            uniform sampler2D uTex;
            uniform vec3 uFogColor;
            uniform float uFogDensity;
            uniform vec3 uLightDir;
            uniform int uUnlit;
            varying vec3 vNormal;
            varying vec2 vUv;
            varying float vViewDist;
            void main() {
                vec3 base = uColor.rgb;
                if (uUseTex == 1) {
                    vec3 tex = texture2D(uTex, vUv).rgb;
                    base = tex * base;
                }
                if (uUnlit == 1) {
                    gl_FragColor = vec4(base, 1.0);
                    return;
                }
                vec3 n = normalize(vNormal);
                float diff = max(abs(dot(n, normalize(uLightDir))), 0.0);
                float hemi = 0.5 + 0.5 * n.y;
                vec3 lit = base * (0.34 + 0.16 * hemi + 0.68 * diff);
                float fogFactor = exp(-pow(max(vViewDist, 0.0) * uFogDensity, 1.7));
                fogFactor = clamp(fogFactor, 0.0, 1.0);
                vec3 finalColor = mix(uFogColor, lit, fogFactor);
                gl_FragColor = vec4(finalColor, 1.0);
            }
        """
    }
}
