package com.notesjojoh.mg.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notesjojoh.mg.data.Subject
import com.notesjojoh.mg.data.SubjectJsonIo
import com.notesjojoh.mg.data.SubjectRepository
import com.notesjojoh.mg.ui.screens.dialogs.AddSubjectDialog
import com.notesjojoh.mg.ui.screens.dialogs.CategoryManagerDialog
import com.notesjojoh.mg.ui.screens.dialogs.EditSubjectDialog
import com.notesjojoh.mg.ui.screens.dialogs.ExportJsonBottomSheet

private const val SANS_CATEGORIE = ""

private data class CategoryGroup(
    val name: String,
    val displayName: String,
    val subjects: List<Subject>,
    val average: Double?
)

private enum class LucideFabIcon {
    ADD_SUBJECT,
    CATEGORIES,
    IMPORT_JSON,
    EXPORT_JSON
}

@Composable
fun SubjectListScreen(repository: SubjectRepository) {
    val context = LocalContext.current
    var fabMenuExpanded by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var showCategories by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Subject?>(null) }
    var lastSelectedCategory by rememberSaveable { mutableStateOf("") }

    val subjects = repository.subjects
    val categories = repository.categories

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            SubjectJsonIo.importFromJsonUri(context, uri)
                .onSuccess { payload ->
                    repository.replaceAllData(payload.subjects, payload.categories)
                    lastSelectedCategory = payload.categories.firstOrNull().orEmpty()
                    Toast.makeText(context, "Import JSON réussi", Toast.LENGTH_SHORT).show()
                }
                .onFailure { err ->
                    Toast.makeText(context, "Erreur import : ${err.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    val groups by remember {
        derivedStateOf { computeGroups(subjects, categories) }
    }
    val generalAverage by remember {
        derivedStateOf { computeAverage(subjects) }
    }

    val onEdit: (Subject) -> Unit = remember {
        { s: Subject -> editing = s }
    }
    val onDelete: (String) -> Unit = remember(repository) {
        { id: String -> repository.deleteSubject(id) }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp).padding(bottom = 16.dp)) {
                if (groups.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Encore vide.",
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize().weight(1f)) {
                        groups.forEach { group ->
                            item(key = "header_" + group.displayName) {
                                CategoryHeader(group.displayName, group.average)
                            }
                            val subList = group.subjects
                            for (s in subList) {
                                item(key = s.id) {
                                    SubjectItem(
                                        subject = s,
                                        onEdit = onEdit,
                                        onDelete = onDelete
                                    )
                                }
                            }
                            item(key = "divider_" + group.displayName) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = Color.LightGray.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
                AverageCard(generalAverage)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (fabMenuExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { fabMenuExpanded = false }
                )
            }

            Column(
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedVisibility(
                    visible = fabMenuExpanded,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 }
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SmartFabActionItem(
                            label = "Exporter JSON",
                            iconType = LucideFabIcon.EXPORT_JSON,
                            containerColor = Color(0xFF3949AB),
                            onClick = {
                                fabMenuExpanded = false
                                showExportSheet = true
                            }
                        )
                        SmartFabActionItem(
                            label = "Importer JSON",
                            iconType = LucideFabIcon.IMPORT_JSON,
                            containerColor = Color(0xFF00897B),
                            onClick = {
                                fabMenuExpanded = false
                                importLauncher.launch(arrayOf("application/json", "text/json", "application/octet-stream", "*/*"))
                            }
                        )
                        SmartFabActionItem(
                            label = "Catégories",
                            iconType = LucideFabIcon.CATEGORIES,
                            containerColor = Color(0xFF00BCD4),
                            onClick = {
                                fabMenuExpanded = false
                                showCategories = true
                            }
                        )
                        SmartFabActionItem(
                            label = "Ajouter",
                            iconType = LucideFabIcon.ADD_SUBJECT,
                            containerColor = MaterialTheme.colorScheme.secondary,
                            onClick = {
                                fabMenuExpanded = false
                                showAdd = true
                            }
                        )
                    }
                }

                FloatingActionButton(
                    onClick = { fabMenuExpanded = !fabMenuExpanded },
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        imageVector = if (fabMenuExpanded) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = "Actions",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (showAdd) {
                AddSubjectDialog(
                    categories = categories,
                    initialCategory = lastSelectedCategory,
                    onDismiss = { showAdd = false },
                    onConfirm = { name, grade, category ->
                        lastSelectedCategory = category
                        repository.addSubject(name, grade, category)
                        showAdd = false
                    }
                )
            }
            if (showCategories) {
                CategoryManagerDialog(
                    categories = categories,
                    onDismiss = { showCategories = false },
                    onAddCategory = { repository.addCategory(it) },
                    onDeleteCategory = { repository.deleteCategory(it) }
                )
            }
            if (showExportSheet) {
                ExportJsonBottomSheet(
                    onDismiss = { showExportSheet = false },
                    onConfirmExport = { nom, classe ->
                        SubjectJsonIo.exportToJson(
                            context = context,
                            nom = nom,
                            classe = classe,
                            subjects = subjects.toList(),
                            categories = categories.toList()
                        ).onSuccess { savedPath ->
                            showExportSheet = false
                            Toast.makeText(context, "Exporté : $savedPath", Toast.LENGTH_LONG).show()
                        }.onFailure { err ->
                            Toast.makeText(context, "Erreur export : ${err.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                )
            }
            editing?.let { subject ->
                EditSubjectDialog(
                    subject = subject,
                    categories = categories,
                    onDismiss = { editing = null },
                    onConfirm = { name, grade, category ->
                        repository.updateSubject(subject.id, name, grade, category)
                        editing = null
                    }
                )
            }
        }
    }
}

@Composable
private fun SmartFabActionItem(
    label: String,
    iconType: LucideFabIcon,
    containerColor: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 2.dp
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        SmallFloatingActionButton(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            containerColor = containerColor,
            contentColor = Color.White,
            modifier = Modifier.size(44.dp)
        ) {
            LucideActionIcon(iconType = iconType, taille = 20.dp, couleur = Color.White)
        }
    }
}

@Composable
private fun LucideActionIcon(
    iconType: LucideFabIcon,
    taille: Dp,
    couleur: Color
) {
    Canvas(modifier = Modifier.size(taille)) {
        val u = size.width / 24f
        val stroke = Stroke(width = 2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (iconType) {
            LucideFabIcon.ADD_SUBJECT -> {
                drawLine(couleur, Offset(12f * u, 5f * u), Offset(12f * u, 19f * u), 2f * u, StrokeCap.Round)
                drawLine(couleur, Offset(5f * u, 12f * u), Offset(19f * u, 12f * u), 2f * u, StrokeCap.Round)
            }
            LucideFabIcon.CATEGORIES -> {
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
                drawPath(folder, color = couleur, style = stroke)
                drawLine(couleur, Offset(12f * u, 11f * u), Offset(12f * u, 17f * u), 2f * u, StrokeCap.Round)
                drawLine(couleur, Offset(9f * u, 14f * u), Offset(15f * u, 14f * u), 2f * u, StrokeCap.Round)
            }
            LucideFabIcon.IMPORT_JSON -> {
                drawLine(couleur, Offset(12f * u, 3f * u), Offset(12f * u, 15f * u), 2f * u, StrokeCap.Round)
                val arrow = Path().apply {
                    moveTo(7f * u, 10f * u)
                    lineTo(12f * u, 15f * u)
                    lineTo(17f * u, 10f * u)
                }
                drawPath(arrow, color = couleur, style = stroke)
                val tray = Path().apply {
                    moveTo(21f * u, 15f * u)
                    lineTo(21f * u, 19f * u)
                    cubicTo(21f * u, 20.1f * u, 20.1f * u, 21f * u, 19f * u, 21f * u)
                    lineTo(5f * u, 21f * u)
                    cubicTo(3.9f * u, 21f * u, 3f * u, 20.1f * u, 3f * u, 19f * u)
                    lineTo(3f * u, 15f * u)
                }
                drawPath(tray, color = couleur, style = stroke)
            }
            LucideFabIcon.EXPORT_JSON -> {
                drawLine(couleur, Offset(12f * u, 15f * u), Offset(12f * u, 3f * u), 2f * u, StrokeCap.Round)
                val arrow = Path().apply {
                    moveTo(17f * u, 8f * u)
                    lineTo(12f * u, 3f * u)
                    lineTo(7f * u, 8f * u)
                }
                drawPath(arrow, color = couleur, style = stroke)
                val tray = Path().apply {
                    moveTo(21f * u, 15f * u)
                    lineTo(21f * u, 19f * u)
                    cubicTo(21f * u, 20.1f * u, 20.1f * u, 21f * u, 19f * u, 21f * u)
                    lineTo(5f * u, 21f * u)
                    cubicTo(3.9f * u, 21f * u, 3f * u, 20.1f * u, 3f * u, 19f * u)
                    lineTo(3f * u, 15f * u)
                }
                drawPath(tray, color = couleur, style = stroke)
            }
        }
    }
}

@Composable
private fun CategoryHeader(title: String, average: Double?) {
    val avgText = remember(average) { formatGrade(average) }
    val tint = remember(average) { gradeColor(average) }
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = avgText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = tint
        )
    }
}

private fun computeGroups(
    subjects: List<Subject>,
    categories: List<String>
): List<CategoryGroup> {
    val map = LinkedHashMap<String, MutableList<Subject>>(categories.size + 1)
    val n = categories.size
    for (i in 0 until n) {
        map[categories[i]] = ArrayList(4)
    }
    val sN = subjects.size
    for (i in 0 until sN) {
        val s = subjects[i]
        val key = s.category
        val list = map[key]
        if (list != null) list.add(s) else {
            val created = ArrayList<Subject>(4)
            created.add(s)
            map[key] = created
        }
    }
    val result = ArrayList<CategoryGroup>(map.size)
    for ((key, list) in map) {
        if (list.isEmpty()) continue
        val display = if (key == SANS_CATEGORIE) "Sans catégorie" else key
        val ordered = ArrayList<Subject>(list.size)
        ordered.addAll(list)
        ordered.sortBy { it.name.lowercase() }
        result.add(
            CategoryGroup(
                name = key,
                displayName = display,
                subjects = ordered,
                average = computeAverage(ordered)
            )
        )
    }
    result.sortBy { if (it.name == SANS_CATEGORIE) "\uFFFF" else it.name.lowercase() }
    return result
}

private fun computeAverage(subjects: List<Subject>): Double? {
    var sum = 0.0
    var count = 0
    val n = subjects.size
    for (i in 0 until n) {
        val g = subjects[i].grade
        if (g != null) { sum += g; count++ }
    }
    return if (count == 0) null else sum / count
}
