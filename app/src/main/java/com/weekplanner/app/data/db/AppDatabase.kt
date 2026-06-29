package com.weekplanner.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.weekplanner.app.data.model.Event

@Database(entities = [Event::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
}
