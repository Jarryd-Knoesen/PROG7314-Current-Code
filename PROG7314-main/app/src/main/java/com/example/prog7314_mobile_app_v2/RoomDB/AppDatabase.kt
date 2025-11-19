package com.example.prog7314_mobile_app_v2.RoomDB

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.prog7314_mobile_app_v2.RoomDB.Projects.ProjectDao
import com.example.prog7314_mobile_app_v2.RoomDB.Projects.ProjectEntity
import com.example.prog7314_mobile_app_v2.RoomDB.UserSession.UserSessionDao
import com.example.prog7314_mobile_app_v2.RoomDB.UserSession.UserSessionEntity



@Database(
    entities = [
        ProjectEntity::class,
        UserSessionEntity::class
    ],
    version = 3,
    exportSchema = false
)

@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun userSessionDao(): UserSessionDao


    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "property_management_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}