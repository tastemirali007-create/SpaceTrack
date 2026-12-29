package com.example.spacetrack.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Query("SELECT * FROM articles ORDER BY publishedAt DESC")
    fun getAllArticles(): Flow<List<Article>>

    @Query("SELECT * FROM articles WHERE isSaved = 1 ORDER BY publishedAt DESC")
    fun getSavedArticles(): Flow<List<Article>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArticle(article: Article): Long

    @Query("""
        UPDATE articles SET
        title = :title,
        summary = :summary,
        imageUrl = :imageUrl,
        url = :url,
        newsSite = :newsSite,
        publishedAt = :publishedAt
        WHERE id = :id
    """)
    suspend fun updateArticle(
        id: Int,
        title: String,
        summary: String,
        imageUrl: String,
        url: String,
        newsSite: String,
        publishedAt: String
    )

    @Transaction
    suspend fun insertArticles(articles: List<Article>) {
        articles.forEach { article ->
            if (insertArticle(article) == -1L) {
                updateArticle(
                    article.id,
                    article.title,
                    article.summary,
                    article.imageUrl,
                    article.url,
                    article.newsSite,
                    article.publishedAt
                )
            }
        }
    }

    @Query("UPDATE articles SET isSaved = :isSaved WHERE id = :id")
    suspend fun updateSavedStatus(
        id: Int,
        isSaved: Boolean
    )

    @Query("SELECT * FROM articles WHERE id = :id LIMIT 1")
    suspend fun getArticleById(id: Int): Article?

    @Query("DELETE FROM articles WHERE isSaved = 0")
    suspend fun deleteUnsavedArticles()
}