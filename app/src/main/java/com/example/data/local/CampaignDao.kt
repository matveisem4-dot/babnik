package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CampaignDao {
    @Query("SELECT * FROM campaign_saves")
    fun observeAllSaves(): Flow<List<CampaignSaveEntity>>

    @Query("SELECT * FROM campaign_saves WHERE campaignId = :campaignId")
    fun observeSave(campaignId: String): Flow<CampaignSaveEntity?>

    @Query("SELECT * FROM campaign_saves WHERE campaignId = :campaignId")
    suspend fun getSaveOnce(campaignId: String): CampaignSaveEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSave(save: CampaignSaveEntity)

    @Query("SELECT * FROM journal_entries WHERE campaignId = :campaignId ORDER BY timestampMillis DESC")
    fun observeJournal(campaignId: String): Flow<List<JournalEntryEntity>>

    @Insert
    suspend fun insertJournalEntry(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries WHERE campaignId = :campaignId")
    suspend fun clearJournal(campaignId: String)
}
