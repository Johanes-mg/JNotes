package com.notesjojoh.mg.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID

private val Context.dataStore by preferencesDataStore("subjects")

@Serializable
data class Subject(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val grade: Double? = null,
    val category: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class SubjectList(val items: List<Subject> = emptyList())

@Serializable
data class CategoryList(val items: List<String> = emptyList())

class SubjectRepository(private val context: Context) {
    private val SUBJECTS_KEY = stringPreferencesKey("subjects_data")
    private val CATEGORIES_KEY = stringPreferencesKey("categories_data")
    private val json = Json { 
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _subjects = mutableStateListOf<Subject>()
    val subjects: SnapshotStateList<Subject> = _subjects
    
    private val _categories = mutableStateListOf<String>()
    val categories: SnapshotStateList<String> = _categories

    private val lock = Any()

    init {
        loadSubjects()
        loadCategories()
    }

    private fun loadSubjects() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                context.dataStore.data.collect { preferences ->
                    val jsonString = preferences[SUBJECTS_KEY] ?: ""
                    if (jsonString.isNotEmpty()) {
                        val subjectList = json.decodeFromString<SubjectList>(jsonString)
                        synchronized(lock) {
                            _subjects.clear()
                            _subjects.addAll(subjectList.items)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun loadCategories() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                context.dataStore.data.collect { preferences ->
                    val jsonString = preferences[CATEGORIES_KEY] ?: ""
                    if (jsonString.isNotEmpty()) {
                        val categoryList = json.decodeFromString<CategoryList>(jsonString)
                        synchronized(lock) {
                            _categories.clear()
                            _categories.addAll(categoryList.items)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun saveSubjects() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val currentList = synchronized(lock) { _subjects.toList() }
                val subjectList = SubjectList(currentList)
                val jsonString = json.encodeToString(SubjectList.serializer(), subjectList)
                context.dataStore.edit { preferences ->
                    preferences[SUBJECTS_KEY] = jsonString
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun saveCategories() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val currentList = synchronized(lock) { _categories.toList() }
                val categoryList = CategoryList(currentList)
                val jsonString = json.encodeToString(CategoryList.serializer(), categoryList)
                context.dataStore.edit { preferences ->
                    preferences[CATEGORIES_KEY] = jsonString
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun refresh() {
        loadSubjects()
        loadCategories()
    }

    fun addCategory(category: String) {
        val trimmed = category.trim()
        if (trimmed.isNotBlank()) {
            synchronized(lock) {
                if (!_categories.contains(trimmed)) {
                    _categories.add(trimmed)
                }
            }
            saveCategories()
        }
    }

    fun deleteCategory(category: String) {
        val subjectsToDelete = synchronized(lock) {
            _subjects.filter { it.category == category }.toList()
        }
        subjectsToDelete.forEach { subject ->
            synchronized(lock) {
                _subjects.removeAll { it.id == subject.id }
            }
        }
        synchronized(lock) {
            _categories.removeAll { it == category }
        }
        saveCategories()
        saveSubjects()
    }

    fun addSubject(name: String, grade: Double? = null, category: String = "") {
        if (name.isNotBlank()) {
            if (category.isNotBlank()) {
                synchronized(lock) {
                    if (!_categories.contains(category)) {
                        _categories.add(category)
                    }
                }
                saveCategories()
            }
            synchronized(lock) {
                _subjects.add(Subject(name = name.trim(), grade = grade, category = category.trim()))
            }
            saveSubjects()
        }
    }

    fun updateSubject(id: String, name: String, grade: Double? = null, category: String = "") {
        if (name.isNotBlank()) {
            if (category.isNotBlank()) {
                synchronized(lock) {
                    if (!_categories.contains(category)) {
                        _categories.add(category)
                    }
                }
                saveCategories()
            }
            synchronized(lock) {
                val index = _subjects.indexOfFirst { it.id == id }
                if (index != -1) {
                    _subjects[index] = _subjects[index].copy(
                        name = name.trim(), 
                        grade = grade, 
                        category = category.trim()
                    )
                }
            }
            saveSubjects()
        }
    }

    fun deleteSubject(id: String) {
        synchronized(lock) {
            _subjects.removeAll { it.id == id }
        }
        saveSubjects()
    }

    fun deleteAllSubjects() {
        synchronized(lock) {
            _subjects.clear()
        }
        saveSubjects()
    }

    fun getSubjectsByCategory(category: String): List<Subject> {
        return synchronized(lock) {
            if (category == "Sans catégorie") {
                _subjects.filter { it.category.isEmpty() }
            } else {
                _subjects.filter { it.category == category }
            }
        }
    }

    fun getCategoryAverage(category: String): Double? {
        val subjects = getSubjectsByCategory(category).filter { it.grade != null }
        if (subjects.isEmpty()) return null
        return subjects.map { it.grade!! }.average()
    }

    fun getCategoryTotal(category: String): Double? {
        val subjects = getSubjectsByCategory(category).filter { it.grade != null }
        if (subjects.isEmpty()) return null
        return subjects.map { it.grade!! }.sum()
    }

    fun getCategoryCount(category: String): Int {
        return getSubjectsByCategory(category).size
    }

    fun getAverage(): Double? {
        val subjectsWithGrades = synchronized(lock) {
            _subjects.filter { it.grade != null }
        }
        if (subjectsWithGrades.isEmpty()) return null
        return subjectsWithGrades.map { it.grade!! }.average()
    }

    fun getSubjectCount(): Int = synchronized(lock) { _subjects.size }
}
