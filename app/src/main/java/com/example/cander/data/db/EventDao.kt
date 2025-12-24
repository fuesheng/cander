package com.example.cander.data.db

import androidx.room.*
import com.example.cander.data.entity.Event

@Dao
interface EventDao {

    @Query("SELECT * FROM events WHERE startTime BETWEEN :start AND :end ORDER BY startTime")
    suspend fun queryByPeriod(start: Long, end: Long): List<Event>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Event?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: Event): Long

    @Update
    suspend fun update(event: Event): Int

    @Delete
    suspend fun delete(event: Event)
}