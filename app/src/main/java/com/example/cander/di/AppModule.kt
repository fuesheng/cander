package com.example.cander.di

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.cander.data.db.AppDatabase
import com.example.cander.data.db.EventDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "calendar.db").build()

    @Provides
    fun provideEventDao(db: AppDatabase): EventDao = db.eventDao()
}