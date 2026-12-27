package com.example.lastfront.game.ai

import com.example.lastfront.engine.math.AABB
import com.example.lastfront.engine.math.Vec3
import com.example.lastfront.engine.models.SoldierFaction
import com.example.lastfront.game.core.NPCRole
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class AIState {
    IDLE,
    PATROL,
    ALERT,
    ATTACK,
    TAKE_COVER,
    INCAPACITATED,
    DEAD
}

class EnemySoldier(
    val id: Int,
    var pos: Vec3,
    var yaw: Float = 0f,
    var health: Float = 100f,
    val maxHealth: Float = 100f,
    val patrolRadius: Float = 12f,
    val isSniper: Boolean = false,
    val isOfficer: Boolean = false,
    val groupId: Int = 0
) {
    val faction = SoldierFaction.GERMAN
    var state = AIState.PATROL
    var isDead = false
    var isIncapacitated = false
    var incapacitatedHitsTaken = 0
    var coverPos: Vec3? = null
    var alertTimer = 0f
    var isSpotted = false

    var startPos = Vec3(pos.x, pos.y, pos.z)
    var targetPos = Vec3(pos.x, pos.y, pos.z)
    var shootTimer = (1.0f + Math.random().toFloat() * 1.5f)
    var burstCount = 0
    var walkPhase = Math.random().toFloat() * 6.28f
    var deathAnimTimer = 0f
    var knockVelX = 0f
    var knockVelZ = 0f

    fun applyKnockback(dirX: Float, dirZ: Float, force: Float) {
        knockVelX += dirX * force
        knockVelZ += dirZ * force
    }

    fun getAABB(): AABB {
        return AABB(
            min = Vec3(pos.x - 0.42f, pos.y, pos.z - 0.42f),
            max = Vec3(pos.x + 0.42f, pos.y + (if (isIncapacitated) 0.9f else 1.85f), pos.z + 0.42f)
        )
    }

    fun alertBySound(soundPos: Vec3) {
        if (isDead || isIncapacitated) return
        if (pos.distanceTo(soundPos) <= 28f) {
            state = AIState.ALERT
            isSpotted = true
            targetPos.set(soundPos)
            alertTimer = 4.0f
        }
    }

    /**
     * Standard damage. Returns true if enemy JUST became defeated (died).
     */
    fun takeDamage(amount: Float): Boolean {
        if (isDead) return false
        health -= amount
        state = AIState.ATTACK
        isSpotted = true
        if (health <= 0f) {
            health = 0f
            isDead = true
            isIncapacitated = false
            state = AIState.DEAD
            return true
        }
        return false
    }

    /**
     * Ivan's "Я ЕЩЁ СТОЮ" ability rule:
     * 1st successful hit incapacitates the enemy; 2nd successful hit finishes the encounter.
     * Returns true if enemy was just permanently defeated.
     */
    fun takeIvanAbilityHit(): Boolean {
        if (isDead) return false
        if (!isIncapacitated) {
            isIncapacitated = true
            isSpotted = true
            incapacitatedHitsTaken = 1
            health = (health * 0.25f).coerceAtLeast(1f)
            state = AIState.INCAPACITATED
            return false
        } else {
            incapacitatedHitsTaken = 2
            health = 0f
            isDead = true
            state = AIState.DEAD
            return true
        }
    }

    /**
     * Wife's "ДЕСЯТЫЙ УДАР" instant melee takedown.
     */
    fun defeatImmediately(): Boolean {
        if (isDead) return false
        health = 0f
        isDead = true
        isIncapacitated = false
        state = AIState.DEAD
        return true
    }

    fun update(
        dt: Float,
        playerPos: Vec3,
        coverPoints: List<Vec3> = emptyList(),
        onShootAtPlayer: (origin: Vec3, dir: Vec3, damage: Float) -> Unit
    ) {
        if (kotlin.math.abs(knockVelX) > 0.01f || kotlin.math.abs(knockVelZ) > 0.01f) {
            pos.x += knockVelX * dt
            pos.z += knockVelZ * dt
            val damp = (1f - 7.5f * dt).coerceIn(0f, 1f)
            knockVelX *= damp
            knockVelZ *= damp
        }

        if (isDead) {
            if (deathAnimTimer < 1.0f) {
                deathAnimTimer = (deathAnimTimer + dt * 2.5f).coerceAtMost(1.0f)
            }
            return
        }

        if (isIncapacitated) {
            deathAnimTimer = (deathAnimTimer + dt * 1.2f).coerceAtMost(0.45f)
            return
        }

        val toPlayer = playerPos - pos
        val distToPlayer = toPlayer.length().coerceAtLeast(0.001f)
        val desiredYaw = (atan2(toPlayer.x, toPlayer.z) * 180f / Math.PI).toFloat()

        when (state) {
            AIState.IDLE, AIState.PATROL -> {
                val detectRange = if (isSniper) 48f else 32f
                if (distToPlayer < detectRange) {
                    state = AIState.ATTACK
                } else {
                    val dx = targetPos.x - pos.x
                    val dz = targetPos.z - pos.z
                    val distToPatrol = sqrt(dx * dx + dz * dz)
                    if (distToPatrol < 1.0f) {
                        targetPos.set(
                            startPos.x + (Math.random().toFloat() - 0.5f) * patrolRadius * 2f,
                            pos.y,
                            startPos.z + (Math.random().toFloat() - 0.5f) * patrolRadius * 2f
                        )
                    } else {
                        yaw = (atan2(dx, dz) * 180f / Math.PI).toFloat()
                        pos.x += (dx / distToPatrol) * 1.7f * dt
                        pos.z += (dz / distToPatrol) * 1.7f * dt
                        walkPhase += dt * 5.8f
                    }
                }
            }

            AIState.ALERT -> {
                alertTimer -= dt
                if (distToPlayer < 30f) {
                    state = AIState.ATTACK
                } else if (alertTimer <= 0f) {
                    state = AIState.PATROL
                } else {
                    val dx = targetPos.x - pos.x
                    val dz = targetPos.z - pos.z
                    val d = sqrt(dx * dx + dz * dz)
                    if (d > 2f) {
                        yaw = (atan2(dx, dz) * 180f / Math.PI).toFloat()
                        pos.x += (dx / d) * 2.4f * dt
                        pos.z += (dz / d) * 2.4f * dt
                        walkPhase += dt * 6.8f
                    }
                }
            }

            AIState.ATTACK -> {
                yaw = desiredYaw

                // Low HP enemies seek cover if available
                if (health < maxHealth * 0.4f && coverPoints.isNotEmpty() && coverPos == null) {
                    coverPos = coverPoints.minByOrNull { it.distanceSqTo(pos) }
                    if (coverPos != null && coverPos!!.distanceTo(pos) < 16f) {
                        state = AIState.TAKE_COVER
                        return
                    }
                }

                if (!isSniper) {
                    if (distToPlayer > 14f) {
                        pos.x += (toPlayer.x / distToPlayer) * 2.2f * dt
                        pos.z += (toPlayer.z / distToPlayer) * 2.2f * dt
                        walkPhase += dt * 7f
                    } else if (distToPlayer < 6f) {
                        pos.x -= (toPlayer.x / distToPlayer) * 1.4f * dt
                        pos.z -= (toPlayer.z / distToPlayer) * 1.4f * dt
                        walkPhase += dt * 5f
                    }
                }

                shootTimer -= dt
                if (shootTimer <= 0f) {
                    val targetBurst = if (isSniper) 1 else 3
                    if (burstCount < targetBurst) {
                        burstCount++
                        shootTimer = if (isSniper) 2.2f else 0.16f
                        val muzzle = Vec3(pos.x, pos.y + 1.3f, pos.z)
                        val spread = if (isSniper) 0.025f else 0.08f
                        val aimSpread = (Math.random().toFloat() - 0.5f) * spread
                        val aimDir = (playerPos + Vec3(0f, 1.25f, 0f) - muzzle).normalized()
                        aimDir.x += aimSpread
                        aimDir.z += aimSpread
                        val dmg = if (isSniper) 22f else if (isOfficer) 14f else 10f
                        onShootAtPlayer(muzzle, aimDir.normalized(), dmg)
                    } else {
                        burstCount = 0
                        shootTimer = (if (isSniper) 2.8f else 1.5f) + (Math.random().toFloat() * 1.1f)
                    }
                }
            }

            AIState.TAKE_COVER -> {
                val target = coverPos
                if (target != null) {
                    val dx = target.x - pos.x
                    val dz = target.z - pos.z
                    val d = sqrt(dx * dx + dz * dz)
                    if (d > 1.0f) {
                        yaw = (atan2(dx, dz) * 180f / Math.PI).toFloat()
                        pos.x += (dx / d) * 3.1f * dt
                        pos.z += (dz / d) * 3.1f * dt
                        walkPhase += dt * 8.5f
                    } else {
                        yaw = desiredYaw
                        shootTimer -= dt
                        if (shootTimer <= 0f) {
                            shootTimer = 1.6f
                            state = AIState.ATTACK
                        }
                    }
                } else {
                    state = AIState.ATTACK
                }
            }

            AIState.INCAPACITATED, AIState.DEAD -> {}
        }
    }
}

