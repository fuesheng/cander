package com.example.cander.ui.year

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.cander.viewmodel.CalendarVM
import java.time.LocalDate
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

@Composable
fun YearScreen(
    nav: NavController,
    vm: CalendarVM = hiltViewModel(),
    initialYear: Int = LocalDate.now().year
) {
    var currentYear by remember { mutableStateOf(initialYear) }
    val today = LocalDate.now()

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部栏 - 保持简单
        TopBar(
            currentYear = currentYear,
            today = today,
            onBack = { nav.popBackStack() },
            onPreviousYear = { currentYear-- },
            onNextYear = { currentYear++ },
            onCurrentYear = { currentYear = today.year }
        )

        // 月份网格 - 使用可靠的高度
        MonthGrid(
            year = currentYear,
            today = today,
            navController = nav
        )
    }
}

@Composable
private fun TopBar(
    currentYear: Int,
    today: LocalDate,
    onBack: () -> Unit,
    onPreviousYear: () -> Unit,
    onNextYear: () -> Unit,
    onCurrentYear: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "返回")
            }

            Text(
                text = "${currentYear}年",
                style = MaterialTheme.typography.titleLarge,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (currentYear != today.year) {
                    TextButton(
                        onClick = onCurrentYear,
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Text("今年", fontSize = 14.sp)
                    }
                }
                IconButton(onClick = onPreviousYear) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "上一年")
                }
                IconButton(onClick = onNextYear) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "下一年")
                }
            }
        }
    }
}

@Composable
private fun MonthGrid(
    year: Int,
    today: LocalDate,
    navController: NavController
) {
    // 固定高度确保显示完整
    val monthHeight = 140.dp  // 增加高度确保内容不拥挤

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        contentPadding = PaddingValues(8.dp)
    ) {
        items((1..12).toList()) { month ->
            MonthCard(
                year = year,
                month = month,
                height = monthHeight,
                today = today,
                onClick = {
                    val date = LocalDate.of(year, month, 1)
                    navController.navigate("month/${date.toEpochDay()}")
                }
            )
        }
    }
}

@Composable
private fun MonthCard(
    year: Int,
    month: Int,
    height: Dp,
    today: LocalDate,
    onClick: () -> Unit
) {
    val monthDate = LocalDate.of(year, month, 1)
    val isCurrentMonth = year == today.year && month == today.monthValue
    val daysInMonth = monthDate.lengthOfMonth()
    val firstDayOfWeek = monthDate.dayOfWeek.value % 7
    val weekDays = listOf("日", "一", "二", "三", "四", "五", "六")

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentMonth)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isCurrentMonth) 3.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. 月份标题 - 固定高度
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${month}月",
                    fontSize = 9.sp,
                    fontWeight = if (isCurrentMonth) FontWeight.Bold else FontWeight.Medium,
                    color = if (isCurrentMonth)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurface
                )
            }

            // 2. 星期行 - 固定高度，确保显示清晰
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(15.dp),
                contentAlignment = Alignment.Center
            ) {
                WeekDaysRow(weekDays)
            }

            // 3. 日期网格 - 使用剩余空间
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height - 40.dp)  // 总高度减去标题和星期行
            ) {
                DateGrid(
                    year = year,
                    month = month,
                    firstDayOfWeek = firstDayOfWeek,
                    daysInMonth = daysInMonth,
                    today = today
                )
            }
        }
    }
}

@Composable
private fun WeekDaysRow(weekDays: List<String>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        weekDays.forEachIndexed { index, day ->
            Text(
                text = day,
                fontSize = 8.sp,
                fontWeight = FontWeight.Normal,
                color = when (index) {
                    0 -> Color.Red
                    6 -> Color.Blue
                    else -> MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DateGrid(
    year: Int,
    month: Int,
    firstDayOfWeek: Int,
    daysInMonth: Int,
    today: LocalDate
) {
    // 计算总共需要的行数
    val totalCells = firstDayOfWeek + daysInMonth
    val rowsNeeded = (totalCells + 6) / 7  // 向上取整

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // 生成6行
        for (row in 0 until 6) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),  // 每行平均分配高度
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 每行7列
                for (col in 0 until 7) {
                    val cellIndex = row * 7 + col

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        // 检查这个单元格是否应该显示日期
                        if (cellIndex >= firstDayOfWeek) {
                            val dayNumber = cellIndex - firstDayOfWeek + 1
                            if (dayNumber <= daysInMonth) {
                                val date = LocalDate.of(year, month, dayNumber)
                                val isToday = date == today
                                val isWeekend = col == 0 || col == 6

                                // 日期单元格
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(1.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNumber.toString(),
                                        fontSize = 8.sp,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = when {
                                            isToday -> MaterialTheme.colorScheme.primary
                                            isWeekend && col == 0 -> Color.Red
                                            isWeekend && col == 6 -> Color.Blue
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}