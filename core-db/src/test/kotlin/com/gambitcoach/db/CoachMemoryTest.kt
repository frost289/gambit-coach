package com.gambitcoach.db

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CoachMemoryTest {
    @Test
    fun remembersRecurringMistakesAcrossLoads() {
        val file = Files.createTempFile("gambit-memory", ".txt").toFile()
        val memory = CoachMemory(file)
        memory.recordMistake("Back rank")
        memory.recordMistake("Back rank")
        memory.recordMistake("Hanging piece")

        val reloaded = CoachMemory(file).apply { load() }
        assertEquals(listOf("Back rank" to 2, "Hanging piece" to 1), reloaded.recurringThemes())
        assertTrue(reloaded.exportJson().contains("Back rank"))
        file.delete()
    }
}
