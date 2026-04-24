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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    habits: List<Habit>,
    onNavigateToCreateHabit: () -> Unit,
    onNavigateToEditHabit: (Int) -> Unit,
    onDeleteHabit: (Habit) -> Unit
) {
    Scaffold(
        containerColor = BG1,
        topBar = {
            TopAppBar(
                title = { Text("Mis Hábitos", fontSize = 20.sp, color = SecondaryWhite) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Accent1)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCreateHabit, containerColor = Accent1, contentColor = SecondaryWhite) {
                Icon(Icons.Default.Add, contentDescription = "Crear hábito")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().background(brush = AppGradient).padding(paddingValues)) {
            if (habits.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(64.dp), tint = Accent2)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No hay hábitos aún", fontSize = 18.sp, color = TextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Presiona el botón + para crear uno", fontSize = 14.sp, color = TextSecondary)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(habits.size) { index ->
                        HabitCard(
                            habit = habits[index],
                            onEdit = { onNavigateToEditHabit(habits[index].id) },
                            onDelete = { onDeleteHabit(habits[index]) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HabitCard(habit: Habit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SecondaryWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (habit.categoryImageRes != null) {
                Image(painter = painterResource(id = habit.categoryImageRes), contentDescription = habit.category, modifier = Modifier.size(48.dp).clip(CircleShape).background(BG2).padding(8.dp))
            } else {
                Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(BG2), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Accent1)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(habit.name, fontSize = 18.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = TextPrimary)
                if (habit.description.isNotEmpty()) {
                    Text(habit.description, fontSize = 14.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text("Categoría: ${habit.category.ifEmpty { "Sin categoría" }}", fontSize = 12.sp, color = TextSecondary)
                if (habit.startDate != null) Text("Inicio: ${dateFormat.format(habit.startDate)}", fontSize = 12.sp, color = TextSecondary)
                if (habit.endDate != null) Text("Fin: ${dateFormat.format(habit.endDate)}", fontSize = 12.sp, color = TextSecondary)
                Text("Frecuencia: ${habit.frequency.ifEmpty { "No especificada" }}", fontSize = 12.sp, color = TextSecondary)
            }
            Column {
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Accent1) }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFE53935)) }
            }
        }
    }
}