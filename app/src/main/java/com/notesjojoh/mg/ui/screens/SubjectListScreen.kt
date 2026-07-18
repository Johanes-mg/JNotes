package com.notesjojoh.mg.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notesjojoh.mg.data.Subject
import com.notesjojoh.mg.data.SubjectRepository
import kotlin.math.roundToInt

fun formatGrade(grade: Double?): String {
    if (grade == null) return "-"
    val rounded = (grade * 100).roundToInt() / 100.0
    return if (rounded == rounded.toInt().toDouble()) {
        rounded.toInt().toString()
    } else {
        String.format("%.2f", rounded)
    }
}

fun getGradeColor(grade: Double?): Color {
    if (grade == null) return Color.Gray
    return when {
        grade < 5 -> Color.Red
        grade < 10 -> Color(0xFFFF9800)
        else -> Color(0xFF4CAF50)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectListScreen(repository: SubjectRepository) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var subjectToEdit by remember { mutableStateOf<Subject?>(null) }

    val subjects = repository.subjects
    val categories = repository.categories
    val average = repository.getAverage()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "JNotes",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "© JoJoh",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FloatingActionButton(
                    onClick = { repository.refresh() },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Rafraîchir")
                }
                
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Ajouter")
                }
                
                FloatingActionButton(
                    onClick = { showCategoryManager = true },
                    containerColor = Color(0xFF00BCD4),
                    contentColor = Color.White,
                    modifier = Modifier.size(56.dp)
                ) {
                    Text(
                        text = "+C",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (subjects.isEmpty() && categories.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Encore vide.",
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    val displayCategories = mutableListOf<String>()
                    displayCategories.addAll(categories.sorted())
                    
                    if (subjects.any { it.category.isEmpty() }) {
                        displayCategories.add("Sans catégorie")
                    }
                    
                    val categoriesToShow = displayCategories.filter { category ->
                        val categorySubjects = if (category == "Sans catégorie") {
                            subjects.filter { it.category.isEmpty() }
                        } else {
                            subjects.filter { it.category == category }
                        }
                        categorySubjects.isNotEmpty()
                    }
                    
                    categoriesToShow.forEach { category ->
                        val categorySubjects = if (category == "Sans catégorie") {
                            subjects.filter { it.category.isEmpty() }
                        } else {
                            subjects.filter { it.category == category }
                        }
                        
                        val grades = categorySubjects.mapNotNull { it.grade }
                        val categoryAverage = if (grades.isNotEmpty()) grades.average() else null
                        
                        item {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                        .padding(top = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = category,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (categoryAverage != null) formatGrade(categoryAverage) else "-",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (categorySubjects.isNotEmpty()) getGradeColor(categoryAverage) else Color.Gray
                                    )
                                }
                                
                                categorySubjects.forEach { subject ->
                                    SubjectItem(
                                        subject = subject,
                                        onEdit = { subjectToEdit = subject },
                                        onDelete = { repository.deleteSubject(subject.id) }
                                    )
                                }
                                
                                Divider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = Color.LightGray.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Moyenne Générale",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = if (average == null) "- / 20" else "${formatGrade(average)} / 20",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = getGradeColor(average)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (showAddDialog) {
            AddSubjectDialog(
                categories = categories,
                onDismiss = { showAddDialog = false },
                onConfirm = { name, grade, category ->
                    repository.addSubject(name, grade, category)
                    showAddDialog = false
                }
            )
        }

        if (showCategoryManager) {
            CategoryManagerDialog(
                categories = categories,
                onDismiss = { showCategoryManager = false },
                onAddCategory = { categoryName ->
                    repository.addCategory(categoryName)
                },
                onDeleteCategory = { categoryName ->
                    repository.deleteCategory(categoryName)
                }
            )
        }

        subjectToEdit?.let { subject ->
            SubjectDialog(
                title = "Modifier la matière",
                initialName = subject.name,
                initialGrade = subject.grade,
                initialCategory = subject.category,
                categories = categories,
                onDismiss = { subjectToEdit = null },
                onConfirm = { name, grade, category ->
                    repository.updateSubject(subject.id, name, grade, category)
                    subjectToEdit = null
                }
            )
        }
    }
}

@Composable
fun SubjectItem(
    subject: Subject,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(start = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = subject.name,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        
        Text(
            text = "${formatGrade(subject.grade)} / 20",
            fontSize = 15.sp,
            color = getGradeColor(subject.grade),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 8.dp)
        )
        
        IconButton(
            onClick = onDelete,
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
}

@Composable
fun AddSubjectDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, Double?, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var gradeText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter une matière") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Nom de la matière") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = name.isBlank() && errorMessage != null
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = gradeText,
                    onValueChange = {
                        gradeText = it
                        errorMessage = null
                    },
                    label = { Text("Note (0-20)") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = errorMessage != null
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedCategory ?: "Aucune catégorie",
                        onValueChange = { },
                        label = { Text("Catégorie") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = {
                            TextButton(
                                onClick = { expanded = !expanded }
                            ) {
                                Text(if (expanded) "▲" else "▼")
                            }
                        }
                    )
                    
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DropdownMenuItem(
                            text = { Text("Aucune catégorie") },
                            onClick = {
                                selectedCategory = null
                                expanded = false
                            }
                        )
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    selectedCategory = category
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    try {
                        val grade = if (gradeText.isBlank()) null else gradeText.toDoubleOrNull()
                        when {
                            name.isBlank() -> errorMessage = "Veuillez entrer un nom"
                            grade != null && (grade < 0.0 || grade > 20.0) -> errorMessage = "La note doit être entre 0 et 20"
                            else -> {
                                onConfirm(name.trim(), grade, selectedCategory ?: "")
                            }
                        }
                    } catch (e: Exception) {
                        errorMessage = "Veuillez entrer des valeurs valides"
                    }
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

@Composable
fun CategoryManagerDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    var newCategoryName by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gérer les catégories") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = {
                            newCategoryName = it
                            errorMessage = null
                        },
                        label = { Text("Nouvelle catégorie") },
                        modifier = Modifier.weight(1f),
                        isError = errorMessage != null
                    )
                    
                    TextButton(
                        onClick = {
                            if (newCategoryName.isBlank()) {
                                errorMessage = "Veuillez entrer un nom"
                            } else if (categories.contains(newCategoryName.trim())) {
                                errorMessage = "Cette catégorie existe déjà"
                            } else {
                                onAddCategory(newCategoryName.trim())
                                newCategoryName = ""
                                errorMessage = null
                            }
                        }
                    ) {
                        Text("Ajouter")
                    }
                }
                
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                
                if (categories.isEmpty()) {
                    Text(
                        text = "Aucune catégorie",
                        color = Color.Gray,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    Text(
                        text = "Catégories existantes :",
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(categories) { category ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = category,
                                    fontSize = 16.sp
                                )
                                
                                IconButton(
                                    onClick = { 
                                        onDeleteCategory(category)
                                    },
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
                            Divider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fermer")
            }
        }
    )
}

