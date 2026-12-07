package com.notesjojoh.mg.data

object SubjectCodec {
    private const val SEP = '\t'
    private const val LINE = '\n'

    fun encodeSubjects(subjects: List<Subject>): String {
        if (subjects.isEmpty()) return ""
        val sb = StringBuilder(subjects.size * 48)
        val n = subjects.size
        for (i in 0 until n) {
            if (i > 0) sb.append(LINE)
            val s = subjects[i]
            appendEscaped(sb, s.id)
            sb.append(SEP)
            appendEscaped(sb, s.name)
            sb.append(SEP)
            if (s.grade != null) sb.append(s.grade) else sb.append('-')
            sb.append(SEP)
            appendEscaped(sb, s.category)
        }
        return sb.toString()
    }

    fun decodeSubjects(data: String): MutableList<Subject> {
        val out = ArrayList<Subject>(16)
        if (data.isEmpty()) return out
        var start = 0
        val len = data.length
        while (start < len) {
            var end = data.indexOf(LINE, start)
            if (end < 0) end = len
            if (end > start) {
                val line = data.substring(start, end)
                parseLine(line)?.let { out.add(it) }
            }
            start = end + 1
        }
        return out
    }

    fun encodeCategories(categories: List<String>): String {
        if (categories.isEmpty()) return ""
        val sb = StringBuilder(categories.size * 16)
        for (i in categories.indices) {
            if (i > 0) sb.append(LINE)
            appendEscaped(sb, categories[i])
        }
        return sb.toString()
    }

    fun decodeCategories(data: String): MutableList<String> {
        val out = ArrayList<String>(8)
        if (data.isEmpty()) return out
        var start = 0
        val len = data.length
        while (start < len) {
            var end = data.indexOf(LINE, start)
            if (end < 0) end = len
            if (end > start) {
                out.add(unescape(data, start, end))
            }
            start = end + 1
        }
        return out
    }

    private fun parseLine(line: String): Subject? {
        var i = 0
        val len = line.length
        val p1 = nextSep(line, i)
        if (p1 < 0) return null
        i = p1 + 1
        val p2 = nextSep(line, i)
        if (p2 < 0) return null
        i = p2 + 1
        val p3 = nextSep(line, i)
        if (p3 < 0) return null
        val id = unescape(line, 0, p1)
        val name = unescape(line, p1 + 1, p2)
        val gradeStr = line.substring(p2 + 1, p3)
        val grade = if (gradeStr == "-") null else gradeStr.toDoubleOrNull()
        val category = unescape(line, p3 + 1, len)
        if (id.isEmpty() || name.isEmpty()) return null
        return Subject(id = id, name = name, grade = grade, category = category)
    }

    private fun nextSep(s: String, from: Int): Int {
        val i = s.indexOf(SEP, from)
        return i
    }

    private fun appendEscaped(sb: StringBuilder, value: String) {
        val n = value.length
        for (i in 0 until n) {
            val c = value[i]
            when (c) {
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\t' -> sb.append("\\t")
                else -> sb.append(c)
            }
        }
    }

    private fun unescape(s: String, start: Int, end: Int): String {
        var i = start
        var plain = true
        while (i < end) {
            if (s[i] == '\\') { plain = false; break }
            i++
        }
        if (plain) return s.substring(start, end)
        val sb = StringBuilder(end - start)
        i = start
        while (i < end) {
            val c = s[i]
            if (c == '\\' && i + 1 < end) {
                when (s[i + 1]) {
                    '\\' -> { sb.append('\\'); i += 2 }
                    'n' -> { sb.append('\n'); i += 2 }
                    't' -> { sb.append('\t'); i += 2 }
                    else -> { sb.append(c); i++ }
                }
            } else {
                sb.append(c); i++
            }
        }
        return sb.toString()
    }
}
