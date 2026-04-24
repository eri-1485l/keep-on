package com.example.bocetos

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StatisticsScreen(completedCount: Int, pendingCount: Int) {
    val total = completedCount + pendingCount
    val completedPercentage = if (total > 0) (completedCount.toFloat() / total * 100).toInt() else 0

    Box(modifier = Modifier.fillMaxSize().background(brush = AppGradient), contentAlignment = Alignment.TopCenter) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SecondaryWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Progreso General", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(24.dp))
                    DonutChart(completedCount = completedCount, pendingCount = pendingCount)
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(CompletedGreen))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Completados", fontSize = 12.sp, color = TextSecondary)
                                Text("$completedCount hábitos", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CompletedGreen)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(PendingRed))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("No Completados", fontSize = 12.sp, color = TextSecondary)
                                Text("$pendingCount hábitos", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PendingRed)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = BG2, modifier = Modifier.padding(vertical = 8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total de hábitos", fontSize = 14.sp, color = TextSecondary)
                        Text("$total hábitos", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Accent1)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Tasa de éxito", fontSize = 14.sp, color = TextSecondary)
                        Text("$completedPercentage%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CompletedGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Accent1.copy(alpha = 0.1f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Accent1, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = when {
                            completedPercentage >= 80 -> "¡Excelente trabajo! Sigue así"
                            completedPercentage >= 50 -> "¡Vas por buen camino!"
                            completedPercentage >= 25 -> "¡Sigue esforzándote!"
                            else -> "¡Empieza hoy a crear nuevos hábitos!"
                        },
                        fontSize = 14.sp, color = TextPrimary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsListScreen(
    completedHabits: List<Habit>,
    pendingHabits: List<Habit>,
    onDeleteHabit: (Habit) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Completadas", "No Completadas")

    Scaffold(
        containerColor = BG1,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().background(brush = AppGradient)) {
                Box(modifier = Modifier.fillMaxWidth().height(40.dp).background(brush = AppGradient))
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Accent1,
                    contentColor = SecondaryWhite,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            height = 3.dp, color = SecondaryWhite
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(title, fontSize = 18.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal, color = if (selectedTab == index) SecondaryWhite else SecondaryWhite.copy(alpha = 0.7f))
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().background(brush = AppGradient).padding(paddingValues)) {
            when (selectedTab) {
                0 -> HabitListContent(habits = completedHabits, title = "Completadas", dateColor = CompletedGreen, datePrefix = "Completó al", onDeleteHabit = onDeleteHabit)
                1 -> HabitListContent(habits = pendingHabits, title = "No Completadas", dateColor = PendingRed, datePrefix = "Se debió cumplir el", onDeleteHabit = onDeleteHabit)
            }
        }
    }
}

@Composable
fun HabitListContent(habits: List<Habit>, title: String, dateColor: Color, datePrefix: String, onDeleteHabit: (Habit) -> Unit) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("es"))
    if (habits.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(if (title == "Completadas") Icons.Default.Check else Icons.Default.Close, contentDescription = null, modifier = Modifier.size(64.dp), tint = if (title == "Completadas") CompletedGreen else PendingRed)
                Spacer(modifier = Modifier.height(16.dp))
                Text("No hay hábitos $title", fontSize = 18.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(if (title == "Completadas") "Completa tus hábitos para verlos aquí" else "Los hábitos pendientes aparecerán aquí", fontSize = 14.sp, color = TextSecondary)
            }
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(habits.size) { index ->
                HabitListItem(habit = habits[index], dateColor = dateColor, datePrefix = datePrefix, dateFormat = dateFormat, onDelete = { onDeleteHabit(habits[index]) })
            }
        }
    }
}

@Composable
fun HabitListItem(habit: Habit, dateColor: Color, datePrefix: String, dateFormat: SimpleDateFormat, onDelete: () -> Unit) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SecondaryWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.Top) {
            if (habit.categoryImageRes != null) {
                Image(painter = painterResource(id = habit.categoryImageRes), contentDescription = habit.category, modifier = Modifier.size(48.dp).clip(CircleShape).background(BG2).padding(8.dp))
            } else {
                Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(BG2), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Accent1)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(habit.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                if (habit.description.isNotEmpty()) {
                    Text(habit.description, fontSize = 14.sp, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Text(habit.frequency, fontSize = 13.sp, color = Accent1, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                val dateToShow = if (habit.isCompleted) habit.completedDate else habit.endDate
                Text("$datePrefix ${dateFormat.format(dateToShow ?: Date())}", fontSize = 13.sp, color = dateColor, fontWeight = FontWeight.Medium)
            }
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(Icons.Default.Clear, contentDescription = "Eliminar", tint = Accent1)
            }
        }
    }
    if (showDeleteDialog) {
        ConfirmDialog(
            title = "Alerta",
            message = "Se eliminará de tu lista de hábitos ¿Estás seguro?",
            onConfirm = { onDelete(); showDeleteDialog = false },
            onDismiss = { showDeleteDialog = false }
        )
    }
}