package com.example.lastfront.game.combat

import com.example.lastfront.engine.math.Vec3

enum class WeaponHolsterSlot {
    HIP_HOLSTER,
    BACK_SLING
}

enum class WeaponDrawState {
    EQUIPPED,
    HOLSTERING,
    HOLSTERED,
    DRAWING
}

enum class WeaponType(
    val id: String,
    val displayName: String,
    val caliber: String,
    val magCapacity: Int,
    val maxReserve: Int,
    val fireInterval: Float,
    val damage: Float,
    val recoilKick: Float,
    val reloadDuration: Float,
    val baseSpread: Float,
    val isFullAuto: Boolean,
    val holsterSlot: WeaponHolsterSlot,
    val isLongWeapon: Boolean
) {
    TT33(
        id = "tt33",
        displayName = "ТТ-33 (личный)",
        caliber = "7.62×25 мм ТТ",
        magCapacity = 8,
        maxReserve = 64,
        fireInterval = 0.28f,
        damage = 42f,
        recoilKick = 1.6f,
        reloadDuration = 1.6f,
        baseSpread = 0.015f,
        isFullAuto = false,
        holsterSlot = WeaponHolsterSlot.HIP_HOLSTER,
        isLongWeapon = false
    ),
    PPSH41(
        id = "ppsh41",
        displayName = "ППШ-41",
        caliber = "7.62×25 мм ТТ",
        magCapacity = 71,
        maxReserve = 284,
        fireInterval = 0.075f,
        damage = 32f,
        recoilKick = 1.1f,
        reloadDuration = 2.4f,
        baseSpread = 0.032f,
        isFullAuto = true,
        holsterSlot = WeaponHolsterSlot.BACK_SLING,
        isLongWeapon = true
    ),
    MOSIN(
        id = "mosin",
        displayName = "Винтовка Мосина",
        caliber = "7.62×54 мм R",
        magCapacity = 5,
        maxReserve = 50,
        fireInterval = 1.15f,
        damage = 115f,
        recoilKick = 3.6f,
        reloadDuration = 2.7f,
        baseSpread = 0.003f,
        isFullAuto = false,
        holsterSlot = WeaponHolsterSlot.BACK_SLING,
        isLongWeapon = true
    ),
    MP40(
        id = "mp40",
        displayName = "МП-40",
        caliber = "9×19 мм Парабеллум",
        magCapacity = 32,
        maxReserve = 160,
        fireInterval = 0.12f,
        damage = 38f,
        recoilKick = 0.95f,
        reloadDuration = 2.1f,
        baseSpread = 0.024f,
        isFullAuto = true,
        holsterSlot = WeaponHolsterSlot.BACK_SLING,
        isLongWeapon = true
    );

    companion object {
        fun fromId(id: String): WeaponType = values().firstOrNull { it.id == id } ?: PPSH41
    }
}

class WeaponInventory {
    val weapons = mutableListOf(WeaponType.PPSH41, WeaponType.MOSIN, WeaponType.TT33)
    var selectedIndex = 0

    val currentWeapon: WeaponType?
        get() = if (drawState == WeaponDrawState.HOLSTERED || weapons.isEmpty()) null
        else weapons.getOrNull(selectedIndex)

    val activeSlotWeapon: WeaponType
        get() = weapons.getOrNull(selectedIndex) ?: WeaponType.TT33

    val holsteredWeapons: List<WeaponType>
        get() = weapons.filterIndexed { idx, _ -> idx != selectedIndex || drawState == WeaponDrawState.HOLSTERED }

    val holsteredPistol: WeaponType?
        get() = holsteredWeapons.firstOrNull { it.holsterSlot == WeaponHolsterSlot.HIP_HOLSTER }

    val slungLongWeapon: WeaponType?
        get() = holsteredWeapons.firstOrNull { it.holsterSlot == WeaponHolsterSlot.BACK_SLING }

    val areHandsFree: Boolean
        get() = drawState == WeaponDrawState.HOLSTERED

