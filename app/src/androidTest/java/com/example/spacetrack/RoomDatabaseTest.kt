package com.example.spacetrack

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.spacetrack.data.Article
import com.example.spacetrack.data.ArticleDao
import com.example.spacetrack.data.SpaceDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomDatabaseTest {

    private lateinit var database: SpaceDatabase
    private lateinit var dao: ArticleDao

    // Әр тест алдында уақытша база құру
    @Before
    fun setup() {

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            SpaceDatabase::class.java
        ).build()

        dao = database.articleDao()
    }

    // Әр тест аяқталғаннан кейін базаны жабу
    @After
    fun tearDown() {

        database.close()
    }

    // Тестілік мақала
    private fun createArticle(
        id: Int = 1,
        isSaved: Boolean = false
    ): Article {

        return Article(
            id = id,
            title = "NASA Space Mission",
            summary = "New mission to the Moon",
            imageUrl = "https://example.com/image.jpg",
            url = "https://example.com/article",
            newsSite = "NASA",
            publishedAt = "2026-12-29",
            isSaved = isSaved
        )
    }

    // Test 1: Мақаланы базаға енгізу
    @Test
    fun insertArticle() = runBlocking {

        val article = createArticle()

        dao.insertArticle(article)

        val articles =
            dao.getAllArticles().first()

        assertEquals(1, articles.size)

        assertEquals(
            article,
            articles.first()
        )
    }

    // Test 2: ID арқылы мақаланы іздеу
    @Test
    fun findArticleById() = runBlocking {

        dao.insertArticle(
            createArticle()
        )

        val article =
            dao.getArticleById(1)

        assertNotNull(article)

        assertEquals(
            "NASA Space Mission",
            article?.title
        )

        assertNull(
            dao.getArticleById(999)
        )
    }

    // Test 3: Мақаланы сақтау
    @Test
    fun saveArticle() = runBlocking {

        dao.insertArticle(
            createArticle()
        )

        dao.updateSavedStatus(
            id = 1,
            isSaved = true
        )

        val savedArticles =
            dao.getSavedArticles().first()

        assertEquals(
            1,
            savedArticles.size
        )

        assertTrue(
            savedArticles.first().isSaved
        )
    }

    // Test 4: Сақтаудан алып тастау
    @Test
    fun removeSavedArticle() = runBlocking {

        dao.insertArticle(
            createArticle(isSaved = true)
        )

        dao.updateSavedStatus(
            id = 1,
            isSaved = false
        )

        val savedArticles =
            dao.getSavedArticles().first()

        assertTrue(
            savedArticles.isEmpty()
        )

        assertFalse(
            requireNotNull(
                dao.getArticleById(1)
            ).isSaved
        )
    }

    // Test 5: Жаңарту кезінде сақтау күйі сақталады
    @Test
    fun savedStatusSurvivesUpdate() = runBlocking {

        dao.insertArticle(
            createArticle(isSaved = true)
        )

        val updatedArticle =
            createArticle().copy(
                title = "Updated NASA Mission"
            )

        dao.insertArticles(
            listOf(updatedArticle)
        )

        val article = requireNotNull(
            dao.getArticleById(1)
        )

        assertTrue(article.isSaved)

        assertEquals(
            "Updated NASA Mission",
            article.title
        )

        assertEquals(
            1,
            dao.getAllArticles().first().size
        )
    }

    // Test 6: Сақталмаған мақалаларды өшіру
    @Test
    fun deleteUnsavedArticles() = runBlocking {

        dao.insertArticle(
            createArticle(
                id = 1,
                isSaved = true
            )
        )

        dao.insertArticle(
            createArticle(
                id = 2,
                isSaved = false
            )
        )

        dao.deleteUnsavedArticles()

        val articles =
            dao.getAllArticles().first()

        assertEquals(
            1,
            articles.size
        )

        assertEquals(
            1,
            articles.first().id
        )

        assertTrue(
            articles.first().isSaved
        )

        assertNull(
            dao.getArticleById(2)
        )
    }
}