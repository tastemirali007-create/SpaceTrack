package com.example.spacetrack.data

data class ArticleDto(
    val id: Int,
    val title: String?,
    val summary: String?,
    val imageUrl: String?,
    val url: String?,
    val newsSite: String?,
    val publishedAt: String?
) {
    fun toArticle(): Article {
        return Article(
            id = id,
            title = title.orEmpty(),
            summary = summary.orEmpty(),
            imageUrl = imageUrl.orEmpty(),
            url = url.orEmpty(),
            newsSite = newsSite.orEmpty(),
            publishedAt = publishedAt.orEmpty()
        )
    }
}

data class ArticleResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<ArticleDto>?
)