class AllySoldier(
    val name: String,
    var pos: Vec3,
    var yaw: Float = 0f,
    var health: Float = 150f,
    val maxHealth: Float = 150f,
    val followOffset: Vec3 = Vec3(-2.5f, 0f, 2.5f)
) {
    val faction = SoldierFaction.SOVIET
    var walkPhase = 0f
    var shootTimer = 1.0f
    var isDead = false
    var followPlayer = true

    fun getAABB(): AABB {
        return AABB(
            min = Vec3(pos.x - 0.35f, pos.y, pos.z - 0.35f),
            max = Vec3(pos.x + 0.35f, pos.y + 1.85f, pos.z + 0.35f)
        )
    }

    fun update(
        dt: Float,
        playerPos: Vec3,
        enemies: List<EnemySoldier>,
        onShootAtEnemy: (origin: Vec3, target: Vec3) -> Unit
    ) {
        if (isDead) return

        if (followPlayer) {
            val desiredPos = Vec3(
                playerPos.x + followOffset.x,
                playerPos.y,
                playerPos.z + followOffset.z
            )
            val toDesired = desiredPos - pos
            val distToTarget = toDesired.length()

            if (distToTarget > 1.3f) {
                val speed = if (distToTarget > 6f) 4.5f else 2.6f
                pos.x += (toDesired.x / distToTarget) * speed * dt
                pos.z += (toDesired.z / distToTarget) * speed * dt
                walkPhase += dt * (speed * 2.8f)
                yaw = (atan2(toDesired.x, toDesired.z) * 180f / Math.PI).toFloat()
            }
        }

        var nearestEnemy: EnemySoldier? = null
        var minDist = 38f
        for (e in enemies) {
            if (e.isDead || e.isIncapacitated) continue
            val d = pos.distanceTo(e.pos)
            if (d < minDist) {
                minDist = d
                nearestEnemy = e
            }
        }

        nearestEnemy?.let { enemy ->
            val toEnemy = enemy.pos - pos
            yaw = (atan2(toEnemy.x, toEnemy.z) * 180f / Math.PI).toFloat()

            shootTimer -= dt
            if (shootTimer <= 0f) {
                shootTimer = 0.45f + (Math.random().toFloat() * 0.45f)
                val muzzle = Vec3(pos.x, pos.y + 1.25f, pos.z)
                val targetPoint = Vec3(enemy.pos.x, enemy.pos.y + 1.2f, enemy.pos.z)
                onShootAtEnemy(muzzle, targetPoint)
                enemy.takeDamage(18f)
            }
        }
    }
}