    val ammoInMag = mutableMapOf<WeaponType, Int>(
        WeaponType.TT33 to WeaponType.TT33.magCapacity,
        WeaponType.PPSH41 to WeaponType.PPSH41.magCapacity,
        WeaponType.MOSIN to WeaponType.MOSIN.magCapacity,
        WeaponType.MP40 to WeaponType.MP40.magCapacity
    )

    val ammoReserve = mutableMapOf<WeaponType, Int>(
        WeaponType.TT33 to 32,
        WeaponType.PPSH41 to 213,
        WeaponType.MOSIN to 35,
        WeaponType.MP40 to 96
    )

    var grenadesCount = 3
    var isReloading = false
    var reloadTimer = 0f
    var reloadDurationTotal = 1f
    val reloadProgress: Float
        get() = if (!isReloading || reloadDurationTotal <= 0f) 0f
        else (1f - (reloadTimer / reloadDurationTotal)).coerceIn(0f, 1f)

    var fireCooldown = 0f
    var meleeCooldown = 0f
    var meleeAnimTimer = 0f
    var isAiming = false
    var aimBlend = 0f
    var sprintBlend = 0f
    var recoilPitch = 0f
    var recoilYaw = 0f
    var recoilKickZ = 0f

    // Physical holster/draw transition state
    var drawState: WeaponDrawState = WeaponDrawState.EQUIPPED
    var drawProgress: Float = 1.0f // 0 = completely holstered, 1 = fully drawn in hands
    private var pendingSwitchIndex: Int? = null
    private var pendingHolsterOnly: Boolean = false

    // Weapon sway & bobbing
    var bobTime = 0f
    var bobOffsetX = 0f
    var bobOffsetY = 0f

    fun configureForWife() {
        weapons.clear()
        weapons.add(WeaponType.TT33)
        selectedIndex = 0
        ammoInMag.clear()
        ammoReserve.clear()
        ammoInMag[WeaponType.TT33] = WeaponType.TT33.magCapacity
        ammoReserve[WeaponType.TT33] = 24
        grenadesCount = 0
        isReloading = false
        drawState = WeaponDrawState.EQUIPPED
        drawProgress = 1f
        pendingSwitchIndex = null
        pendingHolsterOnly = false
    }

    fun configureDefaultAlexey() {
        weapons.clear()
        weapons.addAll(listOf(WeaponType.PPSH41, WeaponType.MOSIN, WeaponType.TT33))
        selectedIndex = 0
        ammoInMag[WeaponType.PPSH41] = WeaponType.PPSH41.magCapacity
        ammoInMag[WeaponType.MOSIN] = WeaponType.MOSIN.magCapacity
        ammoInMag[WeaponType.TT33] = WeaponType.TT33.magCapacity
        ammoInMag[WeaponType.MP40] = WeaponType.MP40.magCapacity
        ammoReserve[WeaponType.PPSH41] = 213
        ammoReserve[WeaponType.MOSIN] = 35
        ammoReserve[WeaponType.TT33] = 32
        ammoReserve[WeaponType.MP40] = 64
        grenadesCount = 3
        isReloading = false
        drawState = WeaponDrawState.EQUIPPED
        drawProgress = 1f
        pendingSwitchIndex = null
        pendingHolsterOnly = false
    }

    fun addWeapon(type: WeaponType, reserveAmmo: Int = type.magCapacity * 2) {
        if (!weapons.contains(type)) {
            weapons.add(type)
            ammoInMag[type] = type.magCapacity
            ammoReserve[type] = ((ammoReserve[type] ?: 0) + reserveAmmo).coerceAtMost(type.maxReserve)
        } else {
            ammoReserve[type] = ((ammoReserve[type] ?: 0) + reserveAmmo).coerceAtMost(type.maxReserve)
        }
    }

    fun addAmmo(type: WeaponType, amount: Int) {
        ammoReserve[type] = ((ammoReserve[type] ?: 0) + amount).coerceAtMost(type.maxReserve)
    }

    fun toggleHolster() {
        if (weapons.isEmpty()) return
        isReloading = false
        if (drawState == WeaponDrawState.HOLSTERED || drawState == WeaponDrawState.HOLSTERING) {
            pendingHolsterOnly = false
            pendingSwitchIndex = null
            drawState = WeaponDrawState.DRAWING
        } else {
            pendingHolsterOnly = true
            pendingSwitchIndex = null
            drawState = WeaponDrawState.HOLSTERING
        }
    }

