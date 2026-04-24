package com.example.bocetos

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ──────────────────────────────────────────────
// Opciones de tema y color
// ──────────────────────────────────────────────

enum class ThemeMode { CLARO, OSCURO, SISTEMA }
enum class TextSize { NORMAL, GRANDE }

data class PastelColor(
    val name: String,
    val imageRes: Int,
    val color: Color  // solo para el borde de selección
)

// ──────────────────────────────────────────────
// Pantalla de Configuración
// ──────────────────────────────────────────────

@Composable
fun SettingsScreen() {

    var selectedTheme by remember { mutableStateOf(ThemeMode.CLARO) }
    var selectedColor by remember { mutableStateOf<Int?>(null) }   // índice del color seleccionado
    var selectedTextSize by remember { mutableStateOf(TextSize.NORMAL) }

    val pastelColors = listOf(
        PastelColor("Morado",  R.drawable.color_morado,  Color(0xFFB39DDB)),
        PastelColor("Verde",   R.drawable.color_verde,   Color(0xFF80CBC4)),
        PastelColor("Naranja", R.drawable.color_naranja, Color(0xFFFFCC80)),
        PastelColor("Azul",    R.drawable.color_azul,    Color(0xFF90CAF9)),
        PastelColor("Rosa",    R.drawable.color_rosa,    Color(0xFFF48FB1)),
        PastelColor("Amarillo",R.drawable.color_amarillo,Color(0xFFFFF176))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = AppGradient)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ── Título ──────────────────────────────
        Text(
            text = "Configuración",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 28.dp)
        )

        // ── Sección Tema ─────────────────────────
        SectionTitle("Tema")
        Spacer(modifier = Modifier.height(20.dp))

        // Fila: Claro | Oscuro | Sistema
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ThemeOptionItem(
                label = "Claro",
                iconRes = R.drawable.ic_tema_claro,
                isSelected = selectedTheme == ThemeMode.CLARO,
                onClick = { selectedTheme = ThemeMode.CLARO }
            )
            ThemeOptionItem(
                label = "Oscuro",
                iconRes = R.drawable.ic_tema_oscuro,
                isSelected = selectedTheme == ThemeMode.OSCURO,
                onClick = { selectedTheme = ThemeMode.OSCURO }
            )
            ThemeOptionItem(
                label = "Sistema",
                iconRes = R.drawable.ic_tema_sistema,
                isSelected = selectedTheme == ThemeMode.SISTEMA,
                onClick = { selectedTheme = ThemeMode.SISTEMA }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // ── Grid de colores (2 filas × 3 columnas) ──
        ColorGrid(
            colors = pastelColors,
            selectedIndex = selectedColor,
            onColorSelected = { index -> selectedColor = if (selectedColor == index) null else index }
        )

        Spacer(modifier = Modifier.height(36.dp))
        HorizontalDivider(color = BG2, thickness = 1.dp)
        Spacer(modifier = Modifier.height(28.dp))

        // ── Sección Tamaño de texto ───────────────
        SectionTitle("Tamaño de texto")
        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextSizeOption(
                label = "Normal",
                isSelected = selectedTextSize == TextSize.NORMAL,
                onClick = { selectedTextSize = TextSize.NORMAL },
                modifier = Modifier.weight(1f)
            )
            TextSizeOption(
                label = "Grande",
                isSelected = selectedTextSize == TextSize.GRANDE,
                onClick = { selectedTextSize = TextSize.GRANDE },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ── Botón Guardar ────────────────────────
        /*Button(
            onClick = { /* aquí iría la lógica de aplicar el tema */ },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Accent1,
                contentColor = SecondaryWhite
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Guardar configuración", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))*/
    }
}

// ──────────────────────────────────────────────
// Subtítulo de sección
// ──────────────────────────────────────────────

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
        modifier = Modifier.fillMaxWidth()
    )
}

// ──────────────────────────────────────────────
// Ítem de opción de tema (ícono + etiqueta)
// ──────────────────────────────────────────────

@Composable
fun ThemeOptionItem(
    label: String,
    iconRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(if (isSelected) AccentLight else Color.Transparent)
                .border(
                    width = if (isSelected) 2.dp else 0.dp,
                    color = if (isSelected) Accent1 else Color.Transparent,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                modifier = Modifier.size(52.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Accent1 else TextSecondary
        )
    }
}

// ──────────────────────────────────────────────
// Grid de colores pasteles (2 filas × 3 columnas)
// ──────────────────────────────────────────────

@Composable
fun ColorGrid(
    colors: List<PastelColor>,
    selectedIndex: Int?,
    onColorSelected: (Int) -> Unit
) {
    // Dividimos la lista en dos filas de 3
    val rows = colors.chunked(3)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        rows.forEachIndexed { rowIndex, rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                rowColors.forEachIndexed { colIndex, pastel ->
                    val globalIndex = rowIndex * 3 + colIndex
                    val isSelected = selectedIndex == globalIndex
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = if (isSelected) Accent1 else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onColorSelected(globalIndex) },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = pastel.imageRes),
                            contentDescription = pastel.name,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Opción de tamaño de texto con radio button
// ──────────────────────────────────────────────

@Composable
fun TextSizeOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = Accent1,
                unselectedColor = TextSecondary
            )
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = if (isSelected) 16.sp else 15.sp,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
            color = if (isSelected) TextPrimary else TextSecondary
        )
    }
}