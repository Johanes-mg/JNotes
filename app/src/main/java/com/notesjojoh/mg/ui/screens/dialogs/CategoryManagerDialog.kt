package com.notesjojoh.mg.ui.screens.dialogs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryManagerDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun submitCategory() {
        val trimmed = newName.trim()
        when {
            trimmed.isEmpty() -> error = "Nom vide"
            categories.contains(trimmed) -> error = "Catégorie existante"
            else -> {
                onAddCategory(trimmed)
                newName = ""
                error = null
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(430.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Text(
                text = "Gérer les catégories",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it; error = null },
                    label = { Text("Nouvelle catégorie") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    isError = error != null
                )
                FilledIconButton(
                    onClick = { submitCategory() },
                    shape = RoundedCornerShape(10.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.size(48.dp)
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        val u = size.width / 24f
                        val stroke = Stroke(width = 2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val folder = Path().apply {
                            moveTo(20f * u, 20f * u)
                            lineTo(4f * u, 20f * u)
                            cubicTo(2.9f * u, 20f * u, 2f * u, 19.1f * u, 2f * u, 18f * u)
                            lineTo(2f * u, 6f * u)
                            cubicTo(2f * u, 4.9f * u, 2.9f * u, 4f * u, 4f * u, 4f * u)
                            lineTo(7.9f * u, 4f * u)
                            cubicTo(8.57f * u, 4f * u, 9.2f * u, 4.33f * u, 9.58f * u, 4.88f)
                            lineTo(10.42f * u, 6.12f * u)
                            cubicTo(10.8f * u, 6.67f * u, 11.43f * u, 7f * u, 12.1f * u, 7f * u)
                            lineTo(20f * u, 7f * u)
                            cubicTo(21.1f * u, 7f * u, 22f * u, 7.9f * u, 22f * u, 9f * u)
                            lineTo(22f * u, 18f * u)
                            cubicTo(22f * u, 19.1f * u, 21.1f * u, 20f * u, 20f * u, 20f * u)
                            close()
                        }
                        drawPath(folder, color = Color.White, style = stroke)
                        drawLine(Color.White, Offset(12f * u, 11f * u), Offset(12f * u, 17f * u), 2f * u, StrokeCap.Round)
                        drawLine(Color.White, Offset(9f * u, 14f * u), Offset(15f * u, 14f * u), 2f * u, StrokeCap.Round)
                    }
                }
            }
            if (error != null) {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            if (categories.isEmpty()) {
                Text(
                    text = "Aucune catégorie",
                    color = Color.Gray,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                Text(
                    text = "Catégories existantes",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    items(categories, key = { it }) { category ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = category, fontSize = 16.sp)
                            IconButton(
                                onClick = { onDeleteCategory(category) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Supprimer",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
