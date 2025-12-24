package com.example.cander

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cander.ui.day.DayScreen
import com.example.cander.ui.editor.EditorScreen
import com.example.cander.ui.month.MonthScreen
import com.example.cander.ui.settings.SettingsScreen
import com.example.cander.ui.theme.CanderTheme
import com.example.cander.ui.week.WeekScreen
import com.example.cander.ui.year.YearScreen
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDate

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CanderTheme {
                val nav = rememberNavController()
                Scaffold(bottomBar = { MainBottomNav(nav) }) { pv ->
                    NavHost(
                        navController = nav,
                        startDestination = "month",
                        modifier = Modifier.padding(pv)
                    ) {
                        composable("year") { YearScreen(nav) }
                        composable("month/{monthEpoch}") { back ->
                            val epoch = back.arguments?.getString("monthEpoch")?.toLongOrNull()
                                ?: LocalDate.now().toEpochDay()
                            MonthScreen(nav, currentMonth = LocalDate.ofEpochDay(epoch))
                        }
                        composable("month") { MonthScreen(nav, currentMonth = LocalDate.now()) }
                        composable("week") { WeekScreen(nav) }
                        composable("day") { DayScreen(nav, LocalDate.now().toEpochDay()) }
                        composable("day/{day}") { back ->
                            val day = back.arguments?.getString("day")?.toLongOrNull()
                                ?: LocalDate.now().toEpochDay()
                            DayScreen(nav, day)
                        }
                        composable("settings") { SettingsScreen(nav) }
                        composable("editor") { EditorScreen(nav, eventId = -1L) }
                        composable("editor/{id}") { back ->
                            val id = back.arguments?.getString("id")?.toLongOrNull() ?: -1L
                            EditorScreen(nav, eventId = id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainBottomNav(nav: NavHostController) {
    val items = listOf(
        "year" to "年" to Icons.Default.DateRange,
        "month" to "月" to Icons.Default.DateRange,
        "week" to "周" to Icons.Default.List,
        "day" to "日" to Icons.Default.Edit,
        "settings" to "设置" to Icons.Default.Settings
    )
    NavigationBar {
        val current by nav.currentBackStackEntryAsState()
        val route = current?.destination?.route?.substringBefore("/") ?: "month"
        items.forEach { (routeInfo, icon) ->
            val (r, title) = routeInfo
            NavigationBarItem(
                selected = route == r,
                onClick = { nav.navigate(r) { launchSingleTop = true } },
                icon = { Icon(icon, contentDescription = title) },
                label = { Text(title) }
            )
        }
    }
}