package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.GoalEntity
import com.example.data.model.TaskEntity

@Database(
    entities = [GoalEntity::class, TaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class VisionDatabase : RoomDatabase() {

    abstract fun visionDao(): VisionDao

    companion object {
        @Volatile
        private var INSTANCE: VisionDatabase? = null

        fun getInstance(context: Context): VisionDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VisionDatabase::class.java,
                    "horizon_2027.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
