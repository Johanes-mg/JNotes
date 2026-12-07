package com.notesjojoh.mg.ui.screens.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.notesjojoh.mg.data.SubjectJsonIo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportJsonBottomSheet(
    onDismiss: () -> Unit,
    onConfirmExport: (String, String) -> Unit
) {
    var nom by remember { mutableStateOf("") }
    var classe by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val previewName = remember(nom, classe) { SubjectJsonIo.buildDefaultFileName(nom, classe) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Exporter en JSON",
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedTextField(
                value = nom,
                onValueChange = { nom = it; error = null },
                label = { Text("Nom") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = classe,
                onValueChange = { classe = it; error = null },
                label = { Text("Classe") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Fichier : $previewName",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (error != null) {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        if (nom.isBlank() && classe.isBlank()) {
                            error = "Indiquez au moins le nom ou la classe"
                            return@TextButton
                        }
                        onConfirmExport(nom.trim(), classe.trim())
                    }
                ) {
                    Text("Exporter")
                }
            }
        }
    }
}
