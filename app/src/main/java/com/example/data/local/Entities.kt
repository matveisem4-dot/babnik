package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "campaign_saves")
data class CampaignSaveEntity(
    @PrimaryKey val campaignId: String,
    val currentChapterIndex: Int = 0,
    val currentLocationId: String,
    val activeVehicleId: String? = null,
    val morale: Int = 75,
    val supplies: Int = 60,
    val medkits: Int = 4,
    val fuel: Int = 55,
    val civiliansSaved: Int = 0,
    val commsRestored: Boolean = false,
    val visitedLocationsCsv: String = "",
    val liberatedLocationsCsv: String = "",
    val completedQuestsCsv: String = "",
    val collectedArtifactsCsv: String = "",
    val decisionsCsv: String = "",
    val unlockedEndingId: String? = null,
    val lastUpdatedMillis: Long = System.currentTimeMillis(),
) {
    fun visitedLocations(): Set<String> = csvToSet(visitedLocationsCsv)
    fun liberatedLocations(): Set<String> = csvToSet(liberatedLocationsCsv)
    fun completedQuests(): Set<String> = csvToSet(completedQuestsCsv)
    fun collectedArtifacts(): Set<String> = csvToSet(collectedArtifactsCsv)
    fun decisions(): Set<String> = csvToSet(decisionsCsv)

    private fun csvToSet(raw: String): Set<String> =
        raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
}

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val campaignId: String,
    val title: String,
    val body: String,
    val locationLabel: String,
    val tag: String,
    val timestampMillis: Long = System.currentTimeMillis(),
)
