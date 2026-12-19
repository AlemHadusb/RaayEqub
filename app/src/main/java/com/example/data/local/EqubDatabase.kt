package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.EqubMember

@Database(
    entities = [EqubMember::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(EqubConverters::class)
abstract class EqubDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao

    companion object {
        @Volatile
        private var INSTANCE: EqubDatabase? = null

        fun getInstance(context: Context): EqubDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EqubDatabase::class.java,
                    "raay_equb_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
