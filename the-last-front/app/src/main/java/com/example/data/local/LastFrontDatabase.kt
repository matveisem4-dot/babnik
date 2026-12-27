package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CampaignSaveEntity::class, JournalEntryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class LastFrontDatabase : RoomDatabase() {
    abstract fun campaignDao(): CampaignDao

    companion object {
        @Volatile
        private var INSTANCE: LastFrontDatabase? = null

        fun getInstance(context: Context): LastFrontDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LastFrontDatabase::class.java,
                    "the_last_front.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
