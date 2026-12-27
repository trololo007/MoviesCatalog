package com.example.moviescatalog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviescatalog.MoviesCatalogApplication
import com.example.moviescatalog.data.database.MovieEntity

@Composable
fun MovieRoute() {
    val context = LocalContext.current
    val application = context.applicationContext as MoviesCatalogApplication
    val factory = remember(application) {
        MovieViewModel.factory(application.repository)
    }
    val viewModel: MovieViewModel = viewModel(factory = factory)

    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val movies by viewModel.currentMovies.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    MovieScreen(
        filter = filter,
        movies = movies,
        onFilterChange = viewModel::setFilter,
        onAdd = viewModel::addMovie,
        onUpdate = viewModel::updateMovie,
        onDelete = viewModel::deleteMovie,
        onToggleWatched = viewModel::toggleWatched
    )
}

@Composable
fun MovieScreen(
    filter: MovieFilter,
    movies: List<MovieEntity>,
    onFilterChange: (MovieFilter) -> Unit,
    onAdd: (String, String, Int) -> Unit,
    onUpdate: (MovieEntity) -> Unit,
    onDelete: (MovieEntity) -> Unit,
    onToggleWatched: (MovieEntity) -> Unit
) {
    var editing by remember { mutableStateOf<MovieEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить фильм")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Text(
                text = "Каталог фильмов",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp)
            )

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    MovieFilter.ALL to "Все",
                    MovieFilter.WATCHED to "Просмотренные",
                    MovieFilter.UNWATCHED to "Непросмотренные"
                ).forEach { (value, label) ->
                    FilterChip(
                        selected = filter == value,
                        onClick = { onFilterChange(value) },
                        label = { Text(label) }
                    )
                }
            }

            if (movies.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Фильмов пока нет")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(movies, key = { it.id }) { movie ->
                        MovieItem(
                            movie = movie,
                            onToggleWatched = { onToggleWatched(movie) },
                            onEdit = { editing = movie },
                            onDelete = { onDelete(movie) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog || editing != null) {
        MovieDialog(
            initial = editing,
            onDismiss = {
                showAddDialog = false
                editing = null
            },
            onSave = { title, genre, rating ->
                val current = editing
                if (current == null) {
                    onAdd(title, genre, rating)
                } else {
                    onUpdate(current.copy(title = title, genre = genre, rating = rating))
                }
                showAddDialog = false
                editing = null
            }
        )
    }
}

@Composable
fun MovieItem(
    movie: MovieEntity,
    onToggleWatched: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(movie.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${movie.genre} • Оценка: ${movie.rating}/10",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = movie.isWatched, onCheckedChange = { onToggleWatched() })
                Text("Просмотрен")
            }
        }
    }
}

@Composable
fun MovieDialog(
    initial: MovieEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var genre by remember { mutableStateOf(initial?.genre ?: "") }
    var rating by remember { mutableFloatStateOf((initial?.rating ?: 5).toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Новый фильм" else "Редактирование") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Жанр") },
                    singleLine = true
                )
                Text("Оценка: ${rating.toInt()}/10")
                Slider(
                    value = rating,
                    onValueChange = { rating = it },
                    valueRange = 1f..10f,
                    steps = 8
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(title.trim(), genre.trim(), rating.toInt()) },
                enabled = title.isNotBlank()
            ) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
