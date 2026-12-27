package com.example.lastfront.game.achievements

import com.example.lastfront.game.core.AchievementCategory
import com.example.lastfront.game.core.AchievementRarity
import com.example.lastfront.game.core.CampaignEnding
import com.example.lastfront.game.core.PlayableCharacter
import com.example.lastfront.game.save.ProfileAchievementRecord
import com.example.lastfront.game.save.ProfileStatsData
import com.example.lastfront.game.world.WorldContentRegistry

// Speedrun threshold for secret funny achievement "Ай Шоу Спид" (must complete full Alexey storyline without skipping)
const val SPEEDRUN_LIMIT_SECONDS = 900L // 15 minutes

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val rarity: AchievementRarity,
    val isSecret: Boolean = false
)

data class AchievementUnlockNotification(
    val definition: AchievementDefinition,
    val unlockedAtMs: Long
)

object AchievementRegistry {
    val all: List<AchievementDefinition> = listOf(
        AchievementDefinition(
            id = "first_front",
            title = "Первый рубеж",
            description = "Завершить первую сюжетную миссию.",
            category = AchievementCategory.STORY,
            rarity = AchievementRarity.COMMON
        ),
        AchievementDefinition(
            id = "last_shot",
            title = "Последний выстрел",
            description = "Получить плохую концовку.",
            category = AchievementCategory.STORY,
            rarity = AchievementRarity.RARE
        ),
        AchievementDefinition(
            id = "legacy",
            title = "Наследие",
            description = "Получить хорошую концовку.",
            category = AchievementCategory.STORY,
            rarity = AchievementRarity.EPIC
        ),
        AchievementDefinition(
            id = "secret_truth",
            title = "Правда, которую нельзя было знать",
            description = "Открыть секретную концовку.",
            category = AchievementCategory.SECRET,
            rarity = AchievementRarity.LEGENDARY,
            isSecret = true
        ),
        AchievementDefinition(
            id = "secret_hunter",
            title = "Охотник за тайнами",
            description = "Найти все предусмотренные игрой секретные документы.",
            category = AchievementCategory.COLLECTOR,
            rarity = AchievementRarity.EPIC
        ),
        AchievementDefinition(
            id = "new_life",
            title = "Новая жизнь",
            description = "Начать кампанию за жену Алексея.",
            category = AchievementCategory.STORY,
            rarity = AchievementRarity.UNCOMMON
        ),
        AchievementDefinition(
            id = "old_friend",
            title = "Старый друг",
            description = "Начать кампанию Ивана.",
            category = AchievementCategory.STORY,
            rarity = AchievementRarity.UNCOMMON
        ),
        AchievementDefinition(
            id = "story_continues",
            title = "Продолжение истории",
            description = "Завершить одну из кампаний Ивана.",
            category = AchievementCategory.SPECIAL,
            rarity = AchievementRarity.EPIC
        ),
        AchievementDefinition(
            id = "tenth_strike_master",
            title = "Ровно десятый",
            description = "Одолеть врага усиленным десятым ударом Анны.",
            category = AchievementCategory.COMBAT,
            rarity = AchievementRarity.RARE
        ),
        AchievementDefinition(
            id = "iron_will",
            title = "Несгибаемый",
            description = "Активировать способности Алексея и Ивана.",
            category = AchievementCategory.COMBAT,
            rarity = AchievementRarity.UNCOMMON
        ),
        AchievementDefinition(
            id = "i_show_speed",
            title = "Ай Шоу Спид",
            description = "Получить плохую концовку в режиме спидрана (≤15 мин, без пропуска миссий).",
            category = AchievementCategory.FUNNY,
            rarity = AchievementRarity.SECRET,
            isSecret = true
        ),
        AchievementDefinition(
            id = "missed_nothing",
            title = "Ничего не пропустил",
            description = "Обнаружить все предусмотренные секреты мира.",
            category = AchievementCategory.EXPLORER,
            rarity = AchievementRarity.LEGENDARY
        ),
        AchievementDefinition(
            id = "legend_of_last_front",
            title = "Легенда последнего фронта",
            description = "Получить все остальные достижения.",
            category = AchievementCategory.SPECIAL,
            rarity = AchievementRarity.PLATINUM
        )
    )

    val byId: Map<String, AchievementDefinition> = all.associateBy { it.id }
    val nonPlatinumIds: Set<String> = all.filter { it.rarity != AchievementRarity.PLATINUM }.map { it.id }.toSet()
}

