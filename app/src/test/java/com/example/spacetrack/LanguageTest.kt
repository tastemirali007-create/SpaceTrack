package com.example.spacetrack

import com.example.spacetrack.translation.AppTranslations
import org.junit.Assert.*
import org.junit.Test

class LanguageTest {

    // Test 5: Қазақша интерфейс
    @Test
    fun kazakhLanguageWorks() {

        val strings = AppTranslations.get("kk")

        assertEquals(
            "Жаңалықтар",
            strings.news
        )

        assertTrue(
            strings.saved.isNotBlank()
        )
    }

    // Test 6: Ағылшынша интерфейс
    @Test
    fun englishLanguageWorks() {

        val strings = AppTranslations.get("en")

        assertEquals(
            "News",
            strings.news
        )

        assertEquals(
            "Saved",
            strings.saved
        )
    }
}