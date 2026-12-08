/*
Laboratory Work 8 - Architecting a Compose UI

Short answers and code for Tasks 1-15.
This file is a reference for the ComposeArchLab Android Studio project.
*/

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


// -------------------------------------------------
// Task 1 - Project setup
// -------------------------------------------------

/*
Create a new Compose project named ComposeArchLab.

Project details:
- Package: uz.ttpu.composearchlab
- Minimum SDK: API 24
- Build language: Kotlin DSL

Create a Git repository from Android Studio. Make the first commit:

git add .
git commit -m "chore: initial project"

Create and use the lab branch:

git switch -c lab-8
*/


// -------------------------------------------------
// Tasks 2 and 3 - State and state hoisting
// -------------------------------------------------

@Composable
fun NameScreen(modifier: Modifier = Modifier) {
    var name by rememberSaveable { mutableStateOf("") }

    NameField(
        name = name,
        onNameChange = { name = it },
        modifier = modifier
    )
}

@Composable
fun NameField(
    name: String,
    onNameChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.padding(24.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Name") }
        )

        Text("Hello, $name!")
    }
}

@Preview(showBackground = true)
@Composable
fun NameFieldPreview() {
    NameField(
        name = "Amin",
        onNameChange = {}
    )
}

/*
remember keeps state while the composable stays in the composition.
rememberSaveable also saves it in a Bundle, so it survives rotation.

NameField is stateless: it receives the name and reports every change.
NameScreen is stateful: it owns the name and changes it.
*/


// -------------------------------------------------
// Task 4 - Pass only the needed data
// -------------------------------------------------

data class News(
    val title: String,
    val subtitle: String,
    val views: Int
)

@Composable
fun Header(news: News) {
    Column {
        Text(news.title)
        Text(news.subtitle)
    }
}

@Composable
fun Header(title: String, subtitle: String) {
    Column {
        Text(title)
        Text(subtitle)
    }
}

@Composable
fun NewsScreen(modifier: Modifier = Modifier) {
    var news by remember {
        mutableStateOf(
            News(
                title = "Compose is declarative",
                subtitle = "State in, UI out",
                views = 0
            )
        )
    }

    Column(modifier.padding(24.dp)) {
        // Better design: pass title and subtitle separately.
        // Header does not need views or the entire News object.
        Header(news.title, news.subtitle)

        // Pass a whole object when the parameters belong together
        // and are always used together, or when the object is a domain model.
        Header(news)

        Text("Views: ${news.views}")

        Button(onClick = {
            news = news.copy(views = news.views + 1)
        }) {
            Text("Add view")
        }
    }
}

/*
Header(title, subtitle) is usually the better design.
It needs only the values it displays, so changing views does not affect it.

Use a complete class if several parameters represent one real object,
such as a News item or User, and almost every screen use that object together.
*/


// -------------------------------------------------
// Task 5 - Sign-in screen state
// -------------------------------------------------

sealed interface SignInUiState {
    data object SignedOut : SignInUiState
    data object InProgress : SignInUiState
    data class Error(val message: String) : SignInUiState
    data class SignedIn(val email: String) : SignInUiState
}

/*
A sealed interface is better than an enum here because its states need
different data. Error has a message and SignedIn has an email.
An enum cannot hold this extra data for individual cases.
*/


// -------------------------------------------------
// Task 6 - Sign-in ViewModel
// -------------------------------------------------

class SignInViewModel : ViewModel() {
    private val _uiState =
        mutableStateOf<SignInUiState>(SignInUiState.SignedOut)

    val uiState: State<SignInUiState>
        get() = _uiState

    fun onSignIn(email: String, password: String) {
        // Ignore double taps while sign-in is running.
        if (_uiState.value is SignInUiState.InProgress) return

        _uiState.value = SignInUiState.InProgress

        viewModelScope.launch {
            delay(1500)

            _uiState.value = if (password == "kotlin123") {
                SignInUiState.SignedIn(email)
            } else {
                SignInUiState.Error("Wrong email or password")
            }
        }
    }

    fun onErrorShown() {
        if (_uiState.value is SignInUiState.Error) {
            _uiState.value = SignInUiState.SignedOut
        }
    }
}

/*
_uiState is private and mutable so only the ViewModel can change it.
uiState is exposed as a read-only State, keeping state encapsulated.
*/


// -------------------------------------------------
// Tasks 7 and 8 - Sign-in screen and Snackbar
// -------------------------------------------------

