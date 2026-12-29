package com.example.spacetrack.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class SpaceRepository(
    private val articleDao: ArticleDao,
    private val api: SpaceApi = RetrofitClient.api
) {

    // Барлық жаңалықтарды Room базасынан алу
    val allArticles: Flow<List<Article>> =
        articleDao.getAllArticles()

    // Сақталған жаңалықтарды алу
    val savedArticles: Flow<List<Article>> =
        articleDao.getSavedArticles()

    // API арқылы жаңалықтарды жаңарту
    suspend fun refreshArticles(): Result<Int> {

        return try {

            val response = api.getArticles()

            val articles = response.results
                .orEmpty()
                .map { it.toArticle() }

            if (articles.isEmpty()) {
                return Result.failure(
                    Exception("No news available")
                )
            }

            articleDao.insertArticles(articles)

            Result.success(articles.size)

        } catch (e: CancellationException) {

            throw e

        } catch (e: SocketTimeoutException) {

            Result.failure(
                Exception("Connection timeout", e)
            )

        } catch (e: IOException) {

            Result.failure(
                Exception("No internet connection", e)
            )

        } catch (e: HttpException) {

            Result.failure(
                Exception("Server error: ${e.code()}", e)
            )

        } catch (e: Exception) {

            Result.failure(
                Exception("Unable to load news", e)
            )
        }
    }

    // Мақаланы сақтау немесе сақтаудан алып тастау
    suspend fun toggleSaved(article: Article) {

        articleDao.updateSavedStatus(
            id = article.id,
            isSaved = !article.isSaved
        )
    }

    // ID арқылы мақаланы алу
    suspend fun getArticleById(id: Int): Article? {

        return articleDao.getArticleById(id)
    }
}