/*
Laboratory Work 9 - Clean Architecture on Android

Simple notes and core Kotlin examples for MovieShelf.
Android UI, Gradle, XML, and unit-test setup appear as comments.
*/

import java.io.IOException


// -------------------------------------------------
// Part A - Data and domain layers
// -------------------------------------------------

// DTO means "server data". It should not leave the data layer.
data class MovieDto(
    val id: Int,
    val title: String,
    val releaseYear: Int,
    val score: Double
)

// Domain model. The UI uses this class instead of MovieDto.
data class Movie(
    val id: Int,
    val title: String,
    val year: Int,
    val rating: Double,
    val isFavorite: Boolean = false
)

data class MoviesResult(
    val movies: List<Movie>,
    val isFromCache: Boolean
)

fun MovieDto.toDomain(isFavorite: Boolean): Movie =
    Movie(
        id = id,
        title = title,
        year = releaseYear,
        rating = score,
        isFavorite = isFavorite
    )

/*
Why separate DTO and Movie?
A JSON field or server name can change without changing the app UI.
The mapper converts MovieDto into Movie at the data/domain boundary.
*/


interface MovieRemoteDataSource {
    suspend fun fetchMovies(): List<MovieDto>
}

class FakeMovieRemoteDataSource : MovieRemoteDataSource {
    var isOnline: Boolean = true

    override suspend fun fetchMovies(): List<MovieDto> {
        if (!isOnline) throw IOException("No connection")

        return listOf(
            MovieDto(1, "The Silk Road Express", 2019, 8.4),
            MovieDto(2, "Midnight in Samarkand", 2021, 7.9),
            MovieDto(3, "Registan Rhapsody", 2018, 8.4),
            MovieDto(4, "Steel Orchard", 2023, 6.8),
            MovieDto(5, "Chorsu Blues", 2020, 7.2),
            MovieDto(6, "Echoes of Khiva", 2022, 9.0),
            MovieDto(7, "Paper Minarets", 2017, 7.9),
            MovieDto(8, "Last Train to Bukhara", 2024, 8.1)
        )
    }
}


interface MovieLocalDataSource {
    suspend fun getCachedMovies(): List<MovieDto>?
    suspend fun saveMovies(movies: List<MovieDto>)
    suspend fun getFavoriteIds(): Set<Int>
    suspend fun setFavorite(id: Int, favorite: Boolean)
}

class InMemoryMovieLocalDataSource : MovieLocalDataSource {
    private var cachedMovies: List<MovieDto>? = null
    private val favoriteIds = mutableSetOf<Int>()

    override suspend fun getCachedMovies(): List<MovieDto>? =
        cachedMovies

    override suspend fun saveMovies(movies: List<MovieDto>) {
        cachedMovies = movies
    }

    override suspend fun getFavoriteIds(): Set<Int> =
        favoriteIds.toSet()

    override suspend fun setFavorite(id: Int, favorite: Boolean) {
        if (favorite) favoriteIds.add(id)
        else favoriteIds.remove(id)
    }
}

/*
The data-source functions use suspend because network and storage work
may take time. suspend lets Kotlin run this work off the UI thread instead
of blocking the app.
*/


// Repository interface belongs to the domain layer.
interface MovieRepository {
    suspend fun getMovies(): MoviesResult
    suspend fun toggleFavorite(movieId: Int): Boolean
}

// Repository implementation belongs to the data layer.
class MovieRepositoryImpl(
    private val remote: MovieRemoteDataSource,
    private val local: MovieLocalDataSource
) : MovieRepository {

    override suspend fun getMovies(): MoviesResult {
        val favoriteIds = local.getFavoriteIds()

        return try {
            val freshDtos = remote.fetchMovies()
            local.saveMovies(freshDtos)

            MoviesResult(
                movies = freshDtos.map { dto ->
                    dto.toDomain(dto.id in favoriteIds)
                },
                isFromCache = false
            )
        } catch (exception: IOException) {
            val cachedDtos = local.getCachedMovies()

            if (cachedDtos != null) {
                MoviesResult(
                    movies = cachedDtos.map { dto ->
                        dto.toDomain(dto.id in favoriteIds)
                    },
                    isFromCache = true
                )
            } else {
                throw exception
            }
        }
    }

    override suspend fun toggleFavorite(movieId: Int): Boolean {
        val favoriteIds = local.getFavoriteIds()
        val isFavorite = movieId !in favoriteIds

        local.setFavorite(movieId, isFavorite)
        return isFavorite
    }
}

