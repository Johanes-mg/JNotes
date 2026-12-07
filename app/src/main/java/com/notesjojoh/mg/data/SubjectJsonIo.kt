package com.notesjojoh.mg.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SubjectJsonIo {
    fun buildDefaultFileName(nom: String, classe: String): String {
        val cleanNom = sanitizeSegment(nom)
        val cleanClasse = sanitizeSegment(classe)
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val base = listOfNotNull(
            cleanNom.takeIf { it.isNotBlank() },
            cleanClasse.takeIf { it.isNotBlank() },
            dateStr
        ).joinToString("_")
        return "$base.json"
    }

    private fun sanitizeSegment(raw: String): String {
        return raw.trim()
            .replace(Regex("[^a-zA-Z0-9._-]+"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
    }

    fun exportToJson(
        context: Context,
        nom: String,
        classe: String,
        subjects: List<Subject>,
        categories: List<String>
    ): Result<String> {
        return try {
            val root = JSONObject().apply {
                put("app", "JNotes")
                put("nom", nom.trim())
                put("classe", classe.trim())
                put("exportedAt", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date()))
                put("categories", JSONArray(categories))
                val arr = JSONArray()
                for (s in subjects) {
                    arr.put(
                        JSONObject().apply {
                            put("id", s.id)
                            put("name", s.name)
                            if (s.grade != null) put("grade", s.grade) else put("grade", JSONObject.NULL)
                            put("category", s.category)
                        }
                    )
                }
                put("subjects", arr)
            }
            val fileName = buildDefaultFileName(nom, classe)
            val jsonBytes = root.toString(2).toByteArray(Charsets.UTF_8)

            val savedPath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/json")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val itemUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("Création impossible dans Download")
                try {
                    resolver.openOutputStream(itemUri, "wt")?.use { out ->
                        out.write(jsonBytes)
                        out.flush()
                    } ?: throw IllegalStateException("Flux d'écriture indisponible")
                    val doneValues = ContentValues().apply {
                        put(MediaStore.Downloads.IS_PENDING, 0)
                    }
                    resolver.update(itemUri, doneValues, null, null)
                } catch (e: Exception) {
                    runCatching { resolver.delete(itemUri, null, null) }
                    throw e
                }
                "${Environment.DIRECTORY_DOWNLOADS}/$fileName"
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) {
                    downloadsDir.mkdirs()
                }
                val outFile = File(downloadsDir, fileName)
                FileOutputStream(outFile).use { out ->
                    out.write(jsonBytes)
                    out.flush()
                }
                outFile.absolutePath
            }
            Result.success(savedPath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    data class ImportedPayload(
        val subjects: List<Subject>,
        val categories: List<String>
    )

    fun importFromJsonUri(context: Context, uri: Uri): Result<ImportedPayload> {
        return try {
            val rawText = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: return Result.failure(IllegalStateException("Fichier illisible"))

            val cleaned = rawText.removePrefix("\uFEFF").trim()
            if (cleaned.isEmpty()) {
                return Result.failure(IllegalStateException("Fichier JSON vide"))
            }

            val parsedCategories = ArrayList<String>()
            val parsedSubjects = ArrayList<Subject>()

            if (cleaned.startsWith("[")) {
                val arr = JSONArray(cleaned)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val s = parseSubjectObject(obj, parsedCategories) ?: continue
                    parsedSubjects.add(s)
                }
            } else {
                val root = JSONObject(cleaned)
                val catArr = root.optJSONArray("categories")
                if (catArr != null) {
                    for (i in 0 until catArr.length()) {
                        val c = catArr.optString(i, "").trim()
                        if (c.isNotEmpty() && !parsedCategories.contains(c)) {
                            parsedCategories.add(c)
                        }
                    }
                }
                val subArr = root.optJSONArray("subjects")
                if (subArr != null) {
                    for (i in 0 until subArr.length()) {
                        val obj = subArr.optJSONObject(i) ?: continue
                        val s = parseSubjectObject(obj, parsedCategories) ?: continue
                        parsedSubjects.add(s)
                    }
                }
            }

            Result.success(ImportedPayload(subjects = parsedSubjects, categories = parsedCategories))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseSubjectObject(obj: JSONObject, parsedCategories: ArrayList<String>): Subject? {
        val name = obj.optString("name", "").trim()
        if (name.isEmpty()) return null
        val idRaw = obj.optString("id", "").trim()
        val id = if (idRaw.isNotEmpty()) idRaw else Subject.newId()
        val grade = if (obj.isNull("grade") || !obj.has("grade")) {
            null
        } else {
            obj.optDouble("grade", Double.NaN).takeIf { !it.isNaN() }
        }
        val category = obj.optString("category", "").trim()
        if (category.isNotEmpty() && !parsedCategories.contains(category)) {
            parsedCategories.add(category)
        }
        return Subject(
            id = id,
            name = name,
            grade = grade,
            category = category
        )
    }
}
