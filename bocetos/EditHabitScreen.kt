package com.example.bocetos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHabitScreen(
    navController: NavController,
    habitId: Int,
    habits: List<Habit>,
    onHabitUpdated: (Habit) -> Unit
) {
    val habit = habits.find { it.id == habitId } ?: return

    var habitName by remember { mutableStateOf(TextFieldValue(habit.name)) }
    var description by remember { mutableStateOf(TextFieldValue(habit.description)) }
    var selectedCategory by remember { mutableStateOf(habit.category) }
    var selectedCategoryImageRes by remember { mutableStateOf(habit.categoryImageRes) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var startDate by remember { mutableStateOf(habit.startDate) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var hasEndDate by remember { mutableStateOf(habit.endDate != null) }
    var endDate by remember { mutableStateOf(habit.endDate) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showFrequencyDialog by remember { mutableStateOf(false) }
    var selectedFrequency by remember { mutableStateOf(habit.frequency) }
    var habitNameError by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var pendingUpdatedHabit by remember { mutableStateOf<Habit?>(null) }
    val isNameValid = habitName.text.matches(Regex("^[a-zA-Z0-9\\s]*$"))

    Scaffold(
        containerColor = BG1,
        topBar = {
            TopAppBar(
                title = { Text("Editar Hábito", fontSize = 20.sp, color = SecondaryWhite) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = SecondaryWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Accent1)
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().background(brush = AppGradient).padding(paddingValues)) {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    OutlinedTextField(
                        value = habitName, onValueChange = { habitName = it; habitNameError = it.text.isBlank() },
                        label = { Text("Nombre del Hábito *") }, placeholder = { Text("Ej: Pintar un cuadro") },
                        isError = habitNameError || (!isNameValid && habitName.text.isNotBlank()),
                        supportingText = {
                            when {
                                habitNameError -> Text("Este campo es obligatorio")
                                (!isNameValid && habitName.text.isNotBlank()) -> Text("Solo se permiten letras y números")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent1, unfocusedBorderColor = Accent2, focusedLabelColor = Accent1, unfocusedLabelColor = TextSecondary, cursorColor = Accent1, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedContainerColor = SecondaryWhite, unfocusedContainerColor = SecondaryWhite)
                    )
                }
                item {
                    OutlinedTextField(
                        value = description, onValueChange = { description = it },
                        label = { Text("Descripción (Opcional)") }, placeholder = { Text("Ej: Dibujar el boceto...") },
                        modifier = Modifier.fillMaxWidth(), minLines = 3, maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Accent1, unfocusedBorderColor = Accent2, focusedLabelColor = Accent1, unfocusedLabelColor = TextSecondary, cursorColor = Accent1, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, focusedContainerColor = SecondaryWhite, unfocusedContainerColor = SecondaryWhite)
                    )
                }
                item { CategorySelectionCard(selectedCategory = selectedCategory, selectedImageRes = selectedCategoryImageRes, onClick = { showCategoryDialog = true }) }
                item { DateSelectionCard(label = "Fecha de comienzo", selectedDate = startDate, onClick = { showStartDatePicker = true }) }
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = SecondaryWhite), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Text("Fecha fin", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                                Switch(checked = hasEndDate, onCheckedChange = { hasEndDate = it; if (!it) endDate = null }, colors = SwitchDefaults.colors(checkedThumbColor = Accent1, checkedTrackColor = Accent2, uncheckedThumbColor = TextSecondary, uncheckedTrackColor = BG2))
                            }
                            if (hasEndDate) {
                                Spacer(modifier = Modifier.height(12.dp))
                                DateSelectionCard(label = "Fecha de finalización", selectedDate = endDate, onClick = { showEndDatePicker = true }, enabled = hasEndDate)
                            }
                        }
                    }
                }
                item { FrequencySelectionCard(selectedFrequency = selectedFrequency, onClick = { showFrequencyDialog = true }) }
                item {
                    Button(
                        onClick = {
                            if (habitName.text.isNotBlank() && isNameValid) {
                                pendingUpdatedHabit = habit.copy(name = habitName.text, description = description.text, category = selectedCategory, categoryImageRes = selectedCategoryImageRes, startDate = startDate, endDate = if (hasEndDate) endDate else null, frequency = selectedFrequency)
                                showConfirmDialog = true
                            } else { habitNameError = habitName.text.isBlank() }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent1, contentColor = SecondaryWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Aplicar cambios", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }

    if (showConfirmDialog) {
        ConfirmDialog(
            title = "Confirmar cambios",
            message = "Se aplicarán los cambios ¿Estás seguro?",
            onConfirm = {
                pendingUpdatedHabit?.let { onHabitUpdated(it) }
                showConfirmDialog = false
                navController.navigateUp()
            },
            onDismiss = { showConfirmDialog = false; pendingUpdatedHabit = null; navController.navigateUp() }
        )
    }

    if (showCategoryDialog) CategoryDialog(onDismiss = { showCategoryDialog = false }, onCategorySelected = { name, res -> selectedCategory = name; selectedCategoryImageRes = res; showCategoryDialog = false })
    if (showStartDatePicker) DatePickerDialog(onDismiss = { showStartDatePicker = false }, onDateSelected = { startDate = it; showStartDatePicker = false })
    if (showEndDatePicker) DatePickerDialog(onDismiss = { showEndDatePicker = false }, onDateSelected = { endDate = it; showEndDatePicker = false })
    if (showFrequencyDialog) FrequencyDialog(onDismiss = { showFrequencyDialog = false }, onFrequencySelected = { selectedFrequency = it; showFrequencyDialog = false })
}