/*
The repository joins remote and local data.
- Remote success: fresh data wins.
- Network failure: saved cache is used.
- No cache: the error is shown.
*/


// Domain use cases contain business rules.
class GetMoviesUseCase(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(): MoviesResult {
        val result = repository.getMovies()

        val sortedMovies = result.movies.sortedWith(
            compareByDescending<Movie> { it.rating }
                .thenBy { it.title }
        )

        return result.copy(movies = sortedMovies)
    }
}

class ToggleFavoriteUseCase(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(movieId: Int): Boolean =
        repository.toggleFavorite(movieId)
}

class GetFavoriteMoviesUseCase(
    private val getMovies: GetMoviesUseCase
) {
    suspend operator fun invoke(): MoviesResult {
        val result = getMovies()
        return result.copy(
            movies = result.movies.filter { it.isFavorite }
        )
    }
}

/*
Dependency Rule:
Presentation depends on Domain.
Data depends on Domain.
Domain must not depend on Presentation or Data.

Dependency Inversion:
The use cases depend on MovieRepository, an interface owned by Domain.
MovieRepositoryImpl implements that interface in the Data layer.
This makes data sources replaceable and easy to test.
*/


// -------------------------------------------------
// Part B - Presentation layer
// -------------------------------------------------

sealed interface MovieListUiState {
    data object Loading : MovieListUiState

    data class Success(
        val movies: List<Movie>,
        val isFromCache: Boolean,
        val favoritesOnly: Boolean = false
    ) : MovieListUiState

    data class Error(val message: String) : MovieListUiState
}

/*
In a real Android ViewModel:

class MovieListViewModel(
    private val getMovies: GetMoviesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    private val _state =
        MutableStateFlow<MovieListUiState>(MovieListUiState.Loading)
    val state: StateFlow<MovieListUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onRefresh() = load()

    fun onFavoriteClick(movieId: Int) {
        viewModelScope.launch {
            val isFavorite = toggleFavorite(movieId)

            val current = _state.value
            if (current is MovieListUiState.Success) {
                _state.value = current.copy(
                    movies = current.movies.map { movie ->
                        if (movie.id == movieId) {
                            movie.copy(isFavorite = isFavorite)
                        } else {
                            movie
                        }
                    }
                )
            }
        }
    }

    private fun load() {
        _state.value = MovieListUiState.Loading

        viewModelScope.launch {
            try {
                val result = getMovies()
                _state.value = MovieListUiState.Success(
                    movies = result.movies,
                    isFromCache = result.isFromCache
                )
            } catch (exception: IOException) {
                _state.value = MovieListUiState.Error(
                    "Can't load movies. Check your connection and try again."
                )
            }
        }
    }
}

The ViewModel changes only UI state.
The use case contains business rules.
The repository handles data and storage.
*/


/*
MovieListScreen should show four states:

Loading
- Centered CircularProgressIndicator

Error
- Show the message
- Add a "Retry" Button that calls onRefresh

Success
- Add a "Refresh" TextButton
- If isFromCache is true, show "Offline - showing saved data"
- Use LazyColumn with key = { it.id }

MovieItem
- Show title in bold
- Show "$year - Rating $rating"
- Add Favorite or FavoriteBorder IconButton
- Give the icon a meaningful contentDescription

Four previews are useful:
- Loading
- Success
- Success from cache
- Error
*/


// -------------------------------------------------
// Part B - Composition root
// -------------------------------------------------

