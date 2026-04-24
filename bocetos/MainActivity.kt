package com.example.bocetos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bocetos.ui.theme.BocetosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BocetosTheme {
                HabitApp()
            }
        }
    }
}

@Composable
fun HabitApp() {
    var habits by remember { mutableStateOf(defaultHabits) }
    val navController = rememberNavController()

    val completedHabits = habits.filter { it.isCompleted }
    val pendingHabits = habits.filter { !it.isCompleted }

    NavHost(navController = navController, startDestination = "main") {
        // Pantalla principal con barra de navegación inferior
        composable("main") {
            MainScreen(
                habits = habits,
                completedHabits = completedHabits,
                pendingHabits = pendingHabits,
                onNavigateToCreateHabit = { navController.navigate("create_habit") },
                onNavigateToEditHabit = { habitId -> navController.navigate("edit_habit/$habitId") },
                onDeleteHabit = { habitToDelete -> habits = habits.filter { it.id != habitToDelete.id } }
            )
        }
        composable("create_habit") {
            CreateHabitScreen(
                navController = navController,
                onHabitCreated = { newHabit ->
                    val newId = (habits.maxOfOrNull { it.id } ?: 0) + 1
                    habits = habits + newHabit.copy(id = newId)
                }
            )
        }
        composable(
            "edit_habit/{habitId}",
            arguments = listOf(navArgument("habitId") { type = NavType.IntType })
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getInt("habitId") ?: 1
            EditHabitScreen(
                navController = navController,
                habitId = habitId,
                habits = habits,
                onHabitUpdated = { updatedHabit ->
                    habits = habits.map { if (it.id == updatedHabit.id) updatedHabit else it }
                }
            )
        }
    }
}

@Composable
fun MainScreen(
    habits: List<Habit>,
    completedHabits: List<Habit>,
    pendingHabits: List<Habit>,
    onNavigateToCreateHabit: () -> Unit,
    onNavigateToEditHabit: (Int) -> Unit,
    onDeleteHabit: (Habit) -> Unit
) {
    var selectedItem by remember { mutableStateOf(1) } // Inicia en Home

    val items = listOf(
        NavigationItem(R.drawable.ic_conf, "Configuración"),
        NavigationItem(R.drawable.ic_home, "Inicio"),
        NavigationItem(R.drawable.ic_graf, "Estadísticas"),
        NavigationItem(R.drawable.ic_checklist, "Listado")
    )

    Scaffold(
        containerColor = BG1,
        bottomBar = {
            NavigationBar(containerColor = SecondaryWhite, tonalElevation = 0.dp) {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedItem == index,
                        onClick = { selectedItem = index },
                        icon = {
                            Icon(
                                painter = painterResource(id = item.iconRes),
                                contentDescription = item.title,
                                modifier = Modifier.size(28.dp),
                                tint = if (selectedItem == index) Accent1 else TextSecondary
                            )
                        },
                        label = { Text(item.title, fontSize = 11.sp, color = if (selectedItem == index) Accent1 else TextSecondary) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Accent1, selectedTextColor = Accent1,
                            unselectedIconColor = TextSecondary, unselectedTextColor = TextSecondary,
                            indicatorColor = AccentLight
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().background(brush = AppGradient).padding(paddingValues)) {
            when (selectedItem) {
                0 -> SettingsScreen()
                1 -> HomeScreen(
                    habits = habits,
                    onNavigateToCreateHabit = onNavigateToCreateHabit,
                    onNavigateToEditHabit = onNavigateToEditHabit,
                    onDeleteHabit = onDeleteHabit
                )
                2 -> StatisticsScreen(completedCount = completedHabits.size, pendingCount = pendingHabits.size)
                3 -> HabitsListScreen(completedHabits = completedHabits, pendingHabits = pendingHabits, onDeleteHabit = onDeleteHabit)
            }
        }
    }
}
