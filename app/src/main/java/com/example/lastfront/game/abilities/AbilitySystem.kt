package com.example.lastfront.game.abilities

import com.example.lastfront.game.core.PlayableCharacter

const val ALEXEY_DURATION_SEC = 15f
const val ALEXEY_COOLDOWN_SEC = 60f

const val IVAN_DURATION_SEC = 180f // 3 minutes
const val IVAN_COOLDOWN_SEC = 150f // 2 minutes 30 seconds

const val WIFE_MELEE_STRIKE_TARGET = 10

data class AbilityStateSnapshot(
    val character: PlayableCharacter,
    val isActive: Boolean,
    val activeRemainingSec: Float,
    val cooldownRemainingSec: Float,
    val wifeMeleeCounter: Int, // 0..10
    val showAlexeyMemoryOverlay: Boolean,
    val memoryText: String
) {
    val canActivate: Boolean
        get() = character != PlayableCharacter.WIFE && !isActive && cooldownRemainingSec <= 0f

    val hudIndicatorText: String
        get() = when (character) {
            PlayableCharacter.WIFE -> {
                val shown = if (wifeMeleeCounter == 0) 0 else wifeMeleeCounter
                "ДЕСЯТЫЙ УДАР: $shown/$WIFE_MELEE_STRIKE_TARGET"
            }
            PlayableCharacter.ALEXEY -> when {
                isActive -> "ПОСЛЕДНИЙ РУБЕЖ: ${activeRemainingSec.toInt()}с"
                cooldownRemainingSec > 0f -> "ПЕРЕЗАРЯДКА: ${cooldownRemainingSec.toInt()}с"
                else -> "ПОСЛЕДНИЙ РУБЕЖ: ГОТОВО"
            }
            PlayableCharacter.IVAN_INVESTIGATION, PlayableCharacter.IVAN_LEGACY -> when {
                isActive -> {
                    val s = activeRemainingSec.toInt()
                    "Я ЕЩЁ СТОЮ: ${s / 60}:${"%02d".format(s % 60)}"
                }
                cooldownRemainingSec > 0f -> {
                    val s = cooldownRemainingSec.toInt()
                    "ПЕРЕЗАРЯДКА: ${s / 60}:${"%02d".format(s % 60)}"
                }
                else -> "Я ЕЩЁ СТОЮ: ГОТОВО"
            }
        }
}

class AbilitySystem {
    var activeCharacter: PlayableCharacter = PlayableCharacter.ALEXEY
        private set

    var isActive: Boolean = false
        private set

    var activeRemainingSec: Float = 0f
        private set

    var cooldownRemainingSec: Float = 0f
        private set

    var wifeMeleeHitCounter: Int = 0
        private set

    var isCutsceneBlocked: Boolean = false
    var showMemoryOverlay: Boolean = false
        private set
    private var memoryTimerSec: Float = 0f

    private val alexeyMemoryLines = listOf(
        "Анна... держит нашу маленькую дочь у берёз. Я обязан выстоять.",
        "Письмо из дома в нагрудном кармане: «Мы ждём тебя, Алексей».",
        "Ради их улыбок — ни шагу назад. Последний рубеж!"
    )
    var currentMemoryText: String = alexeyMemoryLines.first()
        private set

    fun switchCharacter(
        character: PlayableCharacter,
        activeRemaining: Float = 0f,
        cooldownRemaining: Float = 0f,
        wifeCounter: Int = 0
    ) {
        activeCharacter = character
        activeRemainingSec = activeRemaining.coerceAtLeast(0f)
        cooldownRemainingSec = cooldownRemaining.coerceAtLeast(0f)
        isActive = activeRemainingSec > 0f && character != PlayableCharacter.WIFE
        wifeMeleeHitCounter = if (character == PlayableCharacter.WIFE) wifeCounter.coerceIn(0, 9) else 0
        showMemoryOverlay = false
        memoryTimerSec = 0f
    }

    /**
     * Attempts to activate the current character's active ability.
     * Returns true if activation succeeded.
     */
    fun activate(): Boolean {
        if (isCutsceneBlocked) return false
        if (activeCharacter == PlayableCharacter.WIFE) return false // Passive ability only
        if (isActive || cooldownRemainingSec > 0f) return false

        when (activeCharacter) {
            PlayableCharacter.ALEXEY -> {
                isActive = true
                activeRemainingSec = ALEXEY_DURATION_SEC
                currentMemoryText = alexeyMemoryLines[(System.currentTimeMillis() / 1000L % alexeyMemoryLines.size).toInt()]
                showMemoryOverlay = true
                memoryTimerSec = 5.5f
                return true
            }
            PlayableCharacter.IVAN_INVESTIGATION, PlayableCharacter.IVAN_LEGACY -> {
                isActive = true
                activeRemainingSec = IVAN_DURATION_SEC
                return true
            }
            PlayableCharacter.WIFE -> return false
        }
    }

    fun update(dt: Float) {
        if (isActive) {
            activeRemainingSec -= dt
            if (activeRemainingSec <= 0f) {
                activeRemainingSec = 0f
                isActive = false
                // Cooldown ALWAYS begins AFTER duration ends
                cooldownRemainingSec = when (activeCharacter) {
                    PlayableCharacter.ALEXEY -> ALEXEY_COOLDOWN_SEC
                    PlayableCharacter.IVAN_INVESTIGATION, PlayableCharacter.IVAN_LEGACY -> IVAN_COOLDOWN_SEC
                    PlayableCharacter.WIFE -> 0f
                }
            }
        } else if (cooldownRemainingSec > 0f) {
            cooldownRemainingSec = (cooldownRemainingSec - dt).coerceAtLeast(0f)
        }

        if (showMemoryOverlay) {
            memoryTimerSec -= dt
            if (memoryTimerSec <= 0f) {
                showMemoryOverlay = false
            }
        }
    }

    /**
     * True if incoming damage should be completely blocked (Alexey's Last Stand).
     */
    fun isInvulnerable(): Boolean = activeCharacter == PlayableCharacter.ALEXEY && isActive

    /**
     * Damage multiplier when receiving damage (Ivan gets enhanced toughness during "Я ЕЩЁ СТОЮ").
     */
    fun incomingDamageMultiplier(): Float {
        return when {
            isInvulnerable() -> 0f
            activeCharacter.isIvan && isActive -> 0.4f
            else -> 1.0f
        }
    }

    /**
     * True when Ivan's 2-hit knockout mechanic is active.
     */
    fun isIvanTwoHitActive(): Boolean = activeCharacter.isIvan && isActive

    /**
     * Registers a successful MELEE hit for Wife's "ДЕСЯТЫЙ УДАР".
     * Returns true if this hit is the 10th strike (instant defeat) and resets counter.
     * Gunshots MUST NOT call this method.
     */
    fun registerSuccessfulMeleeHit(): Boolean {
        if (activeCharacter != PlayableCharacter.WIFE) return false
        wifeMeleeHitCounter += 1
        return if (wifeMeleeHitCounter >= WIFE_MELEE_STRIKE_TARGET) {
            wifeMeleeHitCounter = 0
            true
        } else {
            false
        }
    }

    fun getSnapshot(): AbilityStateSnapshot = AbilityStateSnapshot(
        character = activeCharacter,
        isActive = isActive,
        activeRemainingSec = activeRemainingSec,
        cooldownRemainingSec = cooldownRemainingSec,
        wifeMeleeCounter = wifeMeleeHitCounter,
        showAlexeyMemoryOverlay = showMemoryOverlay,
        memoryText = currentMemoryText
    )
}
