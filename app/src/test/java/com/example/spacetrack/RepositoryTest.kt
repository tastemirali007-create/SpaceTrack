package com.example.spacetrack

import com.example.spacetrack.data.Article
import com.example.spacetrack.data.ArticleDao
import com.example.spacetrack.data.ArticleDto
import com.example.spacetrack.data.ArticleResponse
import com.example.spacetrack.data.SpaceApi
import com.example.spacetrack.data.SpaceRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class RepositoryTest {

    // Тестке арналған уақытша деректер базасы
    private class FakeArticleDao : ArticleDao {

        private val articles =
            MutableStateFlow<List<Article>>(emptyList())

        override fun getAllArticles():
                Flow<List<Article>> = articles

        override fun getSavedArticles():
                Flow<List<Article>> {

            return articles.map { list ->
                list.filter { it.isSaved }
            }
        }

        override suspend fun insertArticle(
            article: Article
        ): Long {

            if (articles.value.any {
                    it.id == article.id
                }) {
                return -1L
            }

            articles.value =
                articles.value + article

            return article.id.toLong()
        }

        override suspend fun updateArticle(
            id: Int,
            title: String,
            summary: String,
            imageUrl: String,
            url: String,
            newsSite: String,
            publishedAt: String
        ) {

            articles.value =
                articles.value.map { article ->

                    if (article.id == id) {

                        article.copy(
                            title = title,
                            summary = summary,
                            imageUrl = imageUrl,
                            url = url,
                            newsSite = newsSite,
                            publishedAt = publishedAt
                        )

                    } else {
                        article
                    }
                }
        }

        override suspend fun updateSavedStatus(
            id: Int,
            isSaved: Boolean
        ) {

            articles.value =
                articles.value.map { article ->

                    if (article.id == id) {
                        article.copy(
                            isSaved = isSaved
                        )
                    } else {
                        article
                    }
                }
        }

        override suspend fun getArticleById(
            id: Int
        ): Article? {

            return articles.value.find {
                it.id == id
            }
        }

        override suspend fun deleteUnsavedArticles() {

            articles.value =
                articles.value.filter {
                    it.isSaved
                }
        }
    }

    // Тестке арналған API
    private class FakeSpaceApi : SpaceApi {

        var error: Exception? = null

        var response = ArticleResponse(
            count = 0,
            next = null,
            previous = null,
            results = emptyList()
        )

        override suspend fun getArticles(
            limit: Int,
            ordering: String
        ): ArticleResponse {

            error?.let {
                throw it
            }

            return response
        }
    }

    // Тестілік мақала
    private fun createDto(): ArticleDto {

        return ArticleDto(
            id = 1,
            title = "NASA Moon Mission",
            summary = "New space mission",
            imageUrl = "https://example.com/image.jpg",
            url = "https://example.com/article",
            newsSite = "NASA",
            publishedAt = "2026-12-29"
        )
    }

    // Test 1: API сәтті жұмыс істейді
    @Test
    fun refreshArticlesSuccess() = runTest {

        val dao = FakeArticleDao()
        val api = FakeSpaceApi()

        api.response = ArticleResponse(
            count = 1,
            next = null,
            previous = null,
            results = listOf(createDto())
        )

        val repository =
            SpaceRepository(dao, api)

        val result =
            repository.refreshArticles()

        assertTrue(result.isSuccess)

        assertEquals(
            1,
            result.getOrNull()
        )

        assertNotNull(
            dao.getArticleById(1)
        )
    }

    // Test 2: Интернет жоқ
    @Test
    fun noInternetConnection() = runTest {

        val dao = FakeArticleDao()
        val api = FakeSpaceApi()

        api.error = IOException(
            "Network unavailable"
        )

        val repository =
            SpaceRepository(dao, api)

        val result =
            repository.refreshArticles()

        assertTrue(result.isFailure)

        assertEquals(
            "No internet connection",
            result.exceptionOrNull()?.message
        )
    }

    // Test 3: Сервер жауабы кешікті
    @Test
    fun connectionTimeout() = runTest {

        val dao = FakeArticleDao()
        val api = FakeSpaceApi()

        api.error =
            SocketTimeoutException()

        val repository =
            SpaceRepository(dao, api)

        val result =
            repository.refreshArticles()

        assertTrue(result.isFailure)

        assertEquals(
            "Connection timeout",
            result.exceptionOrNull()?.message
        )
    }

    // Test 4: API бос жауап қайтарды
    @Test
    fun emptyApiResponse() = runTest {

        val dao = FakeArticleDao()
        val api = FakeSpaceApi()

        val repository =
            SpaceRepository(dao, api)

        val result =
            repository.refreshArticles()

        assertTrue(result.isFailure)

        assertEquals(
            "No news available",
            result.exceptionOrNull()?.message
        )
    }

    // Test 5: Сервер қатесі
    @Test
    fun serverError() = runTest {

        val dao = FakeArticleDao()
        val api = FakeSpaceApi()

        api.error = HttpException(
            Response.error<ArticleResponse>(
                500,
                "Server error".toResponseBody()
            )
        )

        val repository =
            SpaceRepository(dao, api)

        val result =
            repository.refreshArticles()

        assertTrue(result.isFailure)

        assertEquals(
            "Server error: 500",
            result.exceptionOrNull()?.message
        )
    }

    // Test 6: Мақаланы сақтау
    @Test
    fun saveArticle() = runTest {

        val dao = FakeArticleDao()
        val api = FakeSpaceApi()

        val article =
            createDto().toArticle()

        dao.insertArticle(article)

        val repository =
            SpaceRepository(dao, api)

        repository.toggleSaved(article)

        assertTrue(
            dao.getArticleById(1)?.isSaved == true
        )
    }

    // Test 7: Сақтаудан алып тастау
    @Test
    fun removeSavedArticle() = runTest {

        val dao = FakeArticleDao()
        val api = FakeSpaceApi()

        val article = createDto()
            .toArticle()
            .copy(isSaved = true)

        dao.insertArticle(article)

        val repository =
            SpaceRepository(dao, api)

        repository.toggleSaved(article)

        assertFalse(
            requireNotNull(
                dao.getArticleById(1)
            ).isSaved
        )
    }

    // Test 8: Жаңарту кезінде сақтау күйі сақталады
    @Test
    fun savedStatusSurvivesRefresh() = runTest {

        val dao = FakeArticleDao()
        val api = FakeSpaceApi()

        val savedArticle = createDto()
            .toArticle()
            .copy(isSaved = true)

        dao.insertArticle(savedArticle)

        api.response = ArticleResponse(
            count = 1,
            next = null,
            previous = null,
            results = listOf(
                createDto().copy(
                    title = "Updated NASA Mission"
                )
            )
        )

        val repository =
            SpaceRepository(dao, api)

        val result =
            repository.refreshArticles()

        assertTrue(result.isSuccess)

        val updatedArticle =
            requireNotNull(
                dao.getArticleById(1)
            )

        assertTrue(updatedArticle.isSaved)

        assertEquals(
            "Updated NASA Mission",
            updatedArticle.title
        )
    }

    // Test 9: Интернетсіз бұрынғы мақала жоғалмайды
    @Test
    fun cachedArticleSurvivesNetworkError() = runTest {

        val dao = FakeArticleDao()
        val api = FakeSpaceApi()

        dao.insertArticle(
            createDto().toArticle()
        )

        api.error = IOException()

        val repository =
            SpaceRepository(dao, api)

        val result =
            repository.refreshArticles()

        assertTrue(result.isFailure)

        assertNotNull(
            repository.getArticleById(1)
        )
    }

    // Test 10: Бос деректер қауіпсіз өңделеді
    @Test
    fun nullArticleFieldsAreHandled() {

        val dto = ArticleDto(
            id = 2,
            title = null,
            summary = null,
            imageUrl = null,
            url = null,
            newsSite = null,
            publishedAt = null
        )

        val article = dto.toArticle()

        assertEquals("", article.title)
        assertEquals("", article.summary)
        assertEquals("", article.imageUrl)
        assertEquals("", article.url)
        assertEquals("", article.newsSite)
        assertEquals("", article.publishedAt)
        assertFalse(article.isSaved)
    }

    // Test 11: Coroutine тоқтатылуын дұрыс өңдеу
    @Test
    fun cancellationIsNotSwallowed() = runTest {

        val dao = FakeArticleDao()
        val api = FakeSpaceApi()

        api.error = CancellationException()

        val repository =
            SpaceRepository(dao, api)

        try {

            repository.refreshArticles()

            fail("CancellationException expected")

        } catch (e: CancellationException) {

            assertTrue(true)
        }
    }
}