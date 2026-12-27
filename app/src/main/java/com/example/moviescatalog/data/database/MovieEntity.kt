package com.example.moviescatalog.data.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val genre: String,
    val rating: Int,
    val isWatched: Boolean = false
)