@Composable
fun SubjectDialog(
    title: String,
    initialName: String = "",
    initialGrade: Double? = null,
    initialCategory: String = "",
    categories: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (String, Double?, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var gradeText by remember { mutableStateOf(initialGrade?.toString() ?: "") }
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var expanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Nom de la matière") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = name.isBlank() && errorMessage != null
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = gradeText,
                    onValueChange = {
                        gradeText = it
                        errorMessage = null
                    },
                    label = { Text("Note (0-20)") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = errorMessage != null
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = if (selectedCategory.isEmpty()) "Aucune catégorie" else selectedCategory,
                        onValueChange = { },
                        label = { Text("Catégorie") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        trailingIcon = {
                            TextButton(
                                onClick = { expanded = !expanded }
                            ) {
                                Text(if (expanded) "▲" else "▼")
                            }
                        }
                    )
                    
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        DropdownMenuItem(
                            text = { Text("Aucune catégorie") },
                            onClick = {
                                selectedCategory = ""
                                expanded = false
                            }
                        )
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    selectedCategory = category
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    try {
                        val grade = if (gradeText.isBlank()) null else gradeText.toDoubleOrNull()
                        when {
                            name.isBlank() -> errorMessage = "Veuillez entrer un nom"
                            grade != null && (grade < 0.0 || grade > 20.0) -> errorMessage = "La note doit être entre 0 et 20"
                            else -> {
                                onConfirm(name.trim(), grade, selectedCategory)
                            }
                        }
                    } catch (e: Exception) {
                        errorMessage = "Veuillez entrer des valeurs valides"
                    }
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
