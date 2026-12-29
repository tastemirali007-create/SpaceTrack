package com.example.spacetrack.data

import retrofit2.http.GET
import retrofit2.http.Query

interface SpaceApi {

    @GET("articles/")
    suspend fun getArticles(
        @Query("limit") limit: Int = 30,
        @Query("ordering") ordering: String = "-published_at"
    ): ArticleResponse
}