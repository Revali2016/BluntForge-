package com.bluntforge.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bluntforge.app.data.dao.*
import com.bluntforge.app.data.models.*

@Database(
    entities = [
        WorkSession::class,
        Tag::class,
        TagFolder::class,
        PlanItem::class,
        PlanGroup::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workSessionDao(): WorkSessionDao
    abstract fun tagDao(): TagDao
    abstract fun tagFolderDao(): TagFolderDao
    abstract fun planItemDao(): PlanItemDao
    abstract fun planGroupDao(): PlanGroupDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "blunt_forge_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