class TankEntity(
    val id: Int,
    var pos: Vec3,
    var bodyYaw: Float = 0f,
    var turretYaw: Float = 0f,
    val isSoviet: Boolean = false,
    var health: Float = 400f,
    val maxHealth: Float = 400f
) {
    var isDestroyed = false
    var fireCooldown = 4.5f
    var smokeTimer = 0f

    fun getAABB(): AABB {
        return AABB(
            min = Vec3(pos.x - 1.8f, pos.y, pos.z - 3.0f),
            max = Vec3(pos.x + 1.8f, pos.y + 2.5f, pos.z + 3.0f)
        )
    }

    fun takeDamage(amount: Float): Boolean {
        if (isDestroyed) return false
        health -= amount
        if (health <= 0f) {
            health = 0f
            isDestroyed = true
            return true
        }
        return false
    }

    fun update(
        dt: Float,
        targetPos: Vec3,
        onFireCannon: (cannonPos: Vec3, targetPos: Vec3) -> Unit
    ) {
        if (isDestroyed) return

        val toTarget = targetPos - pos
        val desiredTurretYaw = (atan2(toTarget.x, toTarget.z) * 180f / Math.PI).toFloat()
        var diff = desiredTurretYaw - turretYaw
        while (diff > 180f) diff -= 360f
        while (diff < -180f) diff += 360f
        turretYaw += diff * dt * 1.5f

        fireCooldown -= dt
        if (fireCooldown <= 0f && toTarget.length() < 55f) {
            fireCooldown = 5.2f + (Math.random().toFloat() * 2.0f)
            val cannonTip = Vec3(
                pos.x + sin(turretYaw * Math.PI / 180.0).toFloat() * 4.2f,
                pos.y + 1.8f,
                pos.z + cos(turretYaw * Math.PI / 180.0).toFloat() * 4.2f
            )
            onFireCannon(cannonTip, targetPos)
        }
    }
}

