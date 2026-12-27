package com.example.shooter

enum class WeaponType(
    val displayName: String,
    val magSize: Int,
    val damage: Int,
    val fireCooldownSec: Float,
    val reloadSec: Float,
    val spreadDeg: Float,
    val isHeavy: Boolean,
) {
    MOSIN("Винтовка Мосина", magSize = 5, damage = 90, fireCooldownSec = 0.52f, reloadSec = 1.6f, spreadDeg = 0.4f, isHeavy = true),
    PPSH("ППШ-41", magSize = 35, damage = 32, fireCooldownSec = 0.11f, reloadSec = 1.9f, spreadDeg = 2.0f, isHeavy = false),
}

enum class ShooterStatus {
    LOADING,
    PLAYING,
    VICTORY,
    DEFEAT,
}

data class ShooterHudSnapshot(
    val status: ShooterStatus = ShooterStatus.LOADING,
    val hp: Int = 100,
    val maxHp: Int = 100,
    val weapon: WeaponType = WeaponType.PPSH,
    val ammoInMag: Int = 35,
    val reserveAmmo: Int = 140,
    val isReloading: Boolean = false,
    val isAds: Boolean = false,
    val wave: Int = 1,
    val totalWaves: Int = 3,
    val enemiesAlive: Int = 4,
    val kills: Int = 0,
    val headshots: Int = 0,
    val score: Int = 0,
    val hitMarkerAlpha: Float = 0f,
    val lastHitHeadshot: Boolean = false,
    val damageFlashAlpha: Float = 0f,
    val modelLoaded: Boolean = false,
    val factoryMeshInfo: String = "",
)

/**
 * Lock-free volatile input bridge updated directly from Compose touch handlers
 * and consumed every frame inside the OpenGL ES render loop.
 */
class ShooterInputBridge {
    @Volatile var moveX: Float = 0f
    @Volatile var moveY: Float = 0f
    @Volatile var firing: Boolean = false
    @Volatile var isAds: Boolean = false

    private var pendingLookX = 0f
    private var pendingLookY = 0f
    private val lookLock = Any()

    @Volatile var pendingReload = false
    @Volatile var pendingWeaponSwitch = false
    @Volatile var pendingRestart = false

    fun addLookDelta(dx: Float, dy: Float) {
        synchronized(lookLock) {
            pendingLookX += dx
            pendingLookY += dy
        }
    }

    fun consumeLook(): Pair<Float, Float> {
        synchronized(lookLock) {
            val out = pendingLookX to pendingLookY
            pendingLookX = 0f
            pendingLookY = 0f
            return out
        }
    }
}