@Composable
fun SignInScreen(
    uiState: SignInUiState,
    onSignIn: (email: String, password: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (uiState) {
            is SignInUiState.SignedIn -> {
                Text("Welcome, ${uiState.email}")
            }

            else -> {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { onSignIn(email, password) },
                    enabled = uiState !is SignInUiState.InProgress,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign in")
                }

                if (uiState is SignInUiState.InProgress) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
fun SignInRoute(
    viewModel: SignInViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    innerPadding: PaddingValues = PaddingValues()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.uiState

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.padding(innerPadding)
    ) { contentPadding ->
        LaunchedEffect(uiState) {
            if (uiState is SignInUiState.Error) {
                snackbarHostState.showSnackbar(
                    (uiState as SignInUiState.Error).message
                )

                // Consume the error after showing it once.
                viewModel.onErrorShown()
            }
        }

        SignInScreen(
            uiState = uiState,
            onSignIn = viewModel::onSignIn,
            modifier = Modifier.padding(contentPadding)
        )
    }
}

/*
Before the fix, the ViewModel keeps the Error state.
After rotation, the effect is recreated and shows the old Snackbar again.

After the fix, onErrorShown changes Error back to SignedOut after the
Snackbar is shown. This makes the Snackbar appear only once.
*/


// -------------------------------------------------
// Task 10 - Taste Picker state
// -------------------------------------------------

const val REQUIRED_LIKES = 3

data class Artist(
    val id: Int,
    val name: String,
    val genre: String
)

val seedArtists = listOf(
    Artist(1, "Nilufar Skye", "Pop"),
    Artist(2, "Amir Neon", "Pop"),
    Artist(3, "Zarina Bloom", "Pop"),
    Artist(4, "Iron Caravan", "Rock"),
    Artist(5, "Qora Tun", "Rock"),
    Artist(6, "Steel Orchard", "Rock"),
    Artist(7, "Midnight Samarkand", "Jazz"),
    Artist(8, "Blue Registan", "Jazz"),
    Artist(9, "Saida Quartet", "Jazz"),
    Artist(10, "Silk Road Duo", "Folk"),
    Artist(11, "Navruz Ensemble", "Folk"),
    Artist(12, "Chor Minor", "Folk")
)

data class TastePickerState(
    val artists: List<Artist>,
    val selectedGenre: String? = null,
    val likedIds: Set<Int> = emptySet()
) {
    val genres: List<String>
        get() = artists.map { it.genre }.distinct()

    val visibleArtists: List<Artist>
        get() = if (selectedGenre == null) {
            artists
        } else {
            artists.filter { it.genre == selectedGenre }
        }

    val likedCount: Int
        get() = likedIds.size

    val canContinue: Boolean
        get() = likedCount >= REQUIRED_LIKES
}

/*
likedIds is a Set because each artist can be liked only once.
copy changes the state by creating a new immutable object instead of changing
the current object. This keeps UI state predictable and avoids direct UI writes.
*/


// -------------------------------------------------
// Task 11 - Taste Picker ViewModel
// -------------------------------------------------

class TastePickerViewModel : ViewModel() {
    private val _state =
        MutableStateFlow(TastePickerState(artists = seedArtists))

    val state: StateFlow<TastePickerState> =
        _state.asStateFlow()

    fun onGenreClick(genre: String) {
        _state.update { current ->
            current.copy(
                selectedGenre =
                    if (current.selectedGenre == genre) null else genre
            )
        }
    }

    fun onArtistLikeToggled(id: Int) {
        _state.update { current ->
            val newLikedIds =
                if (id in current.likedIds) {
                    current.likedIds - id
                } else {
                    current.likedIds + id
                }

            current.copy(likedIds = newLikedIds)
        }
    }
}


// -------------------------------------------------
// Task 12 - Artist Card and Grid
// -------------------------------------------------

@Composable
fun ArtistCard(
    artist: Artist,
    liked: Boolean,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(
                    color = Color.hsv(
                        hue = (artist.id * 47 % 360).toFloat(),
                        saturation = 0.5f,
                        value = 0.8f
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = artist.name.first().toString(),
                style = MaterialTheme.typography.titleLarge
            )
        }

        Text(
            text = artist.name,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        IconButton(onClick = onLikeClick) {
            Icon(
                imageVector =
                    if (liked) Icons.Default.Favorite
                    else Icons.Default.FavoriteBorder,
                contentDescription =
                    if (liked) "Remove ${artist.name} from favorites"
                    else "Add ${artist.name} to favorites"
            )
        }
    }
}

@Composable
fun ArtistGrid(
    artists: List<Artist>,
    likedIds: Set<Int>,
    onLikeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier
    ) {
        items(
            items = artists,
            key = { artist -> artist.id }
        ) { artist ->
            ArtistCard(
                artist = artist,
                liked = artist.id in likedIds,
                onLikeClick = { onLikeClick(artist.id) }
            )
        }
    }
}


// -------------------------------------------------
// Task 13 - Genre chips
// -------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenreChips(
    genres: List<String>,
    selectedGenre: String?,
    onGenreClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(genres.size) { index ->
            val genre = genres[index]

            FilterChip(
                selected = selectedGenre == genre,
                onClick = { onGenreClick(genre) },
                label = { Text(genre) }
            )
        }
    }
}