data class WorldNPC(
    val id: String,
    val name: String,
    val role: NPCRole,
    var pos: Vec3,
    val homePos: Vec3 = Vec3(pos.x, pos.y, pos.z),
    val workPos: Vec3 = Vec3(pos.x + 4f, pos.y, pos.z - 3f),
    var yaw: Float = 0f,
    val personality: String,
    val defaultGreeting: String,
    val hostileGreeting: String,
    val wifeGreeting: String = defaultGreeting,
    val ivanInvestigationGreeting: String = defaultGreeting,
    val ivanLegacyGreeting: String = defaultGreeting,
    var relationship: Int = 50,
    var memoryTags: MutableSet<String> = mutableSetOf(),
    var isScared: Boolean = false,
    var walkPhase: Float = 0f,
    val shopId: String? = null,
    val region: com.example.lastfront.game.core.RegionId = com.example.lastfront.game.core.RegionId.DUBOVKA,
    val isHealer: Boolean = false
) {
    fun updateSchedule(dt: Float, timeOfDayHours: Float, playerPos: Vec3, reputation: Int) {
        val dist = pos.distanceTo(playerPos)
        // Distance-based LOD optimization: skip updates when far away
        if (dist > 65f) return

        val goal = if (timeOfDayHours in 8f..19f) workPos else homePos
        val dx = goal.x - pos.x
        val dz = goal.z - pos.z
        val d = sqrt(dx * dx + dz * dz)

        if (isScared && role == NPCRole.CIVILIAN) {
            val away = pos - playerPos
            val awayLen = away.length().coerceAtLeast(0.1f)
            if (awayLen < 12f) {
                pos.x += (away.x / awayLen) * 2.5f * dt
                pos.z += (away.z / awayLen) * 2.5f * dt
                yaw = (atan2(away.x, away.z) * 180f / Math.PI).toFloat()
                walkPhase += dt * 7f
                return
            }
        }

        if (d > 0.8f) {
            pos.x += (dx / d) * 1.3f * dt
            pos.z += (dz / d) * 1.3f * dt
            yaw = (atan2(dx, dz) * 180f / Math.PI).toFloat()
            walkPhase += dt * 4.5f
        } else if (dist < 6f) {
            val toPlayer = playerPos - pos
            yaw = (atan2(toPlayer.x, toPlayer.z) * 180f / Math.PI).toFloat()
        }

        if (reputation < 25 && role == NPCRole.CIVILIAN && dist < 8f) {
            isScared = true
        } else if (reputation >= 40) {
            isScared = false
        }
    }
}

