package com.notesjojoh.mg.ui.screens.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSubjectDialog(
    categories: List<String>,
    initialCategory: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String, Double?, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var gradeText by remember { mutableStateOf("") }
    var categoryText by remember(initialCategory) { mutableStateOf(initialCategory) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Ajouter une matière",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = { Text("Nom de la matière") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                isError = error != null && name.isBlank()
            )
            OutlinedTextField(
                value = gradeText,
                onValueChange = { gradeText = it.replace(',', '.'); error = null },
                label = { Text("Note (0-20)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                OutlinedTextField(
                    value = categoryText,
                    onValueChange = { categoryText = it; error = null },
                    label = { Text("Catégorie") },
                    placeholder = {
                        if (initialCategory.isNotBlank()) {
                            Text(initialCategory)
                        }
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = true)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Aucune (Sans catégorie)") },
                        onClick = {
                            categoryText = ""
                            dropdownExpanded = false
                            error = null
                        }
                    )
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                categoryText = cat
                                dropdownExpanded = false
                                error = null
                            }
                        )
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty()) { error = "Veuillez entrer un nom"; return@TextButton }
                    val grade: Double? = if (gradeText.isBlank()) null else gradeText.toDoubleOrNull()
                    if (gradeText.isNotBlank() && grade == null) { error = "Note invalide"; return@TextButton }
                    if (grade != null && (grade < 0.0 || grade > 20.0)) { error = "La note doit être entre 0 et 20"; return@TextButton }
                    onConfirm(trimmedName, grade, categoryText.trim())
                }) { Text("OK") }
            }
        }
    }
}