    fun switchNext() {
        if (weapons.isEmpty()) return
        val next = (selectedIndex + 1) % weapons.size
        requestSwitch(next)
    }

    fun switchPrev() {
        if (weapons.isEmpty()) return
        val prev = if (selectedIndex > 0) selectedIndex - 1 else weapons.size - 1
        requestSwitch(prev)
    }

    fun selectWeapon(type: WeaponType) {
        val idx = weapons.indexOf(type)
        if (idx != -1) {
            requestSwitch(idx)
        }
    }

    fun requestSwitch(index: Int) {
        if (index !in weapons.indices) return
        if (index == selectedIndex && drawState == WeaponDrawState.EQUIPPED) return
        if (isReloading) isReloading = false
        isAiming = false

        if (drawState == WeaponDrawState.HOLSTERED) {
            selectedIndex = index
            pendingSwitchIndex = null
            pendingHolsterOnly = false
            drawState = WeaponDrawState.DRAWING
        } else {
            pendingSwitchIndex = index
            pendingHolsterOnly = false
            drawState = WeaponDrawState.HOLSTERING
        }
    }

    fun canFire(): Boolean {
        if (drawState != WeaponDrawState.EQUIPPED) return false
        if (isReloading) return false
        if (fireCooldown > 0f) return false
        val w = currentWeapon ?: return false
        val mag = ammoInMag[w] ?: 0
        return mag > 0
    }

    fun fire(): Boolean {
        val w = currentWeapon ?: return false
        if (!canFire()) return false
        val currentMag = ammoInMag[w] ?: 0
        ammoInMag[w] = currentMag - 1
        fireCooldown = w.fireInterval

        val kick = if (isAiming) w.recoilKick * 0.45f else w.recoilKick
        recoilPitch += kick
        recoilYaw += (Math.random().toFloat() - 0.5f) * kick * 0.4f
        recoilKickZ = (recoilKickZ + if (isAiming) 0.032f else 0.052f).coerceAtMost(0.095f)
        return true
    }

    fun triggerMelee(): Boolean {
        if (meleeCooldown > 0f) return false
        meleeCooldown = 0.55f
        meleeAnimTimer = 0.28f
        return true
    }

    fun canReload(): Boolean {
        val w = currentWeapon ?: return false
        if (drawState != WeaponDrawState.EQUIPPED) return false
        if (isReloading) return false
        val mag = ammoInMag[w] ?: 0
        val reserve = ammoReserve[w] ?: 0
        return mag < w.magCapacity && reserve > 0
    }

    fun startReload(): Boolean {
        val w = currentWeapon ?: return false
        if (!canReload()) return false
        isReloading = true
        reloadDurationTotal = w.reloadDuration
        reloadTimer = w.reloadDuration
        return true
    }

