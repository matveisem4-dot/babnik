package com.example.data.repository

import com.example.data.content.MorozovCampaignContent
import com.example.data.content.Ww2CampaignContent
import com.example.data.local.CampaignDao
import com.example.data.local.CampaignSaveEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.model.CampaignId
import com.example.data.model.HistoricalVehicle
import com.example.data.model.StoryChoice
import com.example.data.model.StoryQuest
import kotlinx.coroutines.flow.Flow

class CampaignRepository(private val dao: CampaignDao) {

    fun observeAllSaves(): Flow<List<CampaignSaveEntity>> = dao.observeAllSaves()

    fun observeSave(campaignId: CampaignId): Flow<CampaignSaveEntity?> =
        dao.observeSave(campaignId.dbKey)

    fun observeJournal(campaignId: CampaignId): Flow<List<JournalEntryEntity>> =
        dao.observeJournal(campaignId.dbKey)

    suspend fun ensureInitialized() {
        if (dao.getSaveOnce(CampaignId.MOROZOV.dbKey) == null) {
            dao.upsertSave(defaultMorozovSave())
            dao.insertJournalEntry(
                JournalEntryEntity(
                    campaignId = CampaignId.MOROZOV.dbKey,
                    title = "Существующее сохранение активно",
                    body = "Кампания Алексея Морозова (Каменский рубеж, исследовано 42%) сохранена без изменений. Все локации, персонаж и концовки доступны независимо от расширения WWII.",
                    locationLabel = "Город Каменск",
                    tag = "Сохранение",
                )
            )
        }
        if (dao.getSaveOnce(CampaignId.WW2_EASTERN_FRONT.dbKey) == null) {
            dao.upsertSave(defaultWw2Save())
            dao.insertJournalEntry(
                JournalEntryEntity(
                    campaignId = CampaignId.WW2_EASTERN_FRONT.dbKey,
                    title = "Начало пути: лагерь «Север»",
                    body = "Старший сержант Дмитрий Соколов прибыл в расположение 214-го полка. Впереди — оборона переправы, спасение жителей Берёзовки и дорога через разрушенное Орлово.",
                    locationLabel = "Военный лагерь «Север»",
                    tag = "Глава I",
                )
            )
        }
    }

    suspend fun resetCampaign(campaignId: CampaignId) {
        dao.clearJournal(campaignId.dbKey)
        when (campaignId) {
            CampaignId.MOROZOV -> {
                dao.upsertSave(defaultMorozovSave())
                dao.insertJournalEntry(
                    JournalEntryEntity(
                        campaignId = campaignId.dbKey,
                        title = "Новая запись в Каменске",
                        body = "Вы начали повторное прохождение кампании Алексея Морозова. Сохранение WWII не затронуто.",
                        locationLabel = "Город Каменск",
                        tag = "Сброс",
                    )
                )
            }
            CampaignId.WW2_EASTERN_FRONT -> {
                dao.upsertSave(defaultWw2Save())
                dao.insertJournalEntry(
                    JournalEntryEntity(
                        campaignId = campaignId.dbKey,
                        title = "Новая запись: Восточный фронт",
                        body = "Дмитрий Соколов начинает путь сначала с лагеря «Север». Сохранение Алексея Морозова не затронуто.",
                        locationLabel = "Военный лагерь «Север»",
                        tag = "Сброс",
                    )
                )
            }
        }
    }

    suspend fun travelToLocation(campaignId: CampaignId, locationId: String, locationName: String) {
        val current = dao.getSaveOnce(campaignId.dbKey) ?: return
        val visited = current.visitedLocations() + locationId
        val updated = current.copy(
            currentLocationId = locationId,
            visitedLocationsCsv = visited.joinToString(","),
            lastUpdatedMillis = System.currentTimeMillis(),
        )
        dao.upsertSave(updated)
    }

