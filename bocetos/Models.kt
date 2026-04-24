package com.example.bocetos

import androidx.compose.ui.graphics.Color
import java.util.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush

// Colores
val TextPrimary = Color(0xFF161926)
val SecondaryWhite = Color(0xFFFFFFFF)
val BG1 = Color(0xFFFCE5E6)
val BG2 = Color(0xFFDDEEF8)
val Accent1 = Color(0xFF8A60C2)
val Accent2 = Color(0xFF9267FE)
val AccentLight = Accent2.copy(alpha = 0.3f)
val TextSecondary = TextPrimary.copy(alpha = 0.7f)
val CompletedGreen = Color(0xFF4CAF50)
val PendingRed = Color(0xFFE53935)

val AppGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFCE4EC), // rosa pastel
        Color(0xFFEDE7F6)  // morado pastel
    ),
    start = Offset(0f, 0f),
    end = Offset(1000f, 1000f)
)

// Modelo principal de hábito
data class Habit(
    val id: Int = 0,
    val name: String,
    val description: String = "",
    val category: String = "",
    val categoryImageRes: Int? = null,
    val startDate: Date? = null,
    val endDate: Date? = null,
    val frequency: String = "",
    val completedDate: Date? = null,
    val isCompleted: Boolean = false,
    val createdAt: Date = Date()
)

// Data class para la barra de navegación inferior
data class NavigationItem(
    val iconRes: Int,
    val title: String
)

// Datos de ejemplo precargados
val defaultHabits = listOf(
    Habit(
        id = 1,
        name = "Meditar 10 minutos",
        description = "Meditar para reducir el estrés",
        category = "Salud",
        categoryImageRes = R.drawable.salud,
        startDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -5) }.time,
        endDate = Calendar.getInstance().apply { add(Calendar.MONTH, 1) }.time,
        frequency = "Todos los días",
        isCompleted = false
    ),
    Habit(
        id = 2,
        name = "Leer 20 paginas",
        description = "Leer un libro de desarrollo personal",
        category = "Estudio",
        categoryImageRes = R.drawable.estudio,
        startDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -10) }.time,
        endDate = Calendar.getInstance().apply { add(Calendar.MONTH, 2) }.time,
        frequency = "Todos los días",
        isCompleted = true,
        completedDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -1) }.time
    ),
    Habit(
        id = 3,
        name = "Hacer ejercicio",
        description = "Rutina de 30 minutos",
        category = "Deporte",
        categoryImageRes = R.drawable.deportes,
        startDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -2) }.time,
        endDate = null,
        frequency = "Toda la semana",
        isCompleted = false
    ),
    Habit(
        id = 4,
        name = "Practicar dibujo",
        description = "Técnicas de dibujo artístico",
        category = "Arte",
        categoryImageRes = R.drawable.arte,
        startDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -15) }.time,
        endDate = Calendar.getInstance().apply { add(Calendar.MONTH, 3) }.time,
        frequency = "Mensual",
        isCompleted = true,
        completedDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -3) }.time
    )
)

