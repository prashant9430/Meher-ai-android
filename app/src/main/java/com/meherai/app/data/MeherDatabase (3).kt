package com.meherai.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ChatMessage::class],
    version = 1,
    exportSchema = false
)
abstract class MeherDatabase : RoomDatabase() {
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        @Volatile private var INSTANCE: MeherDatabase? = null

        fun getInstance(context: Context): MeherDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MeherDatabase::class.java,
                    "meher_ai_local.db"
                ).build().also { INSTANCE = it }
            }
    }
}
