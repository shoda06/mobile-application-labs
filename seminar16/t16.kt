
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


// ==================================================
// Section 1 - Entities, DAOs and Database
// ==================================================

/*
1. Room has three main building blocks:

Entity:
- Represents one table.
- Example: @Entity(tableName = "notes") data class Note(...)

DAO:
- Defines database operations such as insert, update, delete and queries.
- DAO methods are usually suspend functions or Flow/LiveData functions.

Database:
- Extends RoomDatabase.
- Lists entities and DAOs.
- Provides one database instance for the app.

Room checks SQL, entity mappings, return types and relationships during
compilation. Raw SQLite usually discovers these problems only while the app
runs.

A compile-time typo means Room sees a query that refers to a missing column
or DAO and cannot generate the implementation. Android Studio shows the
problem during build instead of crashing the app later.


2. Room dependencies:

plugins {
    id("com.google.devtools.ksp")
}

dependencies {
    implementation("androidx.room:room-runtime:<version>")
    implementation("androidx.room:room-ktx:<version>")
    ksp("androidx.room:room-compiler:<version>")
}

Room generates NoteDao_Impl and AppDatabase_Impl from annotations.
For example, an insert implementation creates a SQLite insert statement and
returns the inserted row id.

KSP is faster and works with Kotlin analysis. KAPT is a Java annotation
processing compatibility layer. Use KSP for a new Kotlin project.


3. Example entity:
*/

/*
@Entity(
    tableName = "note",
    indices = [Index(value = ["created_at"])]
)
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val body: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    val pinned: Boolean,
    @Ignore
    val isSelected: Boolean = false
)
*/

/*
Database Inspector shows created_at and pinned columns.
It does not show isSelected because @Ignore removes it from the table.
The created_at index appears in the database schema.


4. DAO return values:

insert(note): Long
- New row id.
- For a duplicate primary key, Room throws an exception with the default
  conflict strategy Abort.

insertAll(notes): List<Long>
- Row ids.

update(note): Int
- Number of changed rows.
- A row that does not exist returns 0.

delete(note): Int
- Number of deleted rows.
- A row that does not exist returns 0.

deleteById(id): Int
- Delete count from a custom @Query.
*/

/*
@Dao
interface NoteDao {
    @Insert
    suspend fun insert(note: Note): Long

    @Insert
    suspend fun insertAll(notes: List<Note>): List<Long>

    @Update
    suspend fun update(note: Note): Int

    @Delete
    suspend fun delete(note: Note): Int

    @Query("DELETE FROM note WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
*/

/*
5. Common Room build errors:

- Missing column:
  Room points to the @Query and column name. Correct the SQL or entity.

- Type that Room cannot map:
  Change the DAO return type to an entity/primitive supported by Room or use
  a data class/POJO with matching @ColumnInfo names.

- Unsupported field type:
  Add a @TypeConverter and register it with @TypeConverters.
  For example, UUID needs UUID ↔ String or UUID ↔ ByteArray conversion.
*/


// ==================================================
// Section 2 - Queries, Threads and Converters
// ==================================================

/*
6. Search queries:
*/

/*
@Dao
interface NoteDao {
    @Query("SELECT * FROM note ORDER BY created_at DESC")
    fun observeAll(): Flow<List<Note>>

    @Query("SELECT * FROM note WHERE id = :id")
    suspend fun getById(id: Long): Note?

    @Query("SELECT * FROM note WHERE title LIKE '%' || :query || '%'")
    fun search(query: String): Flow<List<Note>>

    @Query("SELECT COUNT(*) FROM note")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM note WHERE created_at > :timestamp")
    suspend fun createdAfter(timestamp: Long): List<Note>
}
*/

/*
SQLite LIKE behavior depends on the configured collation.
ASCII Latin text is usually case-insensitive in SQLite LIKE.
Cyrillic text is often case-sensitive.

For consistent behavior, normalize text to lower case before saving and
querying. Another option is a custom collation and explicit lower-case fields.


7. Thread rules:

suspend fun getAll(): List<Note>
- Room runs database work in a background/DAO-dispatched context.
- Can be called from main thread in a coroutine.
- Calling it outside a coroutine is not possible.

fun observeAll(): Flow<List<Note>>
- No suspend needed because Flow emits asynchronously.
- Safe to collect from main thread.
- Room runs work in its database executor.

fun getAllBlocking(): List<Note>
- Runs synchronously on the calling thread.
- Never call it from main thread.
- It throws IllegalStateException unless allowMainThreadQueries is enabled.

fun count(): LiveData<Int>
- No suspend.
- Safe to observe on main thread.
- Room updates it after database invalidation.

Room can notify Flow/LiveData because it registers invalidation observers on
the tables read by the query.


8. The allowMainThreadQueries option

Never call getAllBlocking() directly from onClick.
It throws IllegalStateException: Cannot access database on the main thread.

allowMainThreadQueries() is useful only for debugging or a throwaway prototype.
It can freeze the UI and is never safe for production.

ViewModel rule:
*/

