package com.example.cander.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val startTime: Long,
    val endTime: Long,
    val rrule: String?,
    val alertMinutes: Int = 15,
    val timeZone: String = "Asia/Shanghai"
)