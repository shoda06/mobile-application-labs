/*
Dependency Injection with Hilt - Simple Answers

Short answers and examples for all 30 questions.
Android Studio and Gradle snippets are comments because they belong
in their own project files.
*/


// ==================================================
// Section 1 - DI basics and manual DI
// ==================================================

/*
1. HardCar creates its own PetrolEngine, so a test cannot replace the engine.
   Car receives an Engine, so a test can pass a fake engine and check how Car
   behaves when the engine works or fails.
*/

interface Engine {
    fun start(): Boolean
}

class PetrolEngine : Engine {
    override fun start() = true
}

class HardCar {
    private val engine = PetrolEngine()

    fun drive(): Boolean = engine.start()
}

class Car(private val engine: Engine) {
    fun drive(): Boolean = engine.start()
}

class FakeEngine(private val works: Boolean) : Engine {
    override fun start() = works
}

/*
Example tests:

assertTrue(HardCar().drive())
assertFalse(Car(FakeEngine(works = false)).drive())

HardCar can only be tested with its real PetrolEngine.
Car can be tested with any Engine implementation.


2. How each object is obtained:

a) Room.databaseBuilder(...) inside a class: CONSTRUCT.
   The class builds the database itself.

b) ApiInstance.service: GRAB.
   The class reaches out to a global object to get the service.

c) Repo(private val api: Api): SUPPLIED.
   The caller provides the dependency.

d) LocalContext.current: GRAB from Compose's current environment.

e) by viewModels() with a factory: SUPPLIED through the factory.
   The framework asks the factory to create the ViewModel.

f) @Inject lateinit var logger: Logger: SUPPLIED by Hilt field injection.


3. Manual DI means creating and connecting dependencies in one place.
*/

/*
class AppContainer(context: Context) {
    val okHttpClient = OkHttpClient.Builder().build()

    val retrofit = Retrofit.Builder()
        .baseUrl("https://api.example.com/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val database = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "notes.db"
    ).build()

    val repository = NoteRepositoryImpl(
        retrofit.create(Api::class.java),
        database.noteDao()
    )
}

class App : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}
*/

/*
The container should create the database, OkHttpClient, Retrofit and repository
once per app process. Screens and ViewModels should be created as needed.


4. On branch manual-di, pass the DAO/repository through constructors instead
   of calling ApiInstance or DatabaseProvider from many files.
   Record the actual file and line counts after your changes; they depend on
   the project, so there is no single correct number.


5. Example dependency graph (arrows mean "needs"):

   Screen -> ViewModel -> Repository -> DAO
                              |
                              +-> API -> OkHttpClient
   Database -> Context

   Common manual-DI problems:
   - Repeating ViewModel factories.
   - Deciding object lifetimes by hand.
   - Passing dependencies through many constructors.
   - Keeping a large AppContainer organized.

   Hilt generates much of the wiring and ViewModel factories.
   You still decide bindings, scopes, modules and component placement.
*/


// ==================================================
// Section 2 - Hilt setup and injection
// ==================================================

/*
6. Version catalog example (shortened):

[versions]
hilt = "2.57.1"

[plugins]
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }

[libraries]
hilt-android = { module = "com.google.dagger:hilt-android", version.ref = "hilt" }
hilt-compiler = { module = "com.google.dagger:hilt-compiler", version.ref = "hilt" }

Root plugins:
plugins {
    alias(libs.plugins.hilt) apply false
}

App plugins and dependencies (KSP example):
plugins {
    alias(libs.plugins.hilt)
    id("com.google.devtools.ksp")
}

dependencies {
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}

If the plugin is present but the compiler is missing, Hilt-generated classes
are not created and generated-component references fail.
If the compiler is present but the plugin is missing, Gradle cannot set up
Hilt's build tasks correctly.


7. Application setup:
*/

/*
@HiltAndroidApp
class App : Application()

Manifest:
<application android:name=".App" ... />

Hilt generates a Hilt_App base class and the application component.
If android:name is missing, Android starts a different Application class and
Hilt is not initialized. If @HiltAndroidApp is missing, Hilt's generated
application component is unavailable.
*/

/*
8. Activity field injection:
*/

/*
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var logger: Logger
}

class Logger @Inject constructor()
*/

/*
An injected field must not be private because generated code has to assign it.
Without @AndroidEntryPoint, injection does not happen and reading logger
throws UninitializedPropertyAccessException.

Android creates Activities and other framework classes, so we cannot add
constructor parameters to their normal creation process. For our own classes,
constructor injection is preferred because dependencies are clear and required.


9. Constructor injection order:
*/

/*
class C @Inject constructor() {
    init { println("created C") }
}

class B @Inject constructor(val c: C) {
    init { println("created B") }
}

class A @Inject constructor(val b: B) {
    init { println("created A") }
}

The order is C, B, A because A needs B and B needs C first.
Without a scope, two injections of A are normally two different instances.
Add a scope such as @ActivityScoped if the same component should share it.
*/