/*
viewModelScope.launch {
    val notes = noteDao.getAll()
}
*/

/*
9. Type converters:
*/

/*
@ProvidedTypeConverter
class Converters {
    private val json = Json

    @TypeConverter
    fun instantToLong(value: Instant?): Long? =
        value?.toEpochMilli()

    @TypeConverter
    fun longToInstant(value: Long?): Instant? =
        value?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun tagsToJson(value: List<String>): String =
        json.encodeToString(value)

    @TypeConverter
    fun jsonToTags(value: String): List<String> =
        json.decodeFromString(value)

    @TypeConverter
    fun priorityToString(value: Priority): String =
        value.name

    @TypeConverter
    fun stringToPriority(value: String): Priority =
        Priority.valueOf(value)
}
*/

/*
Room JSON round trips handle:
- empty list -> "[]"
- comma tag -> JSON quotes it safely
- quote tag -> JSON escapes it safely
- null Instant -> null

Store enum names instead of ordinal numbers. Renaming or reordering enum values
does not silently change a stored ordinal-based value.

@Database(
    entities = [Note::class],
    version = 1
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase()


10. Embedded objects

Address and workAddress need different column prefixes.

Copy the build error, then:
*/

/*
data class Address(
    val street: String,
    val city: String
)

@Entity(tableName = "contact")
data class Contact(
    @PrimaryKey val id: Long,
    @Embedded(prefix = "address_")
    val address: Address,
    @Embedded(prefix = "work_")
    val workAddress: Address
)
*/

/*
Columns include address_street, address_city, work_street and work_city.

Use @Embedded for a small value owned by the entity, such as an address.
Use a separate table when the value is shared, has its own lifecycle, or may
contain many child rows.
*/


// ==================================================
// Section 3 - ViewModel and Compose
// ==================================================

/*
11. ViewModel factory
*/

/*
class NoteViewModel(private val dao: NoteDao) : ViewModel()

val viewModel: NoteViewModel = viewModel(
    factory = viewModelFactory {
        initializer {
            NoteViewModel(database.noteDao())
        }
    }
)
*/

/*
A ViewModel created by hand inside a composable is new when the composable is
recreated. It logs a different hashCode after rotation.

A factory-provided ViewModel survives configuration changes and has the same
hashCode during recreation.


12. ViewModel validation

Rules:
- trim title
- reject empty title
- maximum length 100

Use a fake NoteDao or repository when testing. Keep DAO-independent ViewModel
tests in src/test.
*/

fun validateTitle(input: String): String? {
    val title = input.trim()

    return when {
        title.isEmpty() -> null
        title.length > 100 -> null
        else -> title
    }
}

/*
runTest for one ViewModel:
*/

/*
val vm = NoteViewModel(fakeRepository)
vm.add("   ")
assertTrue(fakeRepository.notes.value.isEmpty())

vm.add("  Salom  ")
assertEquals("Salom", fakeRepository.notes.value.single().title)

vm.add("A".repeat(101))
assertEquals(1, fakeRepository.notes.value.size)
*/

/*
13. stateIn

SharingStarted.WhileSubscribed(5000):
- starts the Flow only while the screen is subscribed
- waits 5 seconds after the final subscriber leaves before stopping
- the delay preserves the state during brief configuration changes
- after backgrounding for 5 seconds, collection stops

SharingStarted.Eagerly:
- starts immediately
- stays active for the whole ViewModel life
- uses more work in background

collectAsState():
- observes Compose state
- does not know lifecycle
- may collect while paused

collectAsStateWithLifecycle():
- collects only in at least STARTED lifecycle
- stops in background
- restarts when the screen becomes visible


14. Search debounce
*/

