package com.example.bocetos

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.foundation.lazy.rememberLazyListState

// Gráfico de anillo
@Composable
fun DonutChart(
    completedCount: Int,
    pendingCount: Int,
    modifier: Modifier = Modifier
) {
    val total = completedCount + pendingCount
    val completedPercentage = if (total > 0) completedCount.toFloat() / total else 0f
    val pendingPercentage = if (total > 0) pendingCount.toFloat() / total else 0f

    Box(
        modifier = modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(200.dp)) {
            val strokeWidth = 30.dp.toPx()
            val radius = size.minDimension / 2 - strokeWidth / 2

            drawArc(
                color = Color.LightGray.copy(alpha = 0.3f),
                startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(size.width / 2 - radius, size.height / 2 - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth)
            )
            if (completedPercentage > 0) {
                drawArc(
                    color = CompletedGreen,
                    startAngle = -90f, sweepAngle = 360f * completedPercentage, useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(size.width / 2 - radius, size.height / 2 - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth)
                )
            }
            if (pendingPercentage > 0) {
                drawArc(
                    color = PendingRed,
                    startAngle = -90f + (360f * completedPercentage),
                    sweepAngle = 360f * pendingPercentage, useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(size.width / 2 - radius, size.height / 2 - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${(completedPercentage * 100).toInt()}%", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = CompletedGreen)
            Text("Completado", fontSize = 12.sp, color = TextSecondary)
        }
    }
}

// Diálogo de confirmación genérico
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "Sí",
    dismissText: String = "No",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary) },
        text = { Text(message, fontSize = 16.sp, color = TextSecondary) },
        icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = Accent1, modifier = Modifier.size(32.dp)) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Accent1, contentColor = SecondaryWhite),
                shape = RoundedCornerShape(8.dp), modifier = Modifier.width(100.dp)
            ) { Text(confirmText, fontSize = 16.sp) }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent1),
                shape = RoundedCornerShape(8.dp), modifier = Modifier.width(100.dp)
            ) { Text(dismissText, fontSize = 16.sp) }
        },
        containerColor = SecondaryWhite,
        shape = RoundedCornerShape(16.dp)
    )
}

// Card de selección de categoría
@Composable
fun CategorySelectionCard(selectedCategory: String, selectedImageRes: Int?, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SecondaryWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selectedImageRes != null) {
                    Image(painter = painterResource(id = selectedImageRes), contentDescription = selectedCategory, modifier = Modifier.size(32.dp).clip(CircleShape))
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Column {
                    Text("Categoría", fontSize = 14.sp, color = TextSecondary)
                    Text(selectedCategory.ifEmpty { "Seleccionar categoría" }, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                }
            }
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Seleccionar", tint = Accent1)
        }
    }
}

// Card de selección de fecha
@Composable
fun DateSelectionCard(label: String, selectedDate: Date?, onClick: () -> Unit, enabled: Boolean = true) {
    val dateFormat = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("es"))
    Card(
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled) { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (enabled) SecondaryWhite else SecondaryWhite.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, fontSize = 14.sp, color = TextSecondary)
                Text(if (selectedDate != null) dateFormat.format(selectedDate) else "Seleccionar fecha", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = if (enabled) TextPrimary else TextSecondary)
            }
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Seleccionar", tint = if (enabled) Accent1 else TextSecondary)
        }
    }
}

// Card de selección de frecuencia
@Composable
fun FrequencySelectionCard(selectedFrequency: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SecondaryWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Frecuencia", fontSize = 14.sp, color = TextSecondary)
                Text(selectedFrequency.ifEmpty { "Seleccionar frecuencia" }, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
            }
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Seleccionar", tint = Accent1)
        }
    }
}