/*
10. Reading Dagger errors:

- Find the type after "cannot be provided" or "missing binding".
- Find the injection request, often marked with [Dagger/MissingBinding].
- Read the arrow path to see which dependency leads to the missing type.

Missing binding:
- Dagger does not know how to create an interface or third-party type.
- Add @Binds for an interface implementation or @Provides for a type you
  cannot annotate.

Dependency cycle:
- A depends on B, and B eventually depends on A.
- Redesign the dependency graph or introduce an interface/callback to break it.
*/


// ==================================================
// Section 3 - Modules, bindings and qualifiers
// ==================================================

/*
11. Bind an interface to its implementation:
*/

/*
interface Logger {
    fun log(message: String)
}

class LogcatLogger @Inject constructor() : Logger {
    override fun log(message: String) {
        Log.d("App", message)
    }
}

class FileLogger @Inject constructor() : Logger {
    override fun log(message: String) {
        // Write to a file.
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class LoggingModule {
    @Binds
    abstract fun bindLogger(impl: LogcatLogger): Logger
}

Switch to FileLogger by changing only the @Binds parameter type.
*/

/*
12. Provide third-party classes:
*/

/*
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideClient(): OkHttpClient =
        OkHttpClient.Builder().build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://api.example.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideApi(retrofit: Retrofit): GitHubService =
        retrofit.create(GitHubService::class.java)
}

Singleton makes one instance in the SingletonComponent.
*/

/*
13. Room database:
*/

/*
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "notes.db"
        ).build()

    @Provides
    fun provideNoteDao(database: AppDatabase): NoteDao =
        database.noteDao()
}

Without @ApplicationContext, a plain Context is ambiguous:
it might mean the Application context or an Activity context.
*/

/*
14. Qualifiers distinguish two objects of the same type.

@Named("api") OkHttpClient: 10 second timeout.
@Named("download") OkHttpClient: 60 second timeout.

Custom qualifiers:
*/

/*
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DownloadClient

@Provides
@ApiClient
fun apiClient(): OkHttpClient =
    OkHttpClient.Builder()
        .callTimeout(10, TimeUnit.SECONDS)
        .build()

@Provides
@DownloadClient
fun downloadClient(): OkHttpClient =
    OkHttpClient.Builder()
        .callTimeout(60, TimeUnit.SECONDS)
        .build()
*/

/*
If you forget the qualifier at an injection site, Hilt reports a missing or
ambiguous binding.

Custom qualifiers are safer than string names because:
- the compiler checks the annotation spelling;
- they are easier to refactor and understand in code.
*/

/*
15. Qualify settings and dispatchers:
*/

/*
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BaseUrl

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @BaseUrl
    fun baseUrl(): String = "https://api.example.com/"

    @Provides
    @IoDispatcher
    fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO
}

class Repository @Inject constructor(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    suspend fun load() = withContext(ioDispatcher) {
        // Do I/O work.
    }
}

In a JVM test, pass StandardTestDispatcher directly.
No Hilt or Android class is needed to test Repository.
*/


// ==================================================
// Section 4 - Components and scopes
// ==================================================

/*
16. Scope predictions:

No scope:
- New instance each time it is requested.
- Not shared between activities or ViewModels.

@Singleton:
- One instance for the whole app process.
- Shared by activities and ViewModels.

@ActivityRetainedScoped:
- One instance across an Activity's configuration changes.
- Cleared when the Activity finishes for real.

@ViewModelScoped:
- One instance inside one Hilt ViewModelComponent.
- Shared within that ViewModel's dependency graph only.
- Different ViewModels get different instances.

After rotation:
- Singleton remains the same.
- ActivityRetained remains the same.
- ViewModelScoped remains for the retained ViewModel.
- Unscoped instances may be recreated.
*/

/*
17. Simplified Hilt component tree:

SingletonComponent
└── ActivityRetainedComponent
    ├── ViewModelComponent
    └── ActivityComponent
        └── FragmentComponent

Parent bindings can be used by child components.
Child-scoped objects cannot be used by parents.

@Singleton needing @ActivityScoped: illegal.
The singleton could outlive the Activity and keep it in memory.

@ActivityScoped needing @Singleton: legal.
The Activity component can use its parent singleton.

@ViewModelScoped injected directly into an Activity: illegal.
The Activity is not inside that ViewModelComponent.

Configuration changes:
- ActivityRetained and ViewModel survive.
- Activity and Fragment instances are recreated.
*/

/*
18. Scope errors prevent lifetime leaks:

A singleton cannot keep an activity-scoped object because the singleton lives
longer and could retain the old Activity after rotation.

A singleton cannot keep @ActivityContext for the same reason. Use
@ApplicationContext for application-wide dependencies.
*/

/*
19. Multi-module Hilt:

:app depends on :feature-notes and :data.
:feature-notes contains the screen and ViewModel.
:data contains database, repository implementations and DatabaseModule.
:app contains @HiltAndroidApp.

If :app no longer depends on :data, the data classes and Hilt module are not
on the app compile classpath. Hilt cannot see their bindings, so the build
reports missing bindings or unresolved references.
*/

