package com.notesjojoh.mg.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "jnotes")

class SubjectRepository(context: Context) {
    private val appContext = context.applicationContext

    private val KEY_SUBJECTS = stringPreferencesKey("subjects_v2")
    private val KEY_CATEGORIES = stringPreferencesKey("categories_v2")

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var collectorJob: Job? = null

    private val _subjects = mutableStateListOf<Subject>()
    val subjects: SnapshotStateList<Subject> = _subjects

    private val _categories = mutableStateListOf<String>()
    val categories: SnapshotStateList<String> = _categories

    private var lastSubjectsEncoded: String = ""
    private var lastCategoriesEncoded: String = ""

    init {
        startCollecting()
    }

    private fun startCollecting() {
        collectorJob?.cancel()
        collectorJob = scope.launch {
            appContext.dataStore.data
                .catch { }
                .collect { prefs ->
                    val subjectsRaw = prefs[KEY_SUBJECTS] ?: ""
                    if (subjectsRaw != lastSubjectsEncoded) {
                        lastSubjectsEncoded = subjectsRaw
                        val decoded = SubjectCodec.decodeSubjects(subjectsRaw)
                        applySubjects(decoded)
                    }
                    val catsRaw = prefs[KEY_CATEGORIES] ?: ""
                    if (catsRaw != lastCategoriesEncoded) {
                        lastCategoriesEncoded = catsRaw
                        val decoded = SubjectCodec.decodeCategories(catsRaw)
                        applyCategories(decoded)
                    }
                }
        }
    }

    private fun applySubjects(list: List<Subject>) {
        val current = _subjects
        if (current.size == list.size) {
            var same = true
            for (i in current.indices) {
                if (current[i] != list[i]) { same = false; break }
            }
            if (same) return
        }
        current.clear()
        current.addAll(list)
    }

    private fun applyCategories(list: List<String>) {
        val current = _categories
        if (current.size == list.size) {
            var same = true
            for (i in current.indices) {
                if (current[i] != list[i]) { same = false; break }
            }
            if (same) return
        }
        current.clear()
        current.addAll(list)
    }

    private fun persistSubjects() {
        val snapshot = ArrayList<Subject>(_subjects.size)
        snapshot.addAll(_subjects)
        scope.launch {
            val encoded = SubjectCodec.encodeSubjects(snapshot)
            lastSubjectsEncoded = encoded
            appContext.dataStore.edit { it[KEY_SUBJECTS] = encoded }
        }
    }

    private fun persistCategories() {
        val snapshot = ArrayList<String>(_categories.size)
        snapshot.addAll(_categories)
        scope.launch {
            val encoded = SubjectCodec.encodeCategories(snapshot)
            lastCategoriesEncoded = encoded
            appContext.dataStore.edit { it[KEY_CATEGORIES] = encoded }
        }
    }

    fun replaceAllData(newSubjects: List<Subject>, newCategories: List<String>) {
        _categories.clear()
        for (c in newCategories) {
            val trimmed = c.trim()
            if (trimmed.isNotEmpty() && !_categories.contains(trimmed)) {
                _categories.add(trimmed)
            }
        }
        _subjects.clear()
        for (s in newSubjects) {
            if (s.category.isNotEmpty() && !_categories.contains(s.category)) {
                _categories.add(s.category)
            }
            _subjects.add(s)
        }
        persistCategories()
        persistSubjects()
    }

    fun addCategory(category: String) {
        val trimmed = category.trim()
        if (trimmed.isEmpty()) return
        if (_categories.contains(trimmed)) return
        _categories.add(trimmed)
        persistCategories()
    }

    fun deleteCategory(category: String) {
        var subjectsChanged = false
        val toRemove = ArrayList<Int>(8)
        for (i in _subjects.indices) {
            if (_subjects[i].category == category) toRemove.add(i)
        }
        if (toRemove.isNotEmpty()) {
            subjectsChanged = true
            for (i in toRemove.indices.reversed()) {
                _subjects.removeAt(toRemove[i])
            }
        }
        if (_categories.remove(category)) {
            persistCategories()
        }
        if (subjectsChanged) persistSubjects()
    }

    fun addSubject(name: String, grade: Double?, category: String) {
        val n = name.trim()
        if (n.isEmpty()) return
        val c = category.trim()
        if (c.isNotEmpty() && !_categories.contains(c)) {
            _categories.add(c)
            persistCategories()
        }
        _subjects.add(Subject.create(n, grade, c))
        persistSubjects()
    }

    fun updateSubject(id: String, name: String, grade: Double?, category: String) {
        val n = name.trim()
        if (n.isEmpty()) return
        var idx = -1
        for (i in _subjects.indices) {
            if (_subjects[i].id == id) { idx = i; break }
        }
        if (idx < 0) return
        val c = category.trim()
        if (c.isNotEmpty() && !_categories.contains(c)) {
            _categories.add(c)
            persistCategories()
        }
        val old = _subjects[idx]
        _subjects[idx] = old.copy(name = n, grade = grade, category = c)
        persistSubjects()
    }

    fun deleteSubject(id: String) {
        var idx = -1
        for (i in _subjects.indices) {
            if (_subjects[i].id == id) { idx = i; break }
        }
        if (idx < 0) return
        _subjects.removeAt(idx)
        persistSubjects()
    }

    fun getAverage(): Double? {
        var sum = 0.0
        var count = 0
        val list = _subjects
        val n = list.size
        for (i in 0 until n) {
            val g = list[i].grade
            if (g != null) { sum += g; count++ }
        }
        return if (count == 0) null else sum / count
    }

    fun dispose() {
        collectorJob?.cancel()
        collectorJob = null
        scope.cancel()
    }
}
