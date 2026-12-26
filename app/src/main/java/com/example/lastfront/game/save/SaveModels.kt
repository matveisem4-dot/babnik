package com.example.lastfront.game.save

import com.example.lastfront.game.core.CampaignEnding
import com.example.lastfront.game.core.PlayableCharacter
import com.example.lastfront.game.core.TimeOfDayPhase
import com.example.lastfront.game.core.WeatherType

const val SAVE_SCHEMA_VERSION = 2
const val MAX_TOTAL_SAVES = 250
const val NUM_SAVE_SLOTS = 3

enum class SaveType(val displayName: String) {
    MANUAL("Ручное"),
    AUTO("Автосохранение"),
    CHECKPOINT("Контрольная точка")
}

data class InventoryEntryData(
    val itemId: String,
    val quantity: Int
)

data class CharacterCampaignSnapshot(
    val moneyRubles: Int = 0,
    val health: Float = 100f,
    val maxHealth: Float = 100f,
    val weapons: List<String> = emptyList(),
    val selectedWeaponId: String = "ppsh41",
    val isHolstered: Boolean = false,
    val ammoInMag: Map<String, Int> = emptyMap(),
    val ammoReserve: Map<String, Int> = emptyMap(),
    val grenadesCount: Int = 0,
    val inventory: List<InventoryEntryData> = emptyList(),
    val documents: Set<String> = emptySet(),
    val letters: Set<String> = emptySet(),
    val secrets: Set<String> = emptySet(),
    val completedMissions: Set<String> = emptySet(),
    val completedSideQuests: Set<String> = emptySet(),
    val activeMissionId: String = "",
    val currentRegionId: String = "dubovka",
    val playerX: Float = 0f,
    val playerY: Float = 0f,
    val playerZ: Float = 22f,
    val playerYaw: Float = 180f,
    val abilityActiveRemainingSec: Float = 0f,
    val abilityCooldownRemainingSec: Float = 0f,
    val wifeMeleeHitCounter: Int = 0
)

data class GameSaveData(
    val saveId: String,
    val slotNumber: Int, // 1..3
    val schemaVersion: Int = SAVE_SCHEMA_VERSION,
    val saveType: SaveType = SaveType.MANUAL,
    val label: String = "Сохранение",
    val timestampMs: Long = System.currentTimeMillis(),
    val playtimeSeconds: Long = 0L,
    val speedrunTimerSeconds: Long = 0L,
    val isSpeedrunEligible: Boolean = true,
    val skippedMissionCount: Int = 0,
    val activeCharacter: PlayableCharacter = PlayableCharacter.ALEXEY,
    val currentChapter: Int = 1,
    val highestUnlockedChapter: Int = 1,
    val lastCompletedMissionTitle: String = "Начало пути",
    val endingReached: CampaignEnding? = null,
    val reputation: Int = 60, // 0..100
    val detentionCount: Int = 0,
    val totalFinesPaid: Int = 0,
    val discoveredRegions: Set<String> = setOf("dubovka"),
    val decisionsMade: Map<String, String> = emptyMap(), // decisionId -> optionId
    val npcRelationships: Map<String, Int> = emptyMap(),
    val npcMemories: Map<String, Set<String>> = emptyMap(),
    val foundDocuments: Set<String> = emptySet(),
    val foundLetters: Set<String> = emptySet(),
    val foundSecrets: Set<String> = emptySet(),
    val completedMissions: Set<String> = emptySet(),
    val completedSideQuests: Set<String> = emptySet(),
    val defeatedEnemiesCount: Int = 0,
    val currentRegionId: String = "dubovka",
    val worldTimeHours: Float = 7.5f,
    val weatherType: WeatherType = WeatherType.FOG,
    val timePhase: TimeOfDayPhase = TimeOfDayPhase.DAWN,
    val worldFlags: Set<String> = emptySet(),
    // Completely isolated character campaigns
    val alexeyState: CharacterCampaignSnapshot = CharacterCampaignSnapshot(),
    val wifeState: CharacterCampaignSnapshot? = null,
    val ivanInvestigationState: CharacterCampaignSnapshot? = null,
    val ivanLegacyState: CharacterCampaignSnapshot? = null,
    val checksum: String = ""
)

data class SaveSlotSummary(
    val slotNumber: Int,
    val hasSave: Boolean,
    val saveCount: Int,
    val latestSave: GameSaveData? = null
) {
    val characterName: String
        get() = latestSave?.activeCharacter?.displayName ?: "Пусто"
    val lastMission: String
        get() = latestSave?.lastCompletedMissionTitle ?: "Нет данных"
    val chapter: Int
        get() = latestSave?.currentChapter ?: 0
    val endingTitle: String
        get() = latestSave?.endingReached?.title ?: "В процессе"
    val playtimeSeconds: Long
        get() = latestSave?.playtimeSeconds ?: 0L
    val lastSaveDateMs: Long
        get() = latestSave?.timestampMs ?: 0L
    val statusText: String
        get() = if (!hasSave) "Свободный слот"
        else if (latestSave?.endingReached != null) "Концовка: ${latestSave.endingReached.subtitle}"
        else "Активен"
}

data class ProfileAchievementRecord(
    val id: String,
    val unlockedAtMs: Long,
    val slotNumber: Int
)

data class ProfileStatsData(
    val totalPlaytimeSeconds: Long = 0L,
    val totalMissionsCompleted: Int = 0,
    val totalSideQuestsCompleted: Int = 0,
    val totalDocumentsFound: Set<String> = emptySet(),
    val totalSecretsFound: Set<String> = emptySet(),
    val endingsUnlocked: Set<CampaignEnding> = emptySet(),
    val campaignsCompleted: Set<PlayableCharacter> = emptySet(),
    val bestSpeedrunSeconds: Long? = null,
    val unlockedAchievements: Map<String, ProfileAchievementRecord> = emptyMap(),
    val achievementNotificationsEnabled: Boolean = true
)

sealed class SaveOperationResult {
    data class Success(val save: GameSaveData, val totalUsed: Int) : SaveOperationResult()
    data class LimitReached(val currentTotal: Int, val maxLimit: Int = MAX_TOTAL_SAVES) : SaveOperationResult()
    data class InsufficientSpace(val requiredBytes: Long, val availableBytes: Long) : SaveOperationResult()
    data class Error(val message: String) : SaveOperationResult()
}

sealed class LoadOperationResult {
    data class Success(val save: GameSaveData) : LoadOperationResult()
    data class Corrupted(val saveId: String, val reason: String) : LoadOperationResult()
    data class NotFound(val saveId: String) : LoadOperationResult()
}