    fun update(dt: Float, isMoving: Boolean, isSprinting: Boolean = false) {
        if (fireCooldown > 0f) fireCooldown -= dt
        if (meleeCooldown > 0f) meleeCooldown -= dt
        if (meleeAnimTimer > 0f) meleeAnimTimer -= dt

        // Physical holster/draw transition (never pops out of thin air)
        val transitionSpeed = 3.2f
        when (drawState) {
            WeaponDrawState.HOLSTERING -> {
                drawProgress = (drawProgress - dt * transitionSpeed).coerceAtLeast(0f)
                if (drawProgress <= 0f) {
                    if (pendingSwitchIndex != null && !pendingHolsterOnly) {
                        selectedIndex = pendingSwitchIndex!!.coerceIn(0, (weapons.size - 1).coerceAtLeast(0))
                        pendingSwitchIndex = null
                        drawState = WeaponDrawState.DRAWING
                    } else {
                        pendingHolsterOnly = false
                        drawState = WeaponDrawState.HOLSTERED
                    }
                }
            }
            WeaponDrawState.DRAWING -> {
                drawProgress = (drawProgress + dt * transitionSpeed).coerceAtMost(1f)
                if (drawProgress >= 1f) {
                    drawState = WeaponDrawState.EQUIPPED
                }
            }
            WeaponDrawState.HOLSTERED -> { drawProgress = 0f }
            WeaponDrawState.EQUIPPED -> { drawProgress = 1f }
        }

        if (recoilPitch > 0f) {
            recoilPitch = (recoilPitch - dt * 6.5f).coerceAtLeast(0f)
        }
        recoilYaw *= (1f - dt * 5.0f).coerceIn(0f, 1f)
        recoilKickZ *= (1f - dt * 11.0f).coerceIn(0f, 1f)

        val targetAim = if (isAiming && !isReloading && drawState == WeaponDrawState.EQUIPPED) 1f else 0f
        aimBlend += (targetAim - aimBlend) * (dt * 10.5f).coerceAtMost(1f)
        val targetSprint = if (isSprinting && isMoving && !isAiming && !isReloading) 1f else 0f
        sprintBlend += (targetSprint - sprintBlend) * (dt * 8.0f).coerceAtMost(1f)

        if (isReloading) {
            val w = currentWeapon
            if (w == null) {
                isReloading = false
            } else {
                reloadTimer -= dt
                if (reloadTimer <= 0f) {
                    isReloading = false
                    val curMag = ammoInMag[w] ?: 0
                    val curRes = ammoReserve[w] ?: 0
                    val needed = w.magCapacity - curMag
                    val toLoad = needed.coerceAtMost(curRes)
                    ammoInMag[w] = curMag + toLoad
                    ammoReserve[w] = curRes - toLoad
                }
            }
        }

        if (isMoving) {
            bobTime += dt * (if (isSprinting) 11.5f else 8.2f)
            val ampScale = (1f - aimBlend * 0.78f)
            bobOffsetX = kotlin.math.sin(bobTime * 0.5f) * 0.022f * ampScale
            bobOffsetY = kotlin.math.abs(kotlin.math.cos(bobTime)) * 0.018f * ampScale
        } else {
            bobTime += dt * 1.9f
            bobOffsetX = kotlin.math.sin(bobTime) * 0.0028f * (1f - aimBlend * 0.55f)
            bobOffsetY = kotlin.math.cos(bobTime * 0.5f) * 0.0036f * (1f - aimBlend * 0.55f)
        }
    }
}

class ThrownGrenade(
    val pos: Vec3,
    val vel: Vec3,
    var fuseTime: Float = 2.8f,
    var active: Boolean = true
) {
    fun update(dt: Float, resolveCollisions: ((Vec3) -> Unit)? = null): Boolean {
        if (!active) return false
        fuseTime -= dt

        val prevX = pos.x
        val prevZ = pos.z

        // Air resistance & realistic gravity
        val airDrag = (1f - 0.18f * dt).coerceIn(0.8f, 1f)
        vel.x *= airDrag
        vel.z *= airDrag
        vel.y -= 14.5f * dt

        pos.x += vel.x * dt
        pos.y += vel.y * dt
        pos.z += vel.z * dt

        if (resolveCollisions != null && pos.y < 3.5f) {
            val beforeX = pos.x
            val beforeZ = pos.z
            resolveCollisions(pos)
            val pushedX = pos.x - beforeX
            val pushedZ = pos.z - beforeZ
            if (kotlin.math.abs(pushedX) > 0.005f) {
                vel.x = -vel.x * 0.48f
                pos.x = (prevX + pos.x) * 0.5f + pushedX * 0.5f
            }
            if (kotlin.math.abs(pushedZ) > 0.005f) {
                vel.z = -vel.z * 0.48f
                pos.z = (prevZ + pos.z) * 0.5f + pushedZ * 0.5f
            }
        }

        if (pos.y <= 0.16f) {
            pos.y = 0.16f
            if (kotlin.math.abs(vel.y) > 0.9f) {
                vel.y = -vel.y * 0.42f
            } else {
                vel.y = 0f
            }
            vel.x *= 0.64f
            vel.z *= 0.64f
        }

        if (fuseTime <= 0f) {
            active = false
            return true
        }
        return false
    }
}
