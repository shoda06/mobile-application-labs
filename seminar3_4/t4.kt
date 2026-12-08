import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass

/*
Jetpack Compose and Material 3 - Practice Answers

This file is written for Android Studio.
The Android, XML, Gradle, and unit-test examples are included as comments
because they belong in an Android project, not a plain Kotlin file.
*/

fun main() {
    println("Jetpack Compose & Material 3 practice answers")
}


// ==================================================
// Part 1 - Material 3 in Compose
// ==================================================

/*
Question 1

a) MaterialTheme receives:
   - colorScheme: the app's named colors, such as primary, surface, and error.
   - typography: text styles for titles, labels, body text, and similar roles.
   - shapes: component corner shapes.

b) Dynamic wallpaper colors exist only on Android 12 and newer, whose SDK
   version is S. The code falls back on API 28 because it cannot call dynamic
   color APIs there. An API 28 emulator gets the static LightColors palette.

c) AppTheme is placed near setContent or another root so every descendant
   inherits the same theme. Repeating it for every screen would create
   unnecessary, potentially conflicting theme boundaries.

d) The Text receives its color through the LocalContentColor and the
   MaterialTheme color scheme. With no explicit color, Compose uses the
   default onSurface-style text color for that context.


Question 2

Four dynamic/dark combinations:
   dynamicColor=true, light theme:
       dynamicLightColorScheme(context)
   dynamicColor=true, dark theme:
       dynamicDarkColorScheme(context)
   dynamicColor=false, light theme:
       LightColors
   dynamicColor=false, dark theme:
       DarkColors

Changing the wallpaper changes dynamic colors on API 31+. Turning dynamic
color off changes the app to the fixed palettes. Wallpaper-derived palette
effects should disappear, while static theme roles remain.

On API 28, the SDK check is false. The app therefore uses DarkColors or
LightColors, depending on the system theme, never a dynamic scheme.


Question 3

lightColorScheme(primary = red) derives containers, onColors, secondary,
tertiary, surface, and other roles automatically. The exact primary
Container, for example, may use a pale derived color rather than the raw red.

Adding explicit secondary and tertiary colors changes the roles associated
with those families and their containers. It does not usually replace
unrelated roles such as surface or error.

The Material Theme Builder creates a full, tested palette for a seed color.
It adds explicit values for every role instead of relying only on Compose's
automatic derivation.


Question 4

Changing medium commonly changes the Card and may also change the FAB,
depending on the Material 3 version. Changing extraSmall changes
OutlinedTextField. Changing small affects components using the small slot,
such as the TextButton in some component implementations. Changing large
affects large containers. Changing extraLarge changes AlertDialog.

Compose Shapes is expected to have these five parameters:
   extraSmall, small, medium, large, extraLarge

The lecture's seven categories also include None and Full.
   - None can be represented by RectangleShape.
   - Full can be represented by CircleShape or RoundedCornerShape(percent = 50).


Question 5

InboxScreen: without padding(padding), the first card can move behind the
TopAppBar or overlap the system toolbar. Restoring the padding keeps content
inside Scaffold's content area.

Confirmation design:
   - Submit: Button - highest emphasis and primary action.
   - Save as draft: FilledTonalButton - important, but less urgent.
   - Cancel: OutlinedButton or TextButton - secondary, reversible action.

If Submit is changed to FilledTonalButton and one other action to Button,
the screen visually promotes the wrong action. The button hierarchy no longer
matches the action that the user should probably choose.


Question 6

a) Color.White and 0xFF6750A4 may have poor contrast or look wrong in dark
   mode. Dynamic color can never affect them because they bypass the theme.

b) Use theme roles and styles:
*/

/*
@Composable
fun CourseCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Text(
            text = "Course title",
            style = MaterialTheme.typography.titleMedium
        )
    }
}
*/

/*
c) Card containers normally use surface or surfaceContainer roles.
   Text should use onSurface, onSurfaceVariant, or onPrimaryContainer,
   depending on the chosen container role.

d) A hard-coded color is reasonable for a brand logo or a status represented
   by a fixed meaning, such as a video game rarity color. It is not reasonable
   for normal text and surface colors.
*/


// ==================================================
// Part 2 - Responsive layout
// ==================================================

/*
Question 7

a)
   360x800 -> Compact width
   411x891 -> Compact width
   600x960 -> Medium width
   700x1000 -> Medium width
   840x1280 -> Expanded width
   915x412 -> Expanded width

b) The landscape phone has Compact height. Width is the main dimension for
   choosing NavigationBar versus NavigationRail or a drawer.

c) The startup calculation is stale after a fold or window resize. The screen
   size object must be read again. calculateWindowSizeClass observes the
   current activity window and recomposes when the width or height class
   changes.


Question 8

Add the window-size dependency to app/build.gradle.kts:
*/

/*
implementation("androidx.compose.material3:material3-window-size-class")
*/

/*
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    setContent {
        AppTheme {
            val windowSizeClass = calculateWindowSizeClass(this)
            Text(
                "${windowSizeClass.widthSizeClass} / " +
                    "${windowSizeClass.heightSizeClass}"
            )
        }
    }
}
*/