    suspend fun applyChapterChoice(campaignId: CampaignId, chapterIndex: Int, choice: StoryChoice, locationName: String) {
        val current = dao.getSaveOnce(campaignId.dbKey) ?: return
        val decisions = current.decisions() + choice.id
        val artifacts = current.collectedArtifacts().toMutableSet()
        choice.unlockArtifactId?.let { artifacts.add(it) }
        val completed = current.completedQuests().toMutableSet()
        choice.completeQuestId?.let { completed.add(it) }
        val liberated = current.liberatedLocations().toMutableSet()
        choice.liberateLocationId?.let { liberated.add(it) }

        val maxChapter = if (campaignId == CampaignId.WW2_EASTERN_FRONT) {
            Ww2CampaignContent.chapters.lastIndex
        } else {
            MorozovCampaignContent.chapters.lastIndex
        }
        val nextChapter = (chapterIndex + 1).coerceAtMost(maxChapter)
        val newMorale = (current.morale + choice.moraleDelta).coerceIn(0, 100)
        val newCivilians = (current.civiliansSaved + choice.civiliansDelta).coerceAtLeast(0)

        val endingId = if (campaignId == CampaignId.WW2_EASTERN_FRONT && chapterIndex >= maxChapter) {
            when {
                newCivilians >= 20 && newMorale >= 80 -> "end_light"
                newMorale >= 60 -> "end_duty"
                else -> "end_memory"
            }
        } else {
            current.unlockedEndingId
        }

        val updated = current.copy(
            currentChapterIndex = nextChapter,
            morale = newMorale,
            supplies = (current.supplies + choice.suppliesDelta).coerceIn(0, 100),
            medkits = (current.medkits + choice.medkitsDelta).coerceAtLeast(0),
            fuel = (current.fuel + choice.fuelDelta).coerceIn(0, 100),
            civiliansSaved = newCivilians,
            commsRestored = current.commsRestored || choice.completeQuestId == "ww2_q_comms",
            liberatedLocationsCsv = liberated.joinToString(","),
            completedQuestsCsv = completed.joinToString(","),
            collectedArtifactsCsv = artifacts.joinToString(","),
            decisionsCsv = decisions.joinToString(","),
            unlockedEndingId = endingId,
            lastUpdatedMillis = System.currentTimeMillis(),
        )
        dao.upsertSave(updated)
        dao.insertJournalEntry(
            JournalEntryEntity(
                campaignId = campaignId.dbKey,
                title = choice.label,
                body = choice.journalText,
                locationLabel = locationName,
                tag = "Решение",
            )
        )
    }

    suspend fun completeQuest(campaignId: CampaignId, quest: StoryQuest, locationName: String) {
        val current = dao.getSaveOnce(campaignId.dbKey) ?: return
        if (quest.id in current.completedQuests()) return
        val completed = current.completedQuests() + quest.id
        val artifacts = current.collectedArtifacts().toMutableSet()
        quest.unlockArtifactId?.let { artifacts.add(it) }
        val updated = current.copy(
            morale = (current.morale + quest.rewardMorale).coerceIn(0, 100),
            supplies = (current.supplies + quest.rewardSupplies).coerceIn(0, 100),
            fuel = (current.fuel + quest.rewardFuel).coerceIn(0, 100),
            medkits = (current.medkits + quest.rewardMedkits).coerceAtLeast(0),
            civiliansSaved = (current.civiliansSaved + quest.rewardCivilians).coerceAtLeast(0),
            commsRestored = current.commsRestored || quest.id == "ww2_q_comms",
            completedQuestsCsv = completed.joinToString(","),
            collectedArtifactsCsv = artifacts.joinToString(","),
            lastUpdatedMillis = System.currentTimeMillis(),
        )
        dao.upsertSave(updated)
        dao.insertJournalEntry(
            JournalEntryEntity(
                campaignId = campaignId.dbKey,
                title = "Выполнено: ${quest.title}",
                body = quest.consequence,
                locationLabel = locationName,
                tag = quest.type.label,
            )
        )
    }

    suspend fun collectArtifact(campaignId: CampaignId, artifactId: String, title: String, locationName: String) {
        val current = dao.getSaveOnce(campaignId.dbKey) ?: return
        if (artifactId in current.collectedArtifacts()) return
        val artifacts = current.collectedArtifacts() + artifactId
        dao.upsertSave(
            current.copy(
                collectedArtifactsCsv = artifacts.joinToString(","),
                lastUpdatedMillis = System.currentTimeMillis(),
            )
        )
        dao.insertJournalEntry(
            JournalEntryEntity(
                campaignId = campaignId.dbKey,
                title = "Найден предмет: $title",
                body = "Документ или личная вещь добавлены в исторический архив кампании.",
                locationLabel = locationName,
                tag = "Архив",
            )
        )
    }

