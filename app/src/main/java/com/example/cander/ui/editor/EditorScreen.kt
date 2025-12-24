package com.example.cander.ui.editor

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.cander.data.entity.Event
import com.example.cander.viewmodel.CalendarVM
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(nav: NavController, eventId: Long, vm: CalendarVM = hiltViewModel()) {
    val scope = rememberCoroutineScope()
    val old by produceState<Event?>(null) {
        if (eventId != -1L) value = vm.get(eventId)
    }
    var title by remember { mutableStateOf(old?.title ?: "") }
    var desc by remember { mutableStateOf(old?.description ?: "") }
    var date by remember { mutableStateOf(LocalDate.now()) }
    var start by remember { mutableStateOf(LocalTime.of(9, 0)) }
    var end by remember { mutableStateOf(LocalTime.of(10, 0)) }

    LaunchedEffect(old) {
        old?.let {
            title = it.title
            desc = it.description
            date = LocalDate.ofEpochDay(it.startTime / 86400000)
            start = LocalTime.ofSecondOfDay((it.startTime / 1000) % 86400)
            end = LocalTime.ofSecondOfDay((it.endTime / 1000) % 86400)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (eventId == -1L) "新建日程" else "编辑日程") },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                },
                actions = {
                    TextButton(onClick = {
                        val zone = ZoneId.systemDefault()
                        val st = date.atTime(start).atZone(zone).toInstant().toEpochMilli()
                        val et = date.atTime(end).atZone(zone).toInstant().toEpochMilli()
                        scope.launch {
                            vm.save(
                                Event(
                                    id = if (eventId == -1L) 0 else eventId,
                                    title = title,
                                    description = desc,
                                    startTime = st,
                                    endTime = et,
                                    rrule = null,
                                    alertMinutes = 15
                                )
                            )
                            nav.popBackStack()
                        }
                    }) { Text("保存") }
                }
            )
        }
    ) { pv ->
        Column(Modifier.padding(pv).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("标题") })
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("备注") })
            Spacer(Modifier.height(8.dp))
            DatePickerField(date) { date = it }
            Spacer(Modifier.height(8.dp))
            TimePickerField("开始", start) { start = it }
            Spacer(Modifier.height(8.dp))
            TimePickerField("结束", end) { end = it }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerField(date: LocalDate, onDateChange: (LocalDate) -> Unit) {
    var show by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = date.toString(),
        onValueChange = {},
        label = { Text("日期") },
        readOnly = true,
        modifier = Modifier.fillMaxWidth()
    )
    TextButton(onClick = { show = true }) { Text("选择") }
    if (show) {
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = { TextButton(onClick = { show = false }) { Text("确定") } },
            dismissButton = { TextButton(onClick = { show = false }) { Text("取消") } }
        ) {
            DatePicker(
                state = rememberDatePickerState(
                    initialSelectedDateMillis = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                )
            )
        }
    }
}

@Composable
private fun TimePickerField(label: String, time: LocalTime, onTimeChange: (LocalTime) -> Unit) {
    var show by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = time.toString(),
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        modifier = Modifier.fillMaxWidth()
    )
    TextButton(onClick = { show = true }) { Text("选择") }
    if (show) {
        TimePickerDialog(
            onCancel = { show = false },
            onConfirm = { hour, minute ->
                onTimeChange(LocalTime.of(hour, minute))
                show = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    onCancel: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val state = rememberTimePickerState()
    AlertDialog(
        onDismissRequest = onCancel,
        confirmButton = { TextButton(onClick = { onConfirm(state.hour, state.minute) }) { Text("确定") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("取消") } },
        text = { TimePicker(state = state) }
    )
}