class AchievementManager(
    initialStats: ProfileStatsData = ProfileStatsData(),
    private val onPersist: (ProfileStatsData) -> Unit = {}
) {
    var profileStats: ProfileStatsData = initialStats
        private set

    private val pendingNotifications = ArrayDeque<AchievementUnlockNotification>()

    fun pollNextNotification(): AchievementUnlockNotification? =
        if (pendingNotifications.isNotEmpty()) pendingNotifications.removeFirst() else null

    fun isUnlocked(id: String): Boolean = profileStats.unlockedAchievements.containsKey(id)

    fun unlockedCount(): Int = profileStats.unlockedAchievements.size

    fun totalCount(): Int = AchievementRegistry.all.size

    fun completionPercent(): Int {
        val total = totalCount()
        if (total == 0) return 0
        return ((unlockedCount() * 100f) / total).toInt().coerceIn(0, 100)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        profileStats = profileStats.copy(achievementNotificationsEnabled = enabled)
        onPersist(profileStats)
    }

    /**
     * Awards an achievement once (duplicate-safe). Automatically checks Platinum completion.
     */
    fun unlock(id: String, slotNumber: Int, nowMs: Long = System.currentTimeMillis()): Boolean {
        val def = AchievementRegistry.byId[id] ?: return false
        if (profileStats.unlockedAchievements.containsKey(id)) return false

        val updated = profileStats.unlockedAchievements.toMutableMap()
        updated[id] = ProfileAchievementRecord(id = id, unlockedAtMs = nowMs, slotNumber = slotNumber)
        profileStats = profileStats.copy(unlockedAchievements = updated)

        if (profileStats.achievementNotificationsEnabled) {
            pendingNotifications.addLast(AchievementUnlockNotification(def, nowMs))
        }

        // Check Platinum achievement ("Легенда последнего фронта")
        if (id != "legend_of_last_front" && updated.keys.containsAll(AchievementRegistry.nonPlatinumIds)) {
            val platDef = AchievementRegistry.byId["legend_of_last_front"]
            if (platDef != null && !updated.containsKey(platDef.id)) {
                updated[platDef.id] = ProfileAchievementRecord(platDef.id, nowMs, slotNumber)
                profileStats = profileStats.copy(unlockedAchievements = updated)
                if (profileStats.achievementNotificationsEnabled) {
                    pendingNotifications.addLast(AchievementUnlockNotification(platDef, nowMs))
                }
            }
        }

        onPersist(profileStats)
        return true
    }

    fun recordMissionCompleted(missionId: String, chapter: Int, slotNumber: Int) {
        profileStats = profileStats.copy(totalMissionsCompleted = profileStats.totalMissionsCompleted + 1)
        if (chapter == 1 || missionId == "alexey_ch1") {
            unlock("first_front", slotNumber)
        }
        onPersist(profileStats)
    }

    fun recordSideQuestCompleted(slotNumber: Int) {
        profileStats = profileStats.copy(totalSideQuestsCompleted = profileStats.totalSideQuestsCompleted + 1)
        onPersist(profileStats)
    }

    fun recordDocumentFound(docId: String, currentSaveDocs: Set<String>, slotNumber: Int) {
        val allDocs = profileStats.totalDocumentsFound + docId
        profileStats = profileStats.copy(totalDocumentsFound = allDocs)
        val combined = allDocs + currentSaveDocs
        if (combined.containsAll(WorldContentRegistry.allSecretOrderDocIds)) {
            unlock("secret_hunter", slotNumber)
        }
        onPersist(profileStats)
    }

    fun recordSecretFound(secretId: String, currentSaveSecrets: Set<String>, slotNumber: Int) {
        val allSecrets = profileStats.totalSecretsFound + secretId
        profileStats = profileStats.copy(totalSecretsFound = allSecrets)
        val combined = allSecrets + currentSaveSecrets
        if (combined.containsAll(WorldContentRegistry.allSecretIds)) {
            unlock("missed_nothing", slotNumber)
        }
        onPersist(profileStats)
    }

    fun recordEnding(
        ending: CampaignEnding,
        slotNumber: Int,
        completedAllAlexeyMissions: Boolean,
        skippedMissionCount: Int,
        speedrunEligible: Boolean,
        speedrunSeconds: Long
    ) {
        val endings = profileStats.endingsUnlocked + ending
        var bestSpeed = profileStats.bestSpeedrunSeconds
        if (completedAllAlexeyMissions && skippedMissionCount == 0 && speedrunEligible) {
            if (bestSpeed == null || speedrunSeconds < bestSpeed) {
                bestSpeed = speedrunSeconds
            }
        }
        profileStats = profileStats.copy(
            endingsUnlocked = endings,
            bestSpeedrunSeconds = bestSpeed
        )
        when (ending) {
            CampaignEnding.BAD_LAST_SHOT -> {
                unlock("last_shot", slotNumber)
                // Strict speedrun criteria: MUST complete main storyline without skipping & within time limit
                if (completedAllAlexeyMissions && skippedMissionCount == 0 && speedrunEligible && speedrunSeconds in 1..SPEEDRUN_LIMIT_SECONDS) {
                    unlock("i_show_speed", slotNumber)
                }
            }
            CampaignEnding.GOOD_LEGACY -> unlock("legacy", slotNumber)
            CampaignEnding.SECRET_TRUTH -> unlock("secret_truth", slotNumber)
        }
        onPersist(profileStats)
    }

    fun recordCharacterStarted(character: PlayableCharacter, slotNumber: Int) {
        when (character) {
            PlayableCharacter.WIFE -> unlock("new_life", slotNumber)
            PlayableCharacter.IVAN_INVESTIGATION, PlayableCharacter.IVAN_LEGACY -> unlock("old_friend", slotNumber)
            PlayableCharacter.ALEXEY -> {}
        }
    }

    fun recordCampaignCompleted(character: PlayableCharacter, slotNumber: Int) {
        val camps = profileStats.campaignsCompleted + character
        profileStats = profileStats.copy(campaignsCompleted = camps)
        if (character.isIvan) {
            unlock("story_continues", slotNumber)
        }
        onPersist(profileStats)
    }

    fun addPlaytime(seconds: Long) {
        if (seconds <= 0L) return
        profileStats = profileStats.copy(totalPlaytimeSeconds = profileStats.totalPlaytimeSeconds + seconds)
        onPersist(profileStats)
    }

    fun syncDisplayStatsFrom(stats: ProfileStatsData) {
        // Never lose unlocked achievements when loading an older save
        val mergedAch = profileStats.unlockedAchievements + stats.unlockedAchievements
        profileStats = profileStats.copy(unlockedAchievements = mergedAch)
        onPersist(profileStats)
    }
}
