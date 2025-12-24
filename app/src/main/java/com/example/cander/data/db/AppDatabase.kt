package com.example.cander.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.cander.data.entity.Event

@Database(entities = [Event::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
}