/*
Portrait and landscape values must be observed on the actual emulator. Typical
compact phone width becomes medium or expanded in Resizable Tablet/Desktop
presets. Rotating a Tablet preset commonly keeps the width class Medium or
changes to Expanded only if the new width crosses 840 dp.


Question 9

Compact uses NavigationBar at the bottom.
Medium uses NavigationRail at the left.
Expanded uses PermanentNavigationDrawer at the left.

rememberSaveable keeps the selected destination across activity recreation,
such as rotation. remember keeps it only across recompositions, so rotation
usually restores Dest.Home.

Removing the Scaffold padding in the Compact branch allows content to run
under the bottom NavigationBar or near unsafe system areas.


Question 10

Add this rule and unit test:
*/

fun columnsFor(width: WindowWidthSizeClass): Int = when (width) {
    WindowWidthSizeClass.Compact -> 1
    WindowWidthSizeClass.Medium -> 2
    else -> 3
}

/*
// app/src/test/java/uz/ttpu/composelab/ColumnsTest.kt
import org.junit.Assert.assertEquals
import org.junit.Test

class ColumnsTest {
    @Test
    fun compactUsesOneColumn() {
        assertEquals(1, columnsFor(WindowWidthSizeClass.Compact))
    }

    @Test
    fun mediumUsesTwoColumns() {
        assertEquals(2, columnsFor(WindowWidthSizeClass.Medium))
    }

    @Test
    fun expandedUsesThreeColumns() {
        assertEquals(3, columnsFor(WindowWidthSizeClass.Expanded))
    }
}
*/

/*
The Compact preview shows a bottom NavigationBar. The Medium preview shows
a left NavigationRail. The Expanded preview shows a permanent left drawer.

@PreviewScreenSizes may render common phone, foldable, tablet, and desktop
sizes if the installed Compose version supports it.

A preview can pass Expanded directly because it is testing one already-known
layout branch. calculateWindowSizeClass is needed only to discover the real
activity window size at runtime.


Question 11

a) For a landscape video player, height is the limiting dimension because
   a 16:9 video must fit vertically without squeezing or clipping.

b) LocalConfiguration values are raw pixel-based configuration details.
   Using hard-coded thresholds can disagree with size classes and diverge
   across different screens, densities, and split-window states.

c) In Expanded width, use a master-detail layout. Keep a list on the left
   and show the selected item's details on the right. This uses the extra
   horizontal space and lets users inspect details without returning to the list.

d) With only a phone emulator, the Medium, Expanded, and possibly all but
   the Compact branches can remain untested.
*/


// ==================================================
// Part 3 - Declarative UI, state and recomposition
// ==================================================

/*
Question 12

The Views version is imperative because it manually finds views and updates
the text and enabled state. The Compose version describes the UI from count.
*/

/*
@Composable
fun ClickScreen() {
    var count by remember { mutableStateOf(0) }

    Column {
        Button(
            enabled = count < 5,
            onClick = { count++ }
        ) {
            Text("Clicked $count times")
        }

        OutlinedButton(onClick = { count = 0 }) {
            Text("Reset")
        }
    }
}
*/

/*
With Views, Reset would need code that changes count, sets label.text,
and updates button.isEnabled. Compose only needs count = 0; recomposition
updates both pieces of UI.

The Views version can go stale because developers must manually update every
view that depends on count. Compose derives dependent UI from state.


Question 13

After three clicks:
   CounterA shows 3
   CounterB shows 0
   CounterC shows 3

After rotation:
   CounterA shows 0
   CounterB shows 0
   CounterC shows 3

CounterB recreates mutableStateOf(0) on every recomposition, so count always
starts at zero. The IDE warns that state is created inside composition without
remembering it.


Question 14

Before moving the read, clicking increments count. RecompositionDemo is
re-executed and the Button content is re-executed because it reads count.
Header and Footer should not log.

Expected sequence on every click:
   RecompositionDemo
   Button content

If Text("Clicked $count times") is moved directly into Column, the read leaves
the Button content scope. The Button content no longer reads count, while the
Column or RecompositionDemo scope does.

Layout Inspector recomposition counts should agree: only the composables that
read the state should be recomposed.


Question 15

Counter is stateless because it receives count and an event callback.
CounterScreen owns the state.

*/

/*
@Composable
fun Counter(count: Int, onIncrement: () -> Unit) {
    Button(onClick = onIncrement) {
        Text("Clicked $count times")
    }
}

@Composable
fun TotalLabel(count: Int) {
    Text("Total: $count")
}

@Composable
fun CounterScreen() {
    var count by remember { mutableStateOf(0) }

    Column {
        Counter(count = count, onIncrement = { count++ })
        TotalLabel(count = count)

        OutlinedButton(onClick = { count = 0 }) {
            Text("Reset")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CounterPreview() {
    AppTheme {
        Counter(count = 7, onIncrement = {})
    }
}
*/

