/*
// ==================================================
// 1. Gradle dependencies
// ==================================================

/*
app/build.gradle.kts:

dependencies {
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.10.0")
}

AndroidManifest.xml:

<uses-permission android:name="android.permission.INTERNET" />

AGP 8:
android {
    buildFeatures {
        buildConfig = true
    }
}
*/


// ==================================================
// 2. User model
// ==================================================

/*
Create: data/model/User.kt

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int,
    val login: String,

    @SerializedName("avatar_url")
    val avatarUrl: String?,

    @SerializedName("html_url")
    val ignoredHtmlUrl: String? = null
)

HTML URL and type are not included in the data class.
Gson simply ignores JSON fields that do not have matching properties.

If the property is misspelled, for example avatarUrll,
Gson will not find avatar_url and avatarUrl becomes null.
That does not usually crash the app.
*/


// ==================================================
// 3. Retrofit service
// ==================================================

/*
Create: data/remote/GitHubService.kt

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GitHubService {
    @GET("users")
    suspend fun users(
        @Query("per_page") perPage: Int
    ): List<User>

    @GET("users/{login}")
    suspend fun user(
        @Path("login") login: String
    ): User
}

The @Query value is added to the URL:
GET https://api.github.com/users?per_page=5

The @Path value replaces {login}:
GET https://api.github.com/users/octocat
*/


// ==================================================
// 4. Retrofit builder and API singleton
// ==================================================

/*
Create: data/remote/ApiInstance.kt

object ApiInstance {
    private val loggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

    private val client =
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    fun <T> createService(service: Class<T>): T =
        retrofit.create(service)
}

There must be one Retrofit.Builder result in the project.
The trailing slash after ...github.com/ is required.

Wrong:
baseUrl("https://api.github.com")

Correct:
baseUrl("https://api.github.com/")
*/


// ==================================================
// 5. Sealed UI and API results
// ==================================================

sealed interface GitHubUiState {
    data object Loading : GitHubUiState
    data class Success(val users: List<User>) : GitHubUiState
    data class Error(val message: String) : GitHubUiState
}

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class NetworkError(val message: String) : ApiResult<Nothing>
    data class HttpError(val code: Int) : ApiResult<Nothing>
    data class UnknownError(val message: String) : ApiResult<Nothing>
}

suspend fun <T> safeApiCall(
    block: suspend () -> T
): ApiResult<T> =
    try {
        ApiResult.Success(block())
    } catch (exception: java.io.IOException) {
        ApiResult.NetworkError(exception.message ?: "No network")
    } catch (exception: retrofit2.HttpException) {
        ApiResult.HttpError(exception.code())
    } catch (exception: Exception) {
        ApiResult.UnknownError(exception.message ?: "Unknown error")
    }

/*
Catch HTTP exceptions before generic Exception because
retrofit2.HttpException is a separate Retrofit exception.

Do not catch CancellationException as a network error.
In a real app, rethrow CancellationException.
*/


// ==================================================
// 6. ViewModel
// ==================================================

/*
Create: ui/users/UserViewModel.kt

class GitHubViewModel : ViewModel() {
    private val service =
        ApiInstance.createService(GitHubService::class.java)

    private val _uiState =
        MutableStateFlow<GitHubUiState>(GitHubUiState.Loading)
    val uiState: StateFlow<GitHubUiState> = _uiState.asStateFlow()

    private var selectedUser: MutableStateFlow<User?> =
        MutableStateFlow(null)

    private var retryCount = 0

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = GitHubUiState.Loading

            when (val result = safeApiCall {
                service.users(perPage = 5)
            }) {
                is ApiResult.Success -> {
                    retryCount = 0
                    _uiState.value =
                        GitHubUiState.Success(result.data)
                }

                is ApiResult.NetworkError -> {
                    retryCount++
                    _uiState.value =
                        GitHubUiState.Error("No network")
                }

                is ApiResult.HttpError -> {
                    retryCount = 0
                    _uiState.value =
                        GitHubUiState.Error(
                            "Server error: ${result.code}"
                        )
                }

                is ApiResult.UnknownError -> {
                    retryCount = 0
                    _uiState.value =
                        GitHubUiState.Error(result.message)
                }
            }
        }
    }

    fun loadUser(login: String) {
        viewModelScope.launch {
            when (val result = safeApiCall {
                service.user(login)
            }) {
                is ApiResult.Success -> {
                    selectedUser.value = result.data
                }

                is ApiResult.NetworkError -> {
                    _uiState.value =
                        GitHubUiState.Error("No network")
                }

                is ApiResult.HttpError -> {
                    _uiState.value =
                        GitHubUiState.Error(
                            "Server error: ${result.code}"
                        )
                }

                is ApiResult.UnknownError -> {
                    _uiState.value =
                        GitHubUiState.Error(result.message)
                }
            }
        }
    }

    fun canRetry(): Boolean = retryCount < 3
}
*/


