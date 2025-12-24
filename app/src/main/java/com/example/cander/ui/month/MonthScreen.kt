package com.example.cander.ui.month

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import com.example.cander.data.entity.Event
import com.example.cander.viewmodel.CalendarVM
import com.example.cander.data.lunar.Lunar

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MonthScreen(
    nav: NavController,
    currentMonth: LocalDate = LocalDate.now(),
    vm: CalendarVM = hiltViewModel()
) {
    var month by remember { mutableStateOf(currentMonth) }
    val zone = ZoneId.systemDefault()
    val start = month.withDayOfMonth(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val end = month.plusMonths(1).minusDays(1).atTime(23, 59, 59).atZone(zone).toInstant().toEpochMilli()

    LaunchedEffect(month) { vm.loadRange(start, end) }
    val events by vm.events.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = month.format(DateTimeFormatter.ofPattern("yyyy年MM月")),
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { month = month.minusMonths(1) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = { month = month.plusMonths(1) }) {
                        Icon(Icons.Default.ArrowForward, contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { nav.navigate("editor") }) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }
    ) { pv ->
        val extra = 12.dp
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            contentPadding = PaddingValues(
                start = pv.calculateStartPadding(LayoutDirection.Ltr) + extra,
                top = pv.calculateTopPadding() + extra,
                end = pv.calculateEndPadding(LayoutDirection.Ltr) + extra,
                bottom = pv.calculateBottomPadding() + extra
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            items(listOf("日", "一", "二", "三", "四", "五", "六")) { week ->
                Box(
                    Modifier
                        .padding(6.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = week,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            val firstBlank = month.dayOfWeek.value % 7
            items(firstBlank) { Spacer(Modifier) }

            items(month.lengthOfMonth()) { day ->
                val date = month.withDayOfMonth(day + 1)
                val dayEvents = events.filter {
                    java.time.Instant.ofEpochMilli(it.startTime)
                        .atZone(ZoneId.systemDefault()).toLocalDate() == date
                }
                DayCell(date, dayEvents, nav)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DayCell(
    date: LocalDate,
    events: List<Event>,
    nav: NavController
) {
    val isToday = date == LocalDate.now()
    val display = Lunar.solarToLunarShort(date)

    Card(
        onClick = { nav.navigate("day/${date.toEpochDay()}") },
        colors = CardDefaults.cardColors(
            containerColor = if (isToday) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .padding(4.dp)
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = display,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            events.take(2).forEach { ev ->
                Text(
                    text = ev.title,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            if (events.size > 2) Text("⋯", style = MaterialTheme.typography.bodyMedium)
        }
    }
}