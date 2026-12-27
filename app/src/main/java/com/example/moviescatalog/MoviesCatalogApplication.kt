package com.example.moviescatalog

import android.app.Application
import com.example.moviescatalog.data.database.AppDatabase
import com.example.moviescatalog.data.repository.MovieRepository

class MoviesCatalogApplication : Application() {
    val repository by lazy {
        MovieRepository(
            AppDatabase
                .getDatabase(this)
                .movieDao()
        )
    }
}
