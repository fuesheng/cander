package com.example.cander.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cander.data.entity.Event
import com.example.cander.data.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalendarVM @Inject constructor(
    private val repo: EventRepository
) : ViewModel() {

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events

    fun loadRange(start: Long, end: Long) = viewModelScope.launch {
        _events.value = repo.queryByPeriod(start, end)
    }

    suspend fun get(id: Long): Event? = repo.getById(id)

    fun save(event: Event) = viewModelScope.launch {
        if (event.id == 0L) repo.insert(event)
        else repo.update(event)
        repo.syncToSystemCalendar(event)
        loadRange(event.startTime, event.endTime)
    }

    fun delete(event: Event) = viewModelScope.launch {
        repo.delete(event)
        loadRange(event.startTime, event.endTime)
    }
}