package com.gambitcoach.db

import java.io.File

class CoachMemory(private val file: File) {
    private val counts = linkedMapOf<String, Int>()

    fun recordMistake(theme: String) {
        counts[theme] = counts.getOrDefault(theme, 0) + 1
        save()
    }

    fun recurringThemes(limit: Int = 5): List<Pair<String, Int>> =
        counts.entries.sortedByDescending { it.value }.take(limit).map { it.key to it.value }

    fun save() {
        file.parentFile?.mkdirs()
        file.writeText(counts.entries.joinToString("\n") { "${it.key}\t${it.value}" })
    }

    fun load() {
        counts.clear()
        if (!file.exists()) return
        file.readLines().forEach { line ->
            val parts = line.split('\t')
            if (parts.size == 2) parts[1].toIntOrNull()?.let { counts[parts[0]] = it }
        }
    }

    fun exportJson(): String = counts.entries.joinToString(",", "{\"mistakes\":{", "}}") {
        "\"${it.key.replace("\"", "\\\"")}\":${it.value}"
    }
}
