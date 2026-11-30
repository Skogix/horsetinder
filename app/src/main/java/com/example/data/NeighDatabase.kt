package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        HorseProfileEntity::class,
        ChatMessageEntity::class,
        UserHorseEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NeighDatabase : RoomDatabase() {
    abstract fun horseDao(): HorseDao

    companion object {
        @Volatile
        private var INSTANCE: NeighDatabase? = null

        fun getInstance(context: Context): NeighDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NeighDatabase::class.java,
                    "neigh_pasture.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
