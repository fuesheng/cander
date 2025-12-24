package com.example.cander.ui.week

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.cander.data.entity.Event
import com.example.cander.viewmodel.CalendarVM
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekScreen(nav: NavController, vm: CalendarVM = hiltViewModel()) {
    val today = LocalDate.now()
    val startOfWeek = today.minusDays(today.dayOfWeek.value.toLong() - 1L)
    val weekDays = (0..6).map { startOfWeek.plusDays(it.toLong()) }

    val zone = java.time.ZoneId.systemDefault()
    val start = startOfWeek.atStartOfDay(zone).toInstant().toEpochMilli()
    val end = startOfWeek.plusDays(6).atTime(23, 59, 59).atZone(zone).toInstant().toEpochMilli()
    LaunchedEffect(startOfWeek) { vm.loadRange(start, end) }
    val events by vm.events.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "${startOfWeek.format(DateTimeFormatter.ofPattern("MM/dd"))} - " +
                                "${startOfWeek.plusDays(6).format(DateTimeFormatter.ofPattern("MM/dd"))}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { pv ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = pv.calculateStartPadding(LayoutDirection.Ltr) + 12.dp,
                top = pv.calculateTopPadding() + 12.dp,
                end = pv.calculateEndPadding(LayoutDirection.Ltr) + 12.dp,
                bottom = pv.calculateBottomPadding() + 12.dp
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            items(weekDays) { date ->
                val dayEvents = events.filter {
                    java.time.Instant.ofEpochMilli(it.startTime)
                        .atZone(zone).toLocalDate() == date
                }
                WeekDayItem(date, dayEvents, nav)
            }
        }
    }
}

@Composable
private fun WeekDayItem(date: LocalDate, events: List<Event>, nav: NavController) {
    val isToday = date == LocalDate.now()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { nav.navigate("day/${date.toEpochDay()}") },
        colors = CardDefaults.cardColors(
            containerColor = if (isToday) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface
                )
            }
            Column(modifier = Modifier.weight(2f)) {
                if (events.isEmpty()) {
                    Text(
                        text = "无日程",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    events.take(2).forEach { ev ->
                        Text(
                            text = ev.title,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (events.size > 2) {
                        Text("⋯", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}