enum class AnimalSpecies(
    val displayName: String,
    val peltItemId: String,
    val maxHealth: Float,
    val roamSpeed: Float,
    val fleeSpeed: Float,
    val halfW: Float,
    val height: Float
) {
    BIRD("Птица", "", 15f, 0.45f, 1.5f, 0.35f, 0.4f),
    DEER("Олень", "pelt_deer", 65f, 0.28f, 6.2f, 0.65f, 1.45f),
    BOAR("Кабан", "pelt_boar", 80f, 0.32f, 5.4f, 0.60f, 0.95f),
    WOLF("Волк", "pelt_wolf", 70f, 0.42f, 6.8f, 0.55f, 0.95f),
    HARE("Заяц", "pelt_hare", 25f, 0.52f, 6.5f, 0.38f, 0.52f)
}

class WildlifeEntity(
    val id: Int,
    var pos: Vec3,
    val centerPos: Vec3,
    val isBird: Boolean,
    var angle: Float = 0f,
    val radius: Float = 12f,
    val speed: Float = 0.5f,
    val species: AnimalSpecies = if (isBird) AnimalSpecies.BIRD else AnimalSpecies.DEER
) {
    var health: Float = species.maxHealth
    var isDead: Boolean = false
    var isSkinned: Boolean = false
    var deathAnimTimer: Float = 0f
    var fleeTimer: Float = 0f
    var fleeDirX: Float = 0f
    var fleeDirZ: Float = 0f
    var yaw: Float = 0f
    var walkPhase: Float = 0f

    fun getAABB(): AABB = AABB(
        min = Vec3(pos.x - species.halfW, pos.y, pos.z - species.halfW),
        max = Vec3(pos.x + species.halfW, pos.y + species.height, pos.z + species.halfW)
    )

    /**
     * Applies damage. Returns true if this hit killed the animal.
     */
    fun takeDamage(dmg: Float, fromPos: Vec3? = null): Boolean {
        if (isDead || isBird) return false
        health -= dmg
        if (health <= 0f) {
            health = 0f
            isDead = true
            fleeTimer = 0f
            return true
        }
        // Flee away from shooter/explosion
        if (fromPos != null) {
            val dx = pos.x - fromPos.x
            val dz = pos.z - fromPos.z
            val len = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
            fleeDirX = dx / len
            fleeDirZ = dz / len
        } else {
            fleeDirX = cos(angle)
            fleeDirZ = sin(angle)
        }
        fleeTimer = 4.5f
        return false
    }

    /**
     * Skins a dead ground animal once and returns the pelt item id, or null if not skinnable.
     */
    fun skin(): String? {
        if (!isDead || isSkinned || isBird || species.peltItemId.isEmpty()) return null
        isSkinned = true
        return species.peltItemId
    }

    fun update(dt: Float) {
        if (isDead) {
            deathAnimTimer = (deathAnimTimer + dt * 2.4f).coerceAtMost(1f)
            return
        }
        if (isBird) {
            angle += speed * dt
            pos.x = centerPos.x + cos(angle) * radius
            pos.z = centerPos.z + sin(angle) * radius
            pos.y = centerPos.y + sin(angle * 2.2f) * 1.5f
            yaw = (-angle * 57.3f)
            return
        }
        if (fleeTimer > 0f) {
            fleeTimer = (fleeTimer - dt).coerceAtLeast(0f)
            pos.x = (pos.x + fleeDirX * species.fleeSpeed * dt).coerceIn(-102f, 102f)
            pos.z = (pos.z + fleeDirZ * species.fleeSpeed * dt).coerceIn(-102f, 102f)
            yaw = Math.toDegrees(kotlin.math.atan2(fleeDirX.toDouble(), fleeDirZ.toDouble())).toFloat()
            walkPhase += dt * 13f
            return
        }
        val prevX = pos.x
        val prevZ = pos.z
        angle += speed * dt
        pos.x = centerPos.x + cos(angle) * radius
        pos.z = centerPos.z + sin(angle) * radius
        val dx = pos.x - prevX
        val dz = pos.z - prevZ
        if (dx * dx + dz * dz > 0.00001f) {
            yaw = Math.toDegrees(kotlin.math.atan2(dx.toDouble(), dz.toDouble())).toFloat()
            walkPhase += dt * 5.2f
        }
    }
}