// ==================================================
// 7. Compose screen
// ==================================================

/*
Create: ui/users/UserScreen.kt

@Composable
fun UserScreen(
    viewModel: GitHubViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadUsers()
    }

    when (val current = state) {
        GitHubUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is GitHubUiState.Success -> {
            LazyColumn {
                items(
                    items = current.users,
                    key = { it.id }
                ) { user ->
                    TextButton(
                        onClick = {
                            viewModel.loadUser(user.login)
                        }
                    ) {
                        Text(user.login)
                    }
                }
            }
        }

        is GitHubUiState.Error -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(current.message)

                if (viewModel.canRetry()) {
                    Button(onClick = viewModel::loadUsers) {
                        Text("Retry")
                    }
                } else {
                    Button(onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_WIRELESS_SETTINGS)
                        )
                    }) {
                        Text("Open Wi-Fi settings")
                    }
                }
            }
        }
    }
}

The screen only reads StateFlow.
It never calls Retrofit or OkHttp directly.
*/


// ==================================================
// 8. Optional AuthInterceptor
// ==================================================

/*
class AuthInterceptor(private val token: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
            .newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .build()

        return chain.proceed(request)
    }
}

Optional OkHttp configuration:

.addInterceptor(AuthInterceptor("fake-token"))
.addInterceptor(loggingInterceptor)

Avoid adding a real token to GitHub.
Never commit secrets or personal access tokens.
*/


// ==================================================
// 9. Missing INTERNET experiment
// ==================================================

/*
Remove:
<uses-permission android:name="android.permission.INTERNET" />

The network request throws SecurityException:

java.lang.SecurityException:
Permission denied (missing INTERNET permission?)

Restore the manifest line after recording the result.
Normal Android security is intentionally blocking the socket.
*/


// ==================================================
// 10. Debug 404
// ==================================================

/*
Add a debug button:

Button(onClick = {
    viewModel.loadUser("no-such-login-xyz")
}) {
    Text("Test 404")
}

Retrofit throws HttpException with code 404.
safeApiCall converts it to ApiResult.HttpError(404).
The UI displays:
Server error: 404
*/


// ==================================================
// Request flow explanation
// ==================================================

/*
Call flow:

1. ViewModel calls GitHubService.users().
2. Retrofit uses the @GET, @Query, and return type to build a request.
3. The Gson converter prepares response conversion rules.
4. Retrofit sends the request through OkHttp.
5. OkHttp sends it over the network.
6. GitHub returns JSON.
7. Gson converter turns JSON into List<User>.
8. Retrofit returns a typed result to the suspend function.
9. The ViewModel updates StateFlow.
10. Compose recomposes and shows the list.

This explanation is suitable for README.md.
*/


// ==================================================
// Suggested README sections
// ==================================================

/*
# Movie? GitHub User Reader

## Demo video
<details>
<summary>Happy, failure, retry and recovery path (40 seconds maximum)</summary>

![demo](demo.mp4)
</details>

## Exact demo steps
1. Launch app and show five users.
2. Tap a login and show id and avatarUrl.
3. Enable airplane mode.
4. Retry twice.
5. Tap Open Wi-Fi settings.
6. Enable Wi-Fi.
7. Tap Retry and show recovery.
8. Tap the debug 404 button.

## API call flow

Interface -> Retrofit -> converter -> OkHttp -> server
...

## Android results
- Missing INTERNET: SecurityException
- Missing baseUrl trailing slash: IllegalArgumentException
- 404: ApiResult.HttpError(404)
- No network: ApiResult.NetworkError

Keep the repository private and invite the teacher.
Do not publish real tokens or passwords.
*/