/*
No code is needed in Counter for Reset. CounterScreen receives and resets
count, and both Counter and TotalLabel update.

A stateful Counter needs a fixed preview value and an empty callback because
its state can otherwise make previews difficult to control. Hoisted state
allows count previews of 0, 7, or 12345.


Question 16

*/

/*
class Product(val id: Int, val name: String)

val sampleProducts = List(8) { Product(it, "Product ${it + 1}") }

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier.padding(8.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(product.name)

            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Outlined.FavoriteBorder
                    },
                    contentDescription = if (isFavorite) {
                        "Remove ${product.name} from favorites"
                    } else {
                        "Add ${product.name} to favorites"
                    }
                )
            }
        }
    }
}

@Composable
fun ProductList() {
    val favorites = remember { mutableStateListOf<Int>() }

    Column {
        Text("Favorites: ${favorites.size}")

        sampleProducts.forEach { product ->
            ProductCard(
                product = product,
                isFavorite = product.id in favorites,
                onToggleFavorite = {
                    if (product.id in favorites) {
                        favorites.remove(product.id)
                    } else {
                        favorites.add(product.id)
                    }
                }
            )
        }
    }
}
*/

/*
Clicking four hearts changes both the heart icons and Favorites count.
Favorite state inside each card cannot provide the parent with a shared
favorite count or a list of selected favorites.


Question 17

1. False. remember is lost when the composition/configuration ends or the
   Activity is recreated. rememberSaveable survives supported recreation.

2. False. Compose re-executes only the composable scopes that read the changed
   state and their required composition scopes.

3. False. by is Kotlin property delegation; mutableStateOf creates observable state.

4. False, not always. The composable can still have remembered internal state.
   Here it is stateless only in the sense that count is passed into it.

5. False. State should be hoisted only to the lowest common owner that needs it.

6. False. The modifier parameter should usually be first in the parameter list
   but after required parameters, with Modifier = Modifier as a default.
*/


// ==================================================
// Part 4 - Putting it together
// ==================================================

/*
Question 18

Fixed-grid implementation:
   Compact -> 1 column
   Medium or Expanded -> 2 columns

An Adaptive grid uses GridCells.Adaptive(minSize = 180.dp), so it calculates
the number of columns from the available width. On Medium and Expanded it
often adds more columns than a fixed 2-column rule.

Use Fixed(columns) when the design has a precise size-class layout and must
keep a controlled number of cards per row.

Use Adaptive(minSize) when cards should retain a stable minimum width and
the remaining width should decide how many fit. Adaptive is better for
foldables and resizable windows.


Question 19

Use Card, surface, onSurface, and onSurfaceVariant theme roles instead of
hard-coded colors. MaterialTheme supplies the background and default text
colors through the chosen theme.

For large fonts, use flexible layouts, wrap text, and set maxLines plus
TextOverflow.Ellipsis where truncation is acceptable.

The heart content description should describe the action users can perform.
"Remove from favorites" is clearer when selected; "Add to favorites" is
clearer when not.

An IconButton should normally meet the Material touch-target size of at least
48 dp. Confirm the exact Layout Inspector size for the running build.


Question 20 - Capstone structure

Recommended implementation:
   - Theme: dynamic AppTheme with static fallback and custom Shapes.
   - State: favorites in one CourseCatalog composable.
   - Navigation: width-class navigation in AdaptiveNavigation.
   - Course grid: fixed or adaptive grid driven by width size class.
   - Favorites: filter courses by favorite IDs.
   - Top bar: show "Favorites: $count".
   - Previews: Compact, Medium, and Expanded.
   - Unit test: test columnsFor for all three width classes.
   - Icons: descriptive contentDescription values.
   - Colors: theme colorScheme and typography roles only.

Minimal state owner:
*/

/*
@Composable
fun CourseCatalog(width: WindowWidthSizeClass) {
    val courses = remember { createSampleCourses() }
    val favoriteIds = remember { mutableStateListOf<Int>() }
    var selectedDestination by rememberSaveable { mutableStateOf(Dest.Courses) }

    AdaptiveNavigation(
        widthSizeClass = width,
        selected = selectedDestination,
        onSelect = { selectedDestination = it }
    ) {
        when (selectedDestination) {
            Dest.Courses -> {
                // Show all courses.
                // Pass favoriteIds.contains(course.id) and an add/remove callback.
            }
            Dest.Favorites -> {
                // Show courses whose IDs are present in favoriteIds.
                // Top bar text: "Favorites: ${favoriteIds.size}"
            }
            Dest.Profile -> {
                // Show profile content.
            }
        }
    }
}
*/

/*
Final verification checklist:
   [ ] Phone uses bottom navigation and the Compact layout.
   [ ] Medium uses NavigationRail.
   [ ] Expanded uses PermanentNavigationDrawer.
   [ ] Light and dark themes read colors from AppTheme.
   [ ] Favorites survive rotation when owned with rememberSaveable.
   [ ] Favorites destination updates immediately.
   [ ] Previews cover Compact, Medium, and Expanded.
   [ ] The columns unit test passes.
   [ ] No normal UI text or surface uses hard-coded Color values.
   [ ] Every icon has an accurate contentDescription.
*/