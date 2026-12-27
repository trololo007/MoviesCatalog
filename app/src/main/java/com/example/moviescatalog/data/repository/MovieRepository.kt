package com.example.moviescatalog.data.repository

import com.example.moviescatalog.data.database.MovieDao
import com.example.moviescatalog.data.database.MovieEntity
import kotlinx.coroutines.flow.Flow

class MovieRepository(
    private val movieDao: MovieDao
) {
    val movies: Flow<List<MovieEntity>> = movieDao.getAllMovies()

    fun getMoviesByWatched(watched: Boolean): Flow<List<MovieEntity>> =
        movieDao.getMoviesByWatched(watched)

    suspend fun addMovie(movie: MovieEntity) {
        movieDao.insert(movie)
    }

    suspend fun updateMovie(movie: MovieEntity) {
        movieDao.update(movie)
    }

    suspend fun deleteMovie(movie: MovieEntity) {
        movieDao.delete(movie)
    }
}