// Diálogo de categorías
@Composable
fun CategoryDialog(onDismiss: () -> Unit, onCategorySelected: (String, Int?) -> Unit) {
    val categories = listOf(
        "Salud" to R.drawable.salud,
        "Nutricion" to R.drawable.nutricion,
        "Deporte" to R.drawable.deportes,
        "Estudio" to R.drawable.estudio,
        "Finanzas" to R.drawable.finanzas,
        "Trabajo" to R.drawable.trabajo,
        "Hogar" to R.drawable.hogar,
        "Aire" to R.drawable.aire,
        "Hobby" to R.drawable.hobby,
        "Social" to R.drawable.social,
        "Arte" to R.drawable.arte,
        "Dejar Mal hábito" to R.drawable.malhabito,
        "Otro" to R.drawable.otro
    )

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFF0DCFF), Color(0xFFFFF5CC)),
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Selecciona una categoría",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                val rows = categories.chunked(3)
                LazyColumn(
                    modifier = Modifier.heightIn(max = 480.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(rows.size) { rowIndex ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rows[rowIndex].forEach { (name, imageRes) ->
                                CategoryGridItem(
                                    name = name,
                                    imageRes = imageRes,
                                    onClick = { onCategorySelected(name, imageRes) }
                                )
                            }
                            // Relleno si la fila tiene menos de 3
                            repeat(3 - rows[rowIndex].size) {
                                Spacer(modifier = Modifier.size(80.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Cancelar", color = Accent1, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun CategoryGridItem(name: String, imageRes: Int, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .size(width = 90.dp, height = 100.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = name,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            fontSize = 12.sp,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 15.sp
        )
    }
}

// Diálogo de selección de fecha
@Composable
fun DatePickerDialog(onDismiss: () -> Unit, onDateSelected: (Date) -> Unit) {
    val today = Calendar.getInstance()
    var displayedMonth by remember { mutableStateOf(today.get(Calendar.MONTH)) }
    var displayedYear by remember { mutableStateOf(today.get(Calendar.YEAR)) }
    var selectedDay by remember { mutableStateOf<Int?>(null) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var showYearPicker by remember { mutableStateOf(false) }

    val monthNames = listOf("Enero","Febrero","Marzo","Abril","Mayo","Junio",
        "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre")
    val dayHeaders = listOf("Dom","Lun","Mar","Mié","Jue","Vie","Sáb")

    // Calcular días del mes
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, displayedYear)
        set(Calendar.MONTH, displayedMonth)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Dom
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val todayDay = if (today.get(Calendar.MONTH) == displayedMonth &&
        today.get(Calendar.YEAR) == displayedYear) today.get(Calendar.DAY_OF_MONTH) else -1

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .width(320.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(SecondaryWhite)
                .padding(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                // ── Encabezado ──────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Seleccionar fecha",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (selectedDay != null)
                                "$selectedDay ${monthNames[displayedMonth]} $displayedYear"
                            else "Elige un día",
                            fontSize = 13.sp,
                            color = if (selectedDay != null) Accent1 else TextSecondary
                        )
                    }
                    // Ícono de calendario decorativo
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Accent1),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (selectedDay != null) "$selectedDay" else "?",
                                fontSize = if (selectedDay != null) 20.sp else 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryWhite
                            )
                            Text(
                                text = monthNames[displayedMonth].take(3).uppercase(),
                                fontSize = 9.sp,
                                color = SecondaryWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = BG2)
                Spacer(modifier = Modifier.height(12.dp))

                // ── Selectores Mes / Año ─────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Botón mes
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BG2)
                            .clickable { showMonthPicker = !showMonthPicker; showYearPicker = false }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(monthNames[displayedMonth], fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                            Icon(
                                if (showMonthPicker) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null, tint = Accent1,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    // Botón año
                    Box(
                        modifier = Modifier
                            .weight(0.7f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BG2)
                            .clickable { showYearPicker = !showYearPicker; showMonthPicker = false }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$displayedYear", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                            Icon(
                                if (showYearPicker) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null, tint = Accent1,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // ── Desplegable de Mes ────────────────────────
                if (showMonthPicker) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BG2)
                    ) {
                        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                            items(12) { index ->
                                val isSelected = index == displayedMonth
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (isSelected) Accent1 else Color.Transparent)
                                        .clickable {
                                            displayedMonth = index
                                            selectedDay = null
                                            showMonthPicker = false
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        monthNames[index],
                                        fontSize = 14.sp,
                                        color = if (isSelected) SecondaryWhite else TextPrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Desplegable de Año ────────────────────────
                if (showYearPicker) {
                    val years = (2000..2035).toList()
                    val listState = rememberLazyListState(
                        initialFirstVisibleItemIndex = maxOf(0, years.indexOf(displayedYear) - 2)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BG2)
                    ) {
                        LazyColumn(state = listState, modifier = Modifier.fillMaxWidth()) {
                            items(years.size) { index ->
                                val year = years[index]
                                val isSelected = year == displayedYear
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (isSelected) Accent1 else Color.Transparent)
                                        .clickable {
                                            displayedYear = year
                                            selectedDay = null
                                            showYearPicker = false
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        "$year",
                                        fontSize = 14.sp,
                                        color = if (isSelected) SecondaryWhite else TextPrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Grid del calendario ───────────────────────
                if (!showMonthPicker && !showYearPicker) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Cabecera días de semana
                    Row(modifier = Modifier.fillMaxWidth()) {
                        dayHeaders.forEach { day ->
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    day,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Accent1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Celdas de días
                    val totalCells = firstDayOfWeek + daysInMonth
                    val rows = (totalCells + 6) / 7
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (row in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (col in 0..6) {
                                    val cellIndex = row * 7 + col
                                    val day = cellIndex - firstDayOfWeek + 1
                                    val isValidDay = day in 1..daysInMonth
                                    val isSelected = isValidDay && day == selectedDay
                                    val isToday = isValidDay && day == todayDay

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> Accent1
                                                    isToday -> AccentLight
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .then(
                                                if (isValidDay) Modifier.clickable {
                                                    selectedDay = day
                                                } else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isValidDay) {
                                            Text(
                                                "$day",
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    isSelected -> SecondaryWhite
                                                    isToday -> Accent1
                                                    else -> TextPrimary
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = BG2)
                    Spacer(modifier = Modifier.height(12.dp))

                    // ── Botones ───────────────────────────────
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent1),
                            border = BorderStroke(1.dp, Accent1)
                        ) {
                            Text("Cancelar", fontSize = 14.sp)
                        }
                        Button(
                            onClick = {
                                selectedDay?.let { day ->
                                    val result = Calendar.getInstance().apply {
                                        set(Calendar.YEAR, displayedYear)
                                        set(Calendar.MONTH, displayedMonth)
                                        set(Calendar.DAY_OF_MONTH, day)
                                        set(Calendar.HOUR_OF_DAY, 0)
                                        set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0)
                                    }
                                    onDateSelected(result.time)
                                }
                                onDismiss()
                            },
                            enabled = selectedDay != null,
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Accent1,
                                contentColor = SecondaryWhite,
                                disabledContainerColor = AccentLight,
                                disabledContentColor = SecondaryWhite
                            )
                        ) {
                            Text("Confirmar", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// Diálogo de frecuencia
@Composable
fun FrequencyDialog(onDismiss: () -> Unit, onFrequencySelected: (String) -> Unit) {
    val frequencies = listOf("Cada hora", "Todos los días", "Toda la semana", "Mensual")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar Frecuencia", color = TextPrimary) },
        text = {
            Column {
                frequencies.forEach { frequency ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onFrequencySelected(frequency) },
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = BG2)
                    ) { Text(frequency, modifier = Modifier.padding(12.dp), fontSize = 16.sp, color = TextPrimary) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = Accent1) } }
    )
}

