package com.example.moviescatalog.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moviescatalog.data.database.MovieEntity
import com.example.moviescatalog.data.repository.MovieRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

enum class MovieFilter { ALL, WATCHED, UNWATCHED }

class MovieViewModel(
    private val repository: MovieRepository
) : ViewModel() {

    val movies: Flow<List<MovieEntity>> = repository.movies

    fun getMoviesByWatched(watched: Boolean): Flow<List<MovieEntity>> =
        repository.getMoviesByWatched(watched)

    private val _filter = MutableStateFlow(MovieFilter.ALL)
    val filter: StateFlow<MovieFilter> = _filter

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentMovies: Flow<List<MovieEntity>> = _filter
        .flatMapLatest { f ->
            when (f) {
                MovieFilter.ALL -> repository.movies
                MovieFilter.WATCHED -> repository.getMoviesByWatched(true)
                MovieFilter.UNWATCHED -> repository.getMoviesByWatched(false)
            }
        }

    fun setFilter(value: MovieFilter) {
        _filter.value = value
    }

    fun addMovie(title: String, genre: String, rating: Int) {
        viewModelScope.launch {
            val movie = MovieEntity(
                title = title,
                genre = genre,
                rating = rating
            )
            repository.addMovie(movie)
        }
    }

    fun updateMovie(movie: MovieEntity) {
        viewModelScope.launch {
            repository.updateMovie(movie)
        }
    }

    fun deleteMovie(movie: MovieEntity) {
        viewModelScope.launch {
            repository.deleteMovie(movie)
        }
    }

    fun toggleWatched(movie: MovieEntity) {
        viewModelScope.launch {
            repository.updateMovie(movie.copy(isWatched = !movie.isWatched))
        }
    }

    companion object {
        fun factory(repository: MovieRepository) =
            viewModelFactory {
                initializer {
                    MovieViewModel(repository)
                }
            }
    }
}
