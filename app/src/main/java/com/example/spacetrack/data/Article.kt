package com.example.spacetrack.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class Article(

    @PrimaryKey
    val id: Int,

    val title: String,

    val summary: String,

    val imageUrl: String,

    val url: String,

    val newsSite: String,

    val publishedAt: String,

    val isSaved: Boolean = false
)