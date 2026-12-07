package com.notesjojoh.mg.data

data class Subject(
    val id: String,
    val name: String,
    val grade: Double?,
    val category: String
) {
    companion object {
        fun create(name: String, grade: Double?, category: String): Subject =
            Subject(
                id = newId(),
                name = name,
                grade = grade,
                category = category
            )

        fun newId(): String {
            val src = java.lang.Long.toHexString(System.nanoTime())
            val mix = java.lang.Long.toHexString(System.currentTimeMillis())
            return src + mix
        }
    }
}