/*
searchText
    .debounce(300)
    .flatMapLatest { query ->
        if (query.isBlank()) dao.observeAll()
        else dao.search(query)
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

Without debounce, every character can run a query.
With debounce, typing quickly usually runs only one query after the 300 ms
pause.

RoomDatabase.Builder.setQueryCallback logs SQL and arguments. Room emits real
SQL only for queries that actually execute.


15. Sorting

Map the UI model, not the Room entity:
*/

/*
sealed interface SortOrder {
    data object Date : SortOrder
    data object Title : SortOrder
    data object Pinned : SortOrder
}

data class NoteUi(
    val id: Long,
    val title: String,
    val preview: String,
    val dateText: String
)
*/

/*
val state = combine(dao.observeAll(), sortOrder) { notes, order ->
    val sorted = when (order) {
        SortOrder.Date -> notes.sortedByDescending { it.createdAt }
        SortOrder.Title -> notes.sortedWith(
            compareBy<Note> { it.title }
                .thenByDescending { it.createdAt }
        )
        SortOrder.Pinned -> notes.sortedWith(
            compareByDescending<Note> { it.pinned }
                .thenByDescending { it.createdAt }
        )
    }

    sorted.map { note ->
        NoteUi(
            id = note.id,
            title = note.title,
            preview = note.body.take(80),
            dateText = note.createdAt.toString()
        )
    }
}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
*/


// ==================================================
// Section 4 - Relations and Constraints
// ==================================================

/*
16. Notebook relation:
*/

/*
@Entity
data class Notebook(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Notebook::class,
            parentColumns = ["id"],
            childColumns = ["notebookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("notebookId")]
)
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val notebookId: Long,
    val title: String
)

data class NotebookWithNotes(
    @Embedded val notebook: Notebook,
    @Relation(
        parentColumn = "id",
        entityColumn = "notebookId"
    )
    val notes: List<Note>
)
*/

/*
@Transaction
@Query("SELECT * FROM Notebook")
fun observeNotebookWithNotes(): Flow<List<NotebookWithNotes>>

@Transaction keeps both SQL reads consistent and is required for Room relation
loading, which reads the parent and child lists together.


17. Foreign-key actions

CASCADE:
- Deleting the parent deletes its children.

RESTRICT:
- Parent deletion fails immediately if children exist.

SET_NULL:
- Child foreign-key column becomes null.
- The child column must be nullable.

NO_ACTION:
- Deletion is normally rejected if SQLite foreign keys find children.
- It depends on constraint timing and is close to RESTRICT in simple cases.

Room enables SQLite foreign-key enforcement.

An index warning means the child foreign-key column may require a separate
index. Without it, Room operations and deletes can scan many child rows.


19. REPLACE vs Upsert

@Insert(onConflict = OnConflictStrategy.REPLACE) deletes the old row and
inserts a new one.

If the old notebook is replaced with the same primary key, cascading deletion
can delete all existing notes.

@Upsert updates the matching existing row instead of first deleting it.
It preserves child rows and related data.


20. Many-to-many
*/

/*
@Entity
data class Tag(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(
    primaryKeys = ["noteId", "tagId"],
    indices = [Index("tagId")]
)
data class NoteTagCrossRef(
    val noteId: Long,
    val tagId: Long
)

data class NoteWithTags(
    @Embedded val note: Note,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(NoteTagCrossRef::class)
    )
    val tags: List<Tag>
)

data class TagWithNotes(
    @Embedded val tag: Tag,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NoteTagCrossRef::class,
            parentColumn = "tagId",
            entityColumn = "noteId"
        )
    )
    val notes: List<Note>
)
*/


// ==================================================
// Section 5 - Indexes and Migrations
// ==================================================

/*
21. Without an index, EXPLAIN QUERY PLAN can show:
SCAN note

After adding Index("created_at"), it can show:
SEARCH note USING INDEX index_note_created_at (...)

Indexes usually help a WHERE, JOIN or ORDER BY that is selective.
They do not make every query faster and increase insert/update cost.


22. Room migration basics

Room compares:
- the database version
- the identity hash from the entity schema
- installed schema history

If they do not match, Room needs a migration or destructive fallback.

exportSchema = true writes JSON schema files.
Those files let Room and MigrationTestHelper verify migrations.

Options:
- Migration(1, 2): manually write SQL
- AutoMigration(from = 1, to = 2): let Room generate known changes
- fallbackToDestructiveMigration(): delete and recreate the database

Destructive fallback is acceptable only in debug builds.
It loses all user data and must never be used silently in production.


23. Schema export

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

@Database(
    entities = [Note::class],
    version = 2,
    exportSchema = true
)

Commit schemas/1.json and schemas/2.json.
Diff them to see added/removed/changed columns, indices and identities.


24. Migration 1 to 2

val MIGRATION_1_2 = Migration(1, 2) { database ->
    database.execSQL(
        "ALTER TABLE note " +
            "ADD COLUMN priority TEXT NOT NULL DEFAULT 'NORMAL'"
    )
}

MigrationTestHelper:
*/

