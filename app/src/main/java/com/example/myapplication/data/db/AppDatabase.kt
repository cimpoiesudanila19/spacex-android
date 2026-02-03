package com.example.myapplication.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myapplication.data.db.dao.LaunchDao
import com.example.myapplication.data.db.entity.LaunchEntity

@Database(
    entities = [LaunchEntity::class],
    version = 3,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun launchDao(): LaunchDao
}