    suspend fun completeVehicleSortie(
        vehicle: HistoricalVehicle,
        fuelUsed: Int,
        hullRemaining: Int,
        repairedInField: Boolean,
        targetLocationName: String,
    ) {
        val current = dao.getSaveOnce(CampaignId.WW2_EASTERN_FRONT.dbKey) ?: return
        val visited = current.visitedLocations() + vehicle.targetLocationId
        val liberated = current.liberatedLocations().toMutableSet()
        if (vehicle.targetLocationId in setOf("ww2_fortifications", "ww2_orlov_city", "ww2_berezovka", "ww2_railway")) {
            liberated.add(vehicle.targetLocationId)
        }
        val moraleGain = if (hullRemaining >= 60) 12 else 6
        val supplyGain = if (vehicle.id == "veh_zis5") 15 else 8
        val updated = current.copy(
            currentLocationId = vehicle.targetLocationId,
            activeVehicleId = vehicle.id,
            fuel = (current.fuel - fuelUsed).coerceAtLeast(0),
            morale = (current.morale + moraleGain).coerceIn(0, 100),
            supplies = (current.supplies + supplyGain).coerceIn(0, 100),
            medkits = if (vehicle.id == "veh_zis5") current.medkits + 2 else current.medkits,
            civiliansSaved = if (vehicle.id == "veh_zis5") current.civiliansSaved + 4 else current.civiliansSaved,
            commsRestored = current.commsRestored || vehicle.id == "veh_ba64",
            visitedLocationsCsv = visited.joinToString(","),
            liberatedLocationsCsv = liberated.joinToString(","),
            lastUpdatedMillis = System.currentTimeMillis(),
        )
        dao.upsertSave(updated)
        dao.insertJournalEntry(
            JournalEntryEntity(
                campaignId = CampaignId.WW2_EASTERN_FRONT.dbKey,
                title = "Выезд: ${vehicle.name} ${vehicle.hullNumber}",
                body = "Маршрут «${vehicle.routeName}» пройден. Остаток прочности: $hullRemaining%${if (repairedInField) " (выполнен полевой ремонт)." else "."}",
                locationLabel = targetLocationName,
                tag = "Техника",
            )
        )
    }

    suspend fun recordShooterVictory(campaignId: CampaignId, kills: Int, score: Int) {
        val current = dao.getSaveOnce(campaignId.dbKey) ?: return
        val factoryId = if (campaignId == CampaignId.WW2_EASTERN_FRONT) "ww2_factory" else "mor_factory"
        val liberated = current.liberatedLocations() + factoryId
        val visited = current.visitedLocations() + factoryId
        dao.upsertSave(
            current.copy(
                currentLocationId = factoryId,
                morale = (current.morale + 15).coerceIn(0, 100),
                supplies = (current.supplies + 15).coerceIn(0, 100),
                liberatedLocationsCsv = liberated.joinToString(","),
                visitedLocationsCsv = visited.joinToString(","),
                lastUpdatedMillis = System.currentTimeMillis(),
            )
        )
        dao.insertJournalEntry(
            JournalEntryEntity(
                campaignId = campaignId.dbKey,
                title = "Штурм заброшенной фабрики завершён",
                body = "3D-сцена «Abandoned Factory» очищена. Ликвидировано целей: $kills, счёт: $score. Награда: +15 мораль, +15 припасы.",
                locationLabel = "Заброшенная фабрика",
                tag = "Бой 3D",
            )
        )
    }

    private fun defaultMorozovSave(): CampaignSaveEntity = CampaignSaveEntity(
        campaignId = CampaignId.MOROZOV.dbKey,
        currentChapterIndex = 0,
        currentLocationId = "mor_kamensk",
        morale = 78,
        supplies = 64,
        medkits = 3,
        fuel = 50,
        civiliansSaved = 12,
        visitedLocationsCsv = "mor_kamensk,mor_ges,mor_sosnovka,mor_station,mor_zarechye",
        completedQuestsCsv = "",
        collectedArtifactsCsv = "",
    )

    private fun defaultWw2Save(): CampaignSaveEntity = CampaignSaveEntity(
        campaignId = CampaignId.WW2_EASTERN_FRONT.dbKey,
        currentChapterIndex = 0,
        currentLocationId = "ww2_camp_north",
        activeVehicleId = "veh_t34",
        morale = 72,
        supplies = 60,
        medkits = 4,
        fuel = 65,
        civiliansSaved = 0,
        visitedLocationsCsv = "ww2_camp_north,ww2_fortifications",
        liberatedLocationsCsv = "ww2_camp_north",
        completedQuestsCsv = "",
        collectedArtifactsCsv = "ww2_art_order",
    )
}
