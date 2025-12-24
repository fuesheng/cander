package com.example.cander.data.repository

import android.content.ContentValues
import android.content.Context
import android.provider.CalendarContract
import com.example.cander.data.db.EventDao
import com.example.cander.data.entity.Event
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat

class EventRepository @Inject constructor(
    private val dao: EventDao,
    @ApplicationContext private val context: Context
) {
    suspend fun queryByPeriod(start: Long, end: Long): List<Event> =
        withContext(Dispatchers.IO) { dao.queryByPeriod(start, end) }

    suspend fun getById(id: Long): Event? = dao.getById(id)

    suspend fun insert(event: Event) = dao.insert(event)

    suspend fun update(event: Event) = dao.update(event)

    suspend fun delete(event: Event) = dao.delete(event)

    suspend fun syncToSystemCalendar(ev: Event) = withContext(Dispatchers.IO) {
        // 1. 权限检查：无 WRITE_CALENDAR 直接放弃
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_CALENDAR
            ) != PackageManager.PERMISSION_GRANTED
        ) return@withContext

        // 2. 获取系统主日历账户
        val calId = getCalendarAccount() ?: return@withContext

        // 3. 写入事件
        val cv = ContentValues().apply {
            put(CalendarContract.Events.CALENDAR_ID, calId)
            put(CalendarContract.Events.TITLE, ev.title)
            put(CalendarContract.Events.DESCRIPTION, ev.description)
            put(CalendarContract.Events.DTSTART, ev.startTime)
            put(CalendarContract.Events.DTEND, ev.endTime)
            put(CalendarContract.Events.EVENT_TIMEZONE, ev.timeZone)
            put(CalendarContract.Events.HAS_ALARM, 1)
        }
        val uri = context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, cv)
        val eventId = uri?.lastPathSegment?.toLong() ?: return@withContext

        // 4. 写入提醒
        val remind = ContentValues().apply {
            put(CalendarContract.Reminders.MINUTES, ev.alertMinutes)
            put(CalendarContract.Reminders.EVENT_ID, eventId)
            put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT)
        }
        context.contentResolver.insert(CalendarContract.Reminders.CONTENT_URI, remind)
    }

    private fun getCalendarAccount(): Long? {
        val uri = CalendarContract.Calendars.CONTENT_URI
        val cursor = context.contentResolver.query(
            uri, arrayOf(CalendarContract.Calendars._ID),
            null, null, null
        )
        return cursor?.use { if (it.moveToFirst()) it.getLong(0) else null }
    }
}