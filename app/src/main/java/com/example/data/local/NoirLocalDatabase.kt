package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LocalDownloadEntity::class,
        DismissedUpdateEntity::class,
        ReadNotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NoirLocalDatabase : RoomDatabase() {
    abstract fun downloadDao(): DownloadDao
    abstract fun updatePrefDao(): UpdatePrefDao
    abstract fun notificationReadDao(): NotificationReadDao

    companion object {
        @Volatile
        private var INSTANCE: NoirLocalDatabase? = null

        fun getInstance(context: Context): NoirLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoirLocalDatabase::class.java,
                    "noir_store_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