@Composable
fun TastePickerScreen(
    state: TastePickerState,
    onGenreClick: (String) -> Unit,
    onLikeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        bottomBar = {
            TastePickerBottomBar(
                likedCount = state.likedCount,
                required = REQUIRED_LIKES,
                canContinue = state.canContinue,
                onContinueClick = {
                    Log.d("TastePicker", "Continue tapped")
                },
                onSkipClick = {
                    Log.d("TastePicker", "Later tapped")
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            GenreChips(
                genres = state.genres,
                selectedGenre = state.selectedGenre,
                onGenreClick = onGenreClick
            )

            ArtistGrid(
                artists = state.visibleArtists,
                likedIds = state.likedIds,
                onLikeClick = onLikeClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun TastePickerRoute(
    viewModel: TastePickerViewModel =
        androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TastePickerScreen(
        state = state,
        onGenreClick = viewModel::onGenreClick,
        onLikeClick = viewModel::onArtistLikeToggled
    )
}


// -------------------------------------------------
// Task 14 - Bottom bar
// -------------------------------------------------

@Composable
fun TastePickerBottomBar(
    likedCount: Int,
    required: Int,
    canContinue: Boolean,
    onContinueClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress =
        (likedCount.toFloat() / required.toFloat()).coerceIn(0f, 1f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(56.dp)
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize()
                )
                Text("$likedCount/$required")
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = "Pick $required artists you like",
                modifier = Modifier.weight(1f)
            )

            TextButton(onClick = onSkipClick) {
                Text("Later")
            }

            Spacer(Modifier.width(8.dp))

            Button(
                onClick = onContinueClick,
                enabled = canContinue
            ) {
                Text("Continue")
            }
        }
    }
}


// -------------------------------------------------
// Task 15 - Unit tests
// -------------------------------------------------

/*
Create:
app/src/test/java/uz/ttpu/composearchlab/TastePickerViewModelTest.kt

Use JUnit 4:

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TastePickerViewModelTest {

    @Test
    fun toggling_like_adds_then_removes_artist() {
        val vm = TastePickerViewModel()

        vm.onArtistLikeToggled(1)
        assertEquals(setOf(1), vm.state.value.likedIds)

        vm.onArtistLikeToggled(1)
        assertTrue(vm.state.value.likedIds.isEmpty())
    }

    @Test
    fun continue_is_enabled_only_after_three_likes() {
        val vm = TastePickerViewModel()

        vm.onArtistLikeToggled(1)
        vm.onArtistLikeToggled(2)
        assertEquals(false, vm.state.value.canContinue)

        vm.onArtistLikeToggled(3)
        assertEquals(true, vm.state.value.canContinue)
    }

    @Test
    fun selecting_genre_filters_and_tapping_again_clears() {
        val vm = TastePickerViewModel()

        vm.onGenreClick("Rock")
        assertEquals(3, vm.state.value.visibleArtists.size)
        assertTrue(
            vm.state.value.visibleArtists.all { it.genre == "Rock" }
        )

        vm.onGenreClick("Rock")
        assertEquals(12, vm.state.value.visibleArtists.size)
    }

    @Test
    fun likes_survive_changing_the_genre_filter() {
        val vm = TastePickerViewModel()

        vm.onArtistLikeToggled(1)
        vm.onGenreClick("Jazz")

        assertEquals(setOf(1), vm.state.value.likedIds)
    }
}
*/


fun main() {
    println("Laboratory Work 8 - Compose architecture reference")
}