/*
val db = migrationTestHelper.createDatabase("notes", 1)
db.execSQL(
    "INSERT INTO note(id, title, body, created_at, pinned) " +
        "VALUES(1, 'Saved', 'Text', 1000, 0)"
)
db.close()

val migrated = migrationTestHelper.runMigrationsAndValidate(
    "notes",
    2,
    true,
    MIGRATION_1_2
)

val cursor = migrated.query(
    "SELECT priority FROM note WHERE id = 1"
)
assertTrue(cursor.moveToFirst())
assertEquals("NORMAL", cursor.getString(0))
*/

/*
Breaking the SQL or table name makes the migration test fail.
Fix it and rerun migration validation.


25. Rename and table rebuild

@RenameColumn(
    tableName = "note",
    fromColumnName = "body",
    toColumnName = "content"
)
class RenameNoteBodyToContent

@Database(
    entities = [Note::class],
    version = 3,
    autoMigrations = [
        AutoMigration(
            from = 2,
            to = 3,
            spec = RenameNoteBodyToContent::class
        )
    ]
)

Removing a column usually requires a manual table rebuild:
1. Create a new table with the correct schema.
2. Copy required columns.
3. Drop the old table.
4. Rename the new table.

Ship without a migration: version 2 data is rejected or the app crashes.
Debug fallback: database is recreated and old data is deleted.
Only use fallback in debug builds.
*/


// ==================================================
// Section 6 - Testing and Offline-first
// ==================================================

/*
26. In-memory DAO test setup

@Before
fun createDatabase() {
    database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    dao = database.noteDao()
}

@After
fun closeDatabase() {
    database.close()
}

At least test:
- insert and read
- update
- delete
- date ordering
- search
- @Upsert

allowMainThreadQueries is acceptable inside an instrumented test.


27. Turbine Flow tests

dao.observeAll().test {
    assertEquals(emptyList<Note>(), awaitItem())

    dao.insert(Note(title = "Saved", body = "Body"))
    assertEquals(1, awaitItem().size)

    dao.update(updatedNote)
    assertEquals("Updated", awaitItem().single().title)

    cancelAndConsumeRemainingEvents()
}

Writing another table should not emit because Room invalidates by table.
Use expectNoEvents() after updating an unrelated table.

A plain custom Flow would need manual invalidation. It would not automatically
know which table changed.


28. JVM ViewModel testing

@Before
fun setupMain() {
    Dispatchers.setMain(StandardTestDispatcher())
}

@After
fun resetMain() {
    Dispatchers.resetMain()
}

Test loading, add, delete and validation using a fake repository.
No Android emulator is needed.
Run:

./gradlew test


29. Offline-first GitHub cache

Entities:
- Cache Room UserEntity
- Retrofit fetches API users
- Repository reads Room as Flow
- refresh() fetches remote, verifies success, replaces local table

Pseudocode:
*/

/*
class UserRepository(
    private val dao: UserDao,
    private val service: GitHubService
) {
    val users: Flow<List<UserEntity>> =
        dao.observeUsers()

    suspend fun refresh() {
        val users = service.users(perPage = 5)

        database.withTransaction {
            dao.clearUsers()
            dao.insertAll(users.map { it.toEntity() })
        }
    }
}

/*
With a MockWebServer:
- first launch fetch succeeds and stores 5 users
- network down: Room Flow still returns cached users
- 404: refresh throws HttpException
- cache stays unchanged because the transaction is not entered or is rolled
  back


30. Final Notes app requirements

The final app should include:
- Notebook and Note entities
- Foreign key with cascade
- Search with debounce
- Date/title/pinned sorting
- Tags and many-to-many relation
- Exported Room schemas
- Migrations 1 -> 2 and 2 -> 3 with tests
- Instrumented DAO tests
- Turbine Flow tests
- JVM ViewModel tests
- README with ER diagram and commit history

Suggested score areas:
- 20 schema and relations
- 20 queries and Flow
- 20 migrations
- 25 UI and architecture
- 15 README and commits
*/
