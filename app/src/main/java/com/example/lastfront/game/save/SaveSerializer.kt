package com.example.lastfront.game.save

import com.example.lastfront.game.core.CampaignEnding
import com.example.lastfront.game.core.PlayableCharacter
import com.example.lastfront.game.core.TimeOfDayPhase
import com.example.lastfront.game.core.WeatherType
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

object SaveSerializer {

    fun computeChecksum(rawPayload: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(rawPayload.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun serializeSave(data: GameSaveData): String {
        val payloadObj = JSONObject().apply {
            put("saveId", data.saveId)
            put("slotNumber", data.slotNumber)
            put("schemaVersion", data.schemaVersion)
            put("saveType", data.saveType.name)
            put("label", data.label)
            put("timestampMs", data.timestampMs)
            put("playtimeSeconds", data.playtimeSeconds)
            put("speedrunTimerSeconds", data.speedrunTimerSeconds)
            put("isSpeedrunEligible", data.isSpeedrunEligible)
            put("skippedMissionCount", data.skippedMissionCount)
            put("activeCharacter", data.activeCharacter.name)
            put("currentChapter", data.currentChapter)
            put("highestUnlockedChapter", data.highestUnlockedChapter)
            put("lastCompletedMissionTitle", data.lastCompletedMissionTitle)
            if (data.endingReached != null) put("endingReached", data.endingReached.name)
            put("reputation", data.reputation)
            put("detentionCount", data.detentionCount)
            put("totalFinesPaid", data.totalFinesPaid)
            put("discoveredRegions", toJsonArray(data.discoveredRegions))
            put("decisionsMade", toStringMap(data.decisionsMade))
            put("npcRelationships", toIntMap(data.npcRelationships))
            put("npcMemories", JSONObject().apply {
                data.npcMemories.forEach { (k, v) -> put(k, toJsonArray(v)) }
            })
            put("foundDocuments", toJsonArray(data.foundDocuments))
            put("foundLetters", toJsonArray(data.foundLetters))
            put("foundSecrets", toJsonArray(data.foundSecrets))
            put("completedMissions", toJsonArray(data.completedMissions))
            put("completedSideQuests", toJsonArray(data.completedSideQuests))
            put("defeatedEnemiesCount", data.defeatedEnemiesCount)
            put("currentRegionId", data.currentRegionId)
            put("worldTimeHours", data.worldTimeHours.toDouble())
            put("weatherType", data.weatherType.name)
            put("timePhase", data.timePhase.name)
            put("worldFlags", toJsonArray(data.worldFlags))
            put("alexeyState", serializeSnapshot(data.alexeyState))
            data.wifeState?.let { put("wifeState", serializeSnapshot(it)) }
            data.ivanInvestigationState?.let { put("ivanInvestigationState", serializeSnapshot(it)) }
            data.ivanLegacyState?.let { put("ivanLegacyState", serializeSnapshot(it)) }
        }
        val payloadString = payloadObj.toString()
        val checksum = computeChecksum(payloadString)
        return JSONObject().apply {
            put("schemaVersion", data.schemaVersion)
            put("checksum", checksum)
            put("payload", payloadString)
        }.toString()
    }

    fun deserializeSave(rawJson: String, expectedSaveId: String): LoadOperationResult {
        return try {
            val wrapper = JSONObject(rawJson)
            val savedChecksum = wrapper.optString("checksum", "")
            val payloadString = wrapper.optString("payload", "")
            if (payloadString.isEmpty()) {
                return LoadOperationResult.Corrupted(expectedSaveId, "Пустые данные сохранения")
            }
            val computed = computeChecksum(payloadString)
            if (savedChecksum.isNotEmpty() && savedChecksum != computed) {
                return LoadOperationResult.Corrupted(expectedSaveId, "Нарушена контрольная сумма файла (повреждение данных)")
            }

            val obj = JSONObject(payloadString)
            val version = obj.optInt("schemaVersion", 1)
            val endingName = obj.optString("endingReached", "")
            val ending = if (endingName.isNotEmpty()) safeEnum<CampaignEnding>(endingName, null) else null

            val save = GameSaveData(
                saveId = obj.optString("saveId", expectedSaveId),
                slotNumber = obj.optInt("slotNumber", 1).coerceIn(1, NUM_SAVE_SLOTS),
                schemaVersion = version,
                saveType = safeEnumNonNull(obj.optString("saveType"), SaveType.MANUAL),
                label = obj.optString("label", "Сохранение"),
                timestampMs = obj.optLong("timestampMs", 0L),
                playtimeSeconds = obj.optLong("playtimeSeconds", 0L),
                speedrunTimerSeconds = obj.optLong("speedrunTimerSeconds", 0L),
                isSpeedrunEligible = obj.optBoolean("isSpeedrunEligible", true),
                skippedMissionCount = obj.optInt("skippedMissionCount", 0),
                activeCharacter = safeEnumNonNull(obj.optString("activeCharacter"), PlayableCharacter.ALEXEY),
                currentChapter = obj.optInt("currentChapter", 1).coerceAtLeast(1),
                highestUnlockedChapter = obj.optInt("highestUnlockedChapter", 1).coerceAtLeast(1),
                lastCompletedMissionTitle = obj.optString("lastCompletedMissionTitle", "Начало пути"),
                endingReached = ending,
                reputation = obj.optInt("reputation", 60).coerceIn(0, 100),
                detentionCount = obj.optInt("detentionCount", 0),
                totalFinesPaid = obj.optInt("totalFinesPaid", 0),
                discoveredRegions = fromJsonSet(obj.optJSONArray("discoveredRegions")).ifEmpty { setOf("dubovka") },
                decisionsMade = fromStringMap(obj.optJSONObject("decisionsMade")),
                npcRelationships = fromIntMap(obj.optJSONObject("npcRelationships")),
                npcMemories = fromMemoryMap(obj.optJSONObject("npcMemories")),
                foundDocuments = fromJsonSet(obj.optJSONArray("foundDocuments")),
                foundLetters = fromJsonSet(obj.optJSONArray("foundLetters")),
                foundSecrets = fromJsonSet(obj.optJSONArray("foundSecrets")),
                completedMissions = fromJsonSet(obj.optJSONArray("completedMissions")),
                completedSideQuests = fromJsonSet(obj.optJSONArray("completedSideQuests")),
                defeatedEnemiesCount = obj.optInt("defeatedEnemiesCount", 0),
                currentRegionId = obj.optString("currentRegionId", "dubovka"),
                worldTimeHours = obj.optDouble("worldTimeHours", 7.5).toFloat(),
                weatherType = safeEnumNonNull(obj.optString("weatherType"), WeatherType.FOG),
                timePhase = safeEnumNonNull(obj.optString("timePhase"), TimeOfDayPhase.DAWN),
                worldFlags = fromJsonSet(obj.optJSONArray("worldFlags")),
                alexeyState = obj.optJSONObject("alexeyState")?.let { deserializeSnapshot(it) } ?: CharacterCampaignSnapshot(),
                wifeState = obj.optJSONObject("wifeState")?.let { deserializeSnapshot(it) },
                ivanInvestigationState = obj.optJSONObject("ivanInvestigationState")?.let { deserializeSnapshot(it) },
                ivanLegacyState = obj.optJSONObject("ivanLegacyState")?.let { deserializeSnapshot(it) },
                checksum = savedChecksum
            )
            LoadOperationResult.Success(save)
        } catch (e: Exception) {
            LoadOperationResult.Corrupted(expectedSaveId, "Ошибка чтения сохранения: ${e.message}")
        }
    }

    private fun serializeSnapshot(s: CharacterCampaignSnapshot): JSONObject {
        return JSONObject().apply {
            put("moneyRubles", s.moneyRubles)
            put("health", s.health.toDouble())
            put("maxHealth", s.maxHealth.toDouble())
            put("weapons", toJsonArray(s.weapons))
            put("selectedWeaponId", s.selectedWeaponId)
            put("isHolstered", s.isHolstered)
            put("ammoInMag", toIntMap(s.ammoInMag))
            put("ammoReserve", toIntMap(s.ammoReserve))
            put("grenadesCount", s.grenadesCount)
            put("inventory", JSONArray().apply {
                s.inventory.forEach { entry ->
                    put(JSONObject().apply {
                        put("itemId", entry.itemId)
                        put("quantity", entry.quantity)
                    })
                }
            })
            put("documents", toJsonArray(s.documents))
            put("letters", toJsonArray(s.letters))
            put("secrets", toJsonArray(s.secrets))
            put("completedMissions", toJsonArray(s.completedMissions))
            put("completedSideQuests", toJsonArray(s.completedSideQuests))
            put("activeMissionId", s.activeMissionId)
            put("currentRegionId", s.currentRegionId)
            put("playerX", s.playerX.toDouble())
            put("playerY", s.playerY.toDouble())
            put("playerZ", s.playerZ.toDouble())
            put("playerYaw", s.playerYaw.toDouble())
            put("abilityActiveRemainingSec", s.abilityActiveRemainingSec.toDouble())
            put("abilityCooldownRemainingSec", s.abilityCooldownRemainingSec.toDouble())
            put("wifeMeleeHitCounter", s.wifeMeleeHitCounter)
        }
    }

    private fun deserializeSnapshot(o: JSONObject): CharacterCampaignSnapshot {
        val inv = mutableListOf<InventoryEntryData>()
        val invArr = o.optJSONArray("inventory")
        if (invArr != null) {
            for (i in 0 until invArr.length()) {
                val entry = invArr.optJSONObject(i) ?: continue
                val id = entry.optString("itemId", "")
                val qty = entry.optInt("quantity", 0)
                if (id.isNotEmpty() && qty > 0) inv.add(InventoryEntryData(id, qty))
            }
        }
        return CharacterCampaignSnapshot(
            moneyRubles = o.optInt("moneyRubles", 0),
            health = o.optDouble("health", 100.0).toFloat(),
            maxHealth = o.optDouble("maxHealth", 100.0).toFloat(),
            weapons = fromJsonList(o.optJSONArray("weapons")),
            selectedWeaponId = o.optString("selectedWeaponId", "ppsh41"),
            isHolstered = o.optBoolean("isHolstered", false),
            ammoInMag = fromIntMap(o.optJSONObject("ammoInMag")),
            ammoReserve = fromIntMap(o.optJSONObject("ammoReserve")),
            grenadesCount = o.optInt("grenadesCount", 0),
            inventory = inv,
            documents = fromJsonSet(o.optJSONArray("documents")),
            letters = fromJsonSet(o.optJSONArray("letters")),
            secrets = fromJsonSet(o.optJSONArray("secrets")),
            completedMissions = fromJsonSet(o.optJSONArray("completedMissions")),
            completedSideQuests = fromJsonSet(o.optJSONArray("completedSideQuests")),
            activeMissionId = o.optString("activeMissionId", ""),
            currentRegionId = o.optString("currentRegionId", "dubovka"),
            playerX = o.optDouble("playerX", 0.0).toFloat(),
            playerY = o.optDouble("playerY", 0.0).toFloat(),
            playerZ = o.optDouble("playerZ", 22.0).toFloat(),
            playerYaw = o.optDouble("playerYaw", 180.0).toFloat(),
            abilityActiveRemainingSec = o.optDouble("abilityActiveRemainingSec", 0.0).toFloat(),
            abilityCooldownRemainingSec = o.optDouble("abilityCooldownRemainingSec", 0.0).toFloat(),
            wifeMeleeHitCounter = o.optInt("wifeMeleeHitCounter", 0)
        )
    }

    fun serializeProfile(profile: ProfileStatsData): String {
        val achObj = JSONObject().apply {
            profile.unlockedAchievements.forEach { (id, rec) ->
                put(id, JSONObject().apply {
                    put("id", rec.id)
                    put("unlockedAtMs", rec.unlockedAtMs)
                    put("slotNumber", rec.slotNumber)
                })
            }
        }
        return JSONObject().apply {
            put("totalPlaytimeSeconds", profile.totalPlaytimeSeconds)
            put("totalMissionsCompleted", profile.totalMissionsCompleted)
            put("totalSideQuestsCompleted", profile.totalSideQuestsCompleted)
            put("totalDocumentsFound", toJsonArray(profile.totalDocumentsFound))
            put("totalSecretsFound", toJsonArray(profile.totalSecretsFound))
            put("endingsUnlocked", toJsonArray(profile.endingsUnlocked.map { it.name }))
            put("campaignsCompleted", toJsonArray(profile.campaignsCompleted.map { it.name }))
            profile.bestSpeedrunSeconds?.let { put("bestSpeedrunSeconds", it) }
            put("unlockedAchievements", achObj)
            put("achievementNotificationsEnabled", profile.achievementNotificationsEnabled)
        }.toString()
    }

    fun deserializeProfile(rawJson: String): ProfileStatsData {
        return try {
            val o = JSONObject(rawJson)
            val achMap = mutableMapOf<String, ProfileAchievementRecord>()
            val achObj = o.optJSONObject("unlockedAchievements")
            if (achObj != null) {
                val keys = achObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val recObj = achObj.optJSONObject(key) ?: continue
                    achMap[key] = ProfileAchievementRecord(
                        id = recObj.optString("id", key),
                        unlockedAtMs = recObj.optLong("unlockedAtMs", 0L),
                        slotNumber = recObj.optInt("slotNumber", 1)
                    )
                }
            }
            ProfileStatsData(
                totalPlaytimeSeconds = o.optLong("totalPlaytimeSeconds", 0L),
                totalMissionsCompleted = o.optInt("totalMissionsCompleted", 0),
                totalSideQuestsCompleted = o.optInt("totalSideQuestsCompleted", 0),
                totalDocumentsFound = fromJsonSet(o.optJSONArray("totalDocumentsFound")),
                totalSecretsFound = fromJsonSet(o.optJSONArray("totalSecretsFound")),
                endingsUnlocked = fromJsonSet(o.optJSONArray("endingsUnlocked"))
                    .mapNotNull { safeEnum<CampaignEnding>(it, null) }.toSet(),
                campaignsCompleted = fromJsonSet(o.optJSONArray("campaignsCompleted"))
                    .mapNotNull { safeEnum<PlayableCharacter>(it, null) }.toSet(),
                bestSpeedrunSeconds = if (o.has("bestSpeedrunSeconds")) o.optLong("bestSpeedrunSeconds") else null,
                unlockedAchievements = achMap,
                achievementNotificationsEnabled = o.optBoolean("achievementNotificationsEnabled", true)
            )
        } catch (_: Exception) {
            ProfileStatsData()
        }
    }

    private fun toJsonArray(items: Collection<String>): JSONArray = JSONArray().apply { items.forEach { put(it) } }
    private fun fromJsonList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optString(it, "").takeIf(String::isNotEmpty) }
    }
    private fun fromJsonSet(arr: JSONArray?): Set<String> = fromJsonList(arr).toSet()
    private fun toStringMap(m: Map<String, String>) = JSONObject().apply { m.forEach { (k, v) -> put(k, v) } }
    private fun fromStringMap(o: JSONObject?): Map<String, String> {
        if (o == null) return emptyMap()
        val res = mutableMapOf<String, String>()
        val keys = o.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            res[k] = o.optString(k, "")
        }
        return res
    }
    private fun toIntMap(m: Map<String, Int>) = JSONObject().apply { m.forEach { (k, v) -> put(k, v) } }
    private fun fromIntMap(o: JSONObject?): Map<String, Int> {
        if (o == null) return emptyMap()
        val res = mutableMapOf<String, Int>()
        val keys = o.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            res[k] = o.optInt(k, 0)
        }
        return res
    }
    private fun fromMemoryMap(o: JSONObject?): Map<String, Set<String>> {
        if (o == null) return emptyMap()
        val res = mutableMapOf<String, Set<String>>()
        val keys = o.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            res[k] = fromJsonSet(o.optJSONArray(k))
        }
        return res
    }

    private inline fun <reified T : Enum<T>> safeEnum(name: String, fallback: T?): T? {
        return try { enumValueOf<T>(name) } catch (_: Exception) { fallback }
    }

    private inline fun <reified T : Enum<T>> safeEnumNonNull(name: String, fallback: T): T {
        return try { enumValueOf<T>(name) } catch (_: Exception) { fallback }
    }
}