/*
20. Scope choices:

UserSession:
- Usually @Singleton for one app process/session.
- Clear or replace it when the user logs out.

NoteListState:
- @ViewModelScoped or no scope, depending on who shares it.
- It should not live across unrelated screens.

HttpClient:
- @Singleton; expensive to build and designed to be shared.

DateFormatter:
- No scope if cheap and stateless, or singleton if immutable/thread-safe.

AuthToken:
- Do not blindly make it a singleton value.
- It changes at login/logout; use a session/token provider that can update.

Singleton is wrong for short-lived, user-specific or mutable objects.
"Make it a singleton" is not a design decision because lifetime and shared
mutable state affect correctness and memory.
*/


// ==================================================
// Section 5 - Hilt with Android
// ==================================================

/*
21. Notes app migration:

- Create @HiltAndroidApp Application.
- Add NetworkModule and DatabaseModule.
- Bind NoteRepository to RoomNoteRepository with @Binds.
- Annotate ViewModels with @HiltViewModel and @Inject constructor.
- Use hiltViewModel() in Compose.
- Delete AppContainer, manual ViewModel factories, ApiInstance and
  DatabaseProvider.

Record actual line counts on manual-di and hilt branches; numbers depend on
the app. Hilt removes wiring boilerplate, but module and scope decisions remain.
*/

/*
22. SavedStateHandle:
*/

/*
@HiltViewModel
class NoteDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: NoteRepository
) : ViewModel() {
    val noteId: Long = checkNotNull(savedStateHandle["noteId"])
}

Route: "note/{noteId}"

JVM test:
val handle = SavedStateHandle(mapOf("noteId" to 7L))
val vm = NoteDetailViewModel(handle, fakeRepository)
assertEquals(7L, vm.noteId)
*/

/*
23. Bind real and fake repositories:

interface NoteRepository
class RoomNoteRepository @Inject constructor(...) : NoteRepository
class FakeNoteRepository @Inject constructor(...) : NoteRepository

Bind RoomNoteRepository with @Binds in the production module.
Use a debug build variant or test module to bind FakeNoteRepository.
Take screenshots of both modes.
*/

/*
24. BroadcastReceiver:
*/

/*
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {
    @Inject lateinit var logger: Logger

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        logger.log("Boot event received")
    }
}

Hilt injection for a receiver is completed as onReceive runs.
Call super first as the worksheet requires so the Hilt-generated receiver
setup happens before using injected fields.
*/

/*
25. Shared draft ViewModel:

Create a nested navigation graph called "edit" with EditTitle and EditBody.
Use the graph's back stack entry as the ViewModel owner:

val parentEntry = navController.getBackStackEntry("edit")
val draftViewModel: DraftViewModel = hiltViewModel(parentEntry)

Both screens then share one DraftViewModel.
Leaving the graph clears its back stack entry and ViewModel.
*/


// ==================================================
// Section 6 - Testing and capstone
// ==================================================

/*
26. Hilt testing:

@TestInstallIn replaces a production module for tests:

@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [NetworkModule::class]
)

@HiltAndroidTest marks a test that uses Hilt.
HiltAndroidRule starts and manages Hilt for the test.
HiltTestRunner creates HiltTestApplication so Android tests use Hilt's
generated test application.

A plain JVM unit test for a constructor-injected class needs none of these.
Just create the class with a fake dependency.
*/

/*
27. Unit tests without Hilt:

Test repositories and ViewModels by calling their constructors with fakes.
These tests run on the JVM with ./gradlew test and no emulator.

Good candidates:
- Repository
- Notes ViewModel
- Search ViewModel
- Use cases
*/

/*
28. Instrumented Hilt setup needs all three:

1. hilt-android-testing plus hilt-compiler for androidTest.
2. Custom test runner returning HiltTestApplication.
3. @HiltAndroidTest and HiltAndroidRule, followed by hiltRule.inject().

Remove the runner: test app is not Hilt-enabled.
Remove the rule: Hilt components are not set up for the test.
Remove inject(): @Inject fields remain uninitialized.
*/

/*
29. In-memory database for UI tests:

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DatabaseModule::class]
)
object TestDatabaseModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).build()
}

Compose test:
onNodeWithText("Add note").performClick()
onNodeWithText("New note").assertExists()

An in-memory database starts empty, so every test run starts with clean data.
*/

/*
30. Capstone checklist:

- Network, database, dispatcher and repository Hilt modules.
- Qualifiers for different clients/settings.
- @HiltViewModel and SavedStateHandle.
- MockWebServer with a replaced network module.
- Replaced in-memory database module for UI tests.
- At least ten JVM and instrumented tests.
- README with component tree and dependency arrows.
- Commit history that shows the work in clear steps.

Suggested grading:
- DI design and scopes: 25
- Modules and qualifiers: 15
- Tests: 25
- Android integration: 20
- README and commits: 15
*/


fun main() {
    val car = Car(FakeEngine(works = true))
    println("Car can drive: ${car.drive()}")
}