/*
The composition root creates all concrete objects.
It is normally where AppContainer, Application, and MainActivity meet.

class AppContainer(context: Context) {
    val remote = FakeMovieRemoteDataSource()

    private val local: MovieLocalDataSource =
        SharedPrefsMovieLocalDataSource(context)

    private val repository: MovieRepository =
        MovieRepositoryImpl(remote, local)

    val getMovies = GetMoviesUseCase(repository)
    val toggleFavorite = ToggleFavoriteUseCase(repository)
}

Only the composition root should know every concrete class.
For example, it knows both the interface and MovieRepositoryImpl.
*/

/*
Task 9 runs:

1. Switch network ON.
   - Wait about 0.8 seconds.
   - Show the sorted movie list.

2. Heart a movie, switch OFF, press Refresh.
   - Keep the cached list.
   - Show "Offline - showing saved data".
   - Keep the heart filled.

3. Start with a fake network turned OFF.
   - Show the Error state.
   - Switch ON and press Retry.
   - Load the list again.
*/


// -------------------------------------------------
// Part C - Architecture checks
// -------------------------------------------------

/*
Task 10 - Separate the domain module

Create a pure Kotlin module named "domain".
Move:
- domain.model
- domain.repository
- domain.usecase

In the app module:
implementation(project(":domain"))

The domain module should not import:
- uz.ttpu.movieshelf.data
- android.util.Log
- Android Context or Activity classes

This separation lets Gradle catch architecture mistakes at compile time.
*/


/*
Task 11 - SharedPreferences data source

Replace InMemoryMovieLocalDataSource with:
SharedPrefsMovieLocalDataSource(context)

Save favorite IDs in SharedPreferences under:
- key: "favorites"
- value type: Set<String>

Do not change the set returned by getStringSet directly.
Copy it first:

val favorites = prefs
    .getStringSet("favorites", emptySet())
    .orEmpty()
    .toMutableSet()

favorites.add(movieId.toString())
prefs.edit()
    .putStringSet("favorites", favorites)
    .apply()

The app process can restart and favorites remain stored.
Only data/AppContainer/MovieShelfApp should change.
Domain and presentation stay untouched.
*/


// -------------------------------------------------
// Unit-test examples
// -------------------------------------------------

/*
GetMoviesUseCaseTest:

Arrange:
- B has 8.0
- A has 8.0
- C has 9.1

Expected result:
- C, A, B

Reason:
- rating descending first
- title ascending for equal ratings

Test the cache flag too:
- isFromCache must pass through unchanged.
*/

/*
MovieRepositoryImplTest:

1. Online load:
- favorite ID 2 is true
- movie 1 isFavorite = false
- movie 2 isFavorite = true
- isFromCache = false

2. Offline after successful load:
- call getMovies once
- set remote.fail = true
- call getMovies again
- isFromCache = true
- returned list remains available

3. Offline with no cache:
- throw IOException

4. Toggle favorite:
- first toggle returns true
- second toggle returns false

Catch only IOException in getMovies().
Do not catch CancellationException.
*/


/*
Task 14 - Favorites-only feature

The feature can be added mainly in Domain and Presentation:
- Domain: GetFavoriteMoviesUseCase
- Presentation: favoritesOnly state and FilterChip
- Composition root: create and pass the new use case

The Data layer should not need any change.
When one movie is un-favorited, remove it immediately from the Favorites view.
*/


/*
Task 15 - Trace one tap

Expected order:
1. MovieItem heart click
2. MovieListViewModel.onFavoriteClick
3. ToggleFavoriteUseCase.invoke
4. MovieRepositoryImpl.toggleFavorite
5. SharedPrefsMovieLocalDataSource.setFavorite

The calls flow inward.
Then the result is sent back outward to the UI.

The source-code dependencies also point inward:
- Presentation depends on Domain
- Data depends on Domain
- Domain depends on neither

The use case is in the pure domain module, so Android Log.d is unavailable.
The clean solution is a Logger interface in Domain.
An Android or console implementation is placed outside the Domain module.
This is Dependency Inversion again.
*/


fun main() {
    println("Laboratory Work 9 - Clean Architecture notes")
}