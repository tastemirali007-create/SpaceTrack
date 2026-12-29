package com.example.spacetrack

import com.example.spacetrack.data.Article
import org.junit.Assert.*
import org.junit.Test

class ArticleTest {

    // Тестке арналған мақала
    private fun createArticle(): Article {

        return Article(
            id = 1,
            title = "NASA Space Mission",
            summary = "New mission to the Moon",
            imageUrl = "https://example.com/image.jpg",
            url = "https://example.com/article",
            newsSite = "NASA",
            publishedAt = "2026-12-29"
        )
    }

    // Test 1: Мақаланың дұрыс құрылуы
    @Test
    fun articleCreatedCorrectly() {

        val article = createArticle()

        assertEquals(1, article.id)

        assertEquals(
            "NASA Space Mission",
            article.title
        )

        assertEquals(
            "NASA",
            article.newsSite
        )
    }

    // Test 2: Бастапқы сақтау күйі
    @Test
    fun articleIsNotSavedByDefault() {

        val article = createArticle()

        assertFalse(article.isSaved)
    }

    // Test 3: Сақталған күйге ауыстыру
    @Test
    fun articleCanBeMarkedAsSaved() {

        val article = createArticle()

        val savedArticle = article.copy(
            isSaved = true
        )

        assertTrue(savedArticle.isSaved)

        assertFalse(article.isSaved)

        assertEquals(
            article.id,
            savedArticle.id
        )
    }

    // Test 4: Сақталған күйден алып тастау
    @Test
    fun articleCanBeMarkedAsUnsaved() {

        val savedArticle = createArticle().copy(
            isSaved = true
        )

        val removedArticle = savedArticle.copy(
            isSaved = false
        )

        assertFalse(removedArticle.isSaved)
    }
}