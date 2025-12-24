package com.example.cander.ui.day

import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.example.cander.data.lunar.Lunar
import com.example.cander.viewmodel.CalendarVM
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayScreen(nav: NavController, dayEpoch: Long, vm: CalendarVM = hiltViewModel()) {
    val scope = rememberCoroutineScope()
    val date = LocalDate.ofEpochDay(dayEpoch)
    val zone = ZoneId.systemDefault()
    val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
    val end = date.atTime(23, 59, 59).atZone(zone).toInstant().toEpochMilli()
    val zodiac = Lunar.zodiacYear(date.year)

    LaunchedEffect(date) { vm.loadRange(start, end) }
    val events by vm.events.collectAsState()
    val dayEvents = events.filter {
        LocalDate.ofEpochDay(it.startTime / 86400000) == date
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = date.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = "${Lunar.solarToLunarShort(date)}  " +
                                    date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault()) +
                                    "  ${date.year}年·${zodiac}年",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = { nav.navigate("editor") }) {
                        Icon(Icons.Default.Add, contentDescription = "添加日程")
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
        LazyColumn(
            contentPadding = PaddingValues(
                start = pv.calculateStartPadding(LayoutDirection.Ltr) + 16.dp,
                top = pv.calculateTopPadding() + 16.dp,
                end = pv.calculateEndPadding(LayoutDirection.Ltr) + 16.dp,
                bottom = pv.calculateBottomPadding() + 16.dp
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            if (dayEvents.isEmpty()) {
                item {
                    Text(
                        text = "当天无日程",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium),
                        modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(dayEvents) { ev ->
                    var expanded by remember { mutableStateOf(false) }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .combinedClickable(          // ① 单击跳转，长按弹出菜单
                                onClick = { nav.navigate("editor/${ev.id}") },
                                onLongClick = { expanded = true }
                            )
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(ev.title, style = MaterialTheme.typography.headlineSmall)
                            val startTime = LocalDateTime.ofEpochSecond(ev.startTime / 1000, 0, ZoneOffset.ofTotalSeconds(zone.rules.getOffset(java.time.Instant.now()).totalSeconds))
                            val endTime   = LocalDateTime.ofEpochSecond(ev.endTime / 1000, 0, ZoneOffset.ofTotalSeconds(zone.rules.getOffset(java.time.Instant.now()).totalSeconds))
                            Text("${startTime.toLocalTime()} - ${endTime.toLocalTime()}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (ev.description.isNotBlank()) Text(ev.description, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 4.dp))
                        }

                        // ② 弹出菜单（长按出现）
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("编辑") },
                                onClick = {
                                    expanded = false
                                    nav.navigate("editor/${ev.id}")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("删除") },
                                onClick = {
                                    expanded = false
                                    scope.launch { vm.delete(ev) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}