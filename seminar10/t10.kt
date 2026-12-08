/*
Jetpack Compose Phases - Practice Answers

Simple notes and Android Studio examples for FramePhases.
*/

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas


// ==================================================
// Part 1 - The frame
// ==================================================

/*
Question 1

The three phases run in this order:

1. Composition - decides what UI should exist.
   Output: a composition or UI tree.

2. Layout - measures and places the UI.
   Output: the size and position of every element.

3. Drawing - paints the result on screen.
   Output: the visible pixels.

Layout has two steps:
1. Measure
2. Place

LazyColumn is a notable exception. It cannot compose every child before layout,
because layout tells it which children fit on screen. It then composes only the
visible items and reuses them as the user scrolls.

Compose is fast because it skips parts of the UI that do not depend on changed
state. It only reruns affected restart scopes and phases.


Question 2

Measure and place order:
1. Measure Row
2. Measure Image
3. Place Image at (0, 0)
4. Measure Column
5. Measure Text A
6. Place Text A at (0, 0) in the Column
7. Measure Text B
8. Place Text B at (0, 20) in the Column
9. Column size becomes 100 x 40
10. Place Column at (48, 0) in the Row
11. Row size becomes 148 x 48

Relative positions:
- Row: (0, 0)
- Image: (0, 0)
- Column: (48, 0)
- Text A: (48, 0)
- Text B: (48, 20)

Each node is normally visited once per pass. Measuring every node twice at
every level would waste work and make large UI trees much slower.

Composition creates the UI tree. Each node represents a composable/layout
element and can contain child nodes.


Question 3

The two padding snippets are equivalent.
They read the state while the modifier is being built in composition.
.value and property delegation are only two ways to access State.

Text A reads offsetX inside the offset placement lambda.
That is a layout-phase read. It reruns layout placement when offsetX changes.

Text B reads offsetX in the composable body.
That is a composition-phase read. It recalculates offsetPx during composition.

A restart scope is a small block of Compose code that can rerun when one of
its state values changes. For a read directly in a composable body, the
composable function body is the restart scope.
*/


// ==================================================
// Part 2 - Seeing the phases
// ==================================================

fun Modifier.logPhases(name: String): Modifier =
    this
        .layout { measurable, constraints ->
            Log.d("Phases", "$name: layout/measure")
            val placeable = measurable.measure(constraints)

            layout(placeable.width, placeable.height) {
                Log.d("Phases", "$name: layout/place")
                placeable.place(0, 0)
            }
        }
        .drawBehind {
            Log.d("Phases", "$name: draw")
        }


@Composable
fun PaddingDemo() {
    var padding by remember { mutableStateOf(8.dp) }

    SideEffect {
        Log.d("Phases", "PaddingDemo: composition")
    }

    Column {
        Button(
            onClick = {
                padding = if (padding == 8.dp) 32.dp else 8.dp
            }
        ) {
            Text("Toggle padding")
        }

        Text(
            text = "Padding demo",
            modifier = Modifier
                .padding(padding)
                .logPhases("padding demo")
        )
    }
}

/*
padding is read in composition.
After a tap, composition runs first. Layout measurement and placement run
because the padding may change size or position. Drawing also reruns.
*/


@Composable
fun OffsetDemo() {
    var offsetX by remember { mutableStateOf(0.dp) }

    SideEffect {
        Log.d("Phases", "OffsetDemo: composition")
    }

    Column {
        Button(
            onClick = {
                offsetX = if (offsetX == 0.dp) 80.dp else 0.dp
            }
        ) {
            Text("Move")
        }

        Text(
            text = "Offset demo",
            modifier = Modifier
                .offset {
                    IntOffset(offsetX.roundToPx(), 0)
                }
                .logPhases("offset demo")
        )
    }
}

/*
offsetX is read in layout placement.
Changing it should skip composition and measurement.
Layout placement and drawing rerun.

Moving offsetPx above the Text reads offsetX in composition instead.
The lambda then only receives an already calculated value.
*/


@Composable
fun ColorDemo() {
    var color by remember {
        mutableStateOf(androidx.compose.ui.graphics.Color.Red)
    }

    SideEffect {
        Log.d("Phases", "ColorDemo: composition")
    }

    Column {
        Button(
            onClick = {
                color =
                    if (color == androidx.compose.ui.graphics.Color.Red) {
                        androidx.compose.ui.graphics.Color.Blue
                    } else {
                        androidx.compose.ui.graphics.Color.Red
                    }
            }
        ) {
            Text("Change color")
        }

        Canvas(
            Modifier
                .size(120.dp)
                .logPhases("color demo")
        ) {
            drawRect(color)
        }
    }
}

/*
Canvas reads color in the drawing phase.
Changing it should rerun only drawing.

Using background(color) reads color while the modifier is being built.
That changes the read to composition.
The key lesson is the state read location, not where the state was created.
*/


/*
Question 8

(a) padding(p)
- Read: composition
- Change: composition, layout, and drawing run

(b) offset lambda
- Read: layout placement
- Change: composition skips; layout and drawing run

(c) offset(p)
- Read: composition
- Change: composition, layout, and drawing run

(d) Canvas drawRect(c)
- Read: drawing
- Change: composition and layout skip; drawing runs

(e) Layout measure lambda uses s
- Read: layout measurement
- Change: composition skips; layout reruns

(f) drawWithContent uses c
- Read: drawing
- Change: composition and layout skip; drawing runs

For animation, use layout or drawing reads whenever possible.
They avoid composing the UI tree on every frame.
*/


// ==================================================
// Part 3 - Optimizing state reads
// ==================================================

/*
Question 9

Slow parallax:
- Scroll offset is read during composition.
- Every scroll event can compose the whole content again.
- Layout and drawing also run.

Fast parallax:
- Scroll offset is read inside offset { }.
- Composition is skipped.
- Layout placement and drawing run.

The fast version is better because scrolling mostly changes position.
*/


/*
Question 10

Naive version:
val showButton = listState.firstVisibleItemIndex > 0

This reads scroll state during composition.
It can recompose on every scroll change.

Derived version:
val showButton by remember {
    derivedStateOf {
        listState.firstVisibleItemIndex > 0
    }
}

derivedStateOf converts frequent scroll changes into simple true/false changes.
Recomposition happens only when the Boolean changes.

To scroll to the top:
val coroutineScope = rememberCoroutineScope()

Button(onClick = {
    coroutineScope.launch {
        listState.animateScrollToItem(0)
    }
})
*/


/*
Question 11

Original version:
- Parent recomposes after count changes.
- Child recomposes because it receives a new count.
- Sibling is skipped because it received no changed input.

Lambda version:
- Parent passes a lambda instead of reading count.
- Count is read inside Child.
- Only the Child restart scope reruns.
- Parent and Sibling can be skipped.

This is called a deferred or lambda read.
*/


// ==================================================
// Part 4 - Cyclic dependency
// ==================================================

/*
Question 12

Frame 1:
- imageHeightPx starts at 0.
- The Text is first padded with 0 dp.
- onSizeChanged measures the image as 360 px.
- It writes 360 into state.
- This schedules another composition.

Frame 2:
- Composition reads imageHeightPx = 360.
- The Text is padded by 360 px converted to dp.
- The text is placed below the image.
- The second frame is drawn correctly.

toDp() is a warning sign because a layout measurement is sent back into
composition state.

The cyclic pattern is:
1. Measure in layout.
2. Store the result in state.
3. Use that state to compose or measure again.

It breaks the one-source-of-truth principle and creates a one-frame delay.


Question 13

CyclicDemo usually shows a second composition:
- composition #1: imageHeightPx = 0
- onSizeChanged: height is measured
- composition #2: imageHeightPx = 360

It takes a second frame to correct the layout.

CyclicFixed uses a Column. Column is the single source of truth for vertical
placement. It already knows the image height and places Text below it.
No state and no onSizeChanged callback are needed.
*/

@Composable
fun CyclicFixed() {
    val compositionCount = remember { intArrayOf(0) }

    SideEffect {
        Log.d(
            "Cycle",
            "fixed: composition #${++compositionCount[0]}"
        )
    }

    Column {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        )

        Text("I'm below the image")
    }
}


/*
Question 14

StackBelow is a custom layout.
It measures every child once, calculates the parent size, and places each child
below the previous one.

For two children:
- one log for the image measurement
- one log for the text measurement
- one log for placing all children

For three children:
- three measurement logs
- still one placement log

This demonstrates the one-pass layout rule:
Measure children once, decide the parent size once, place once.
*/

@Composable
fun StackBelow(
    modifier: Modifier = Modifier,
    spacing: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val looseConstraints = constraints.copy(
            minWidth = 0,
            minHeight = 0
        )

        val placeables = measurables.map { measurable ->
            Log.d("StackBelow", "measure child")
            measurable.measure(looseConstraints)
        }

        val spacingPx = spacing.roundToPx()
        val width = placeables.maxOfOrNull { it.width } ?: 0
        val height =
            placeables.sumOf { it.height } +
                spacingPx * (placeables.size - 1).coerceAtLeast(0)

        layout(
            constraints.constrainWidth(width),
            constraints.constrainHeight(height)
        ) {
            Log.d("StackBelow", "place children")

            var nextY = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(0, nextY)
                nextY += placeable.height + spacingPx
            }
        }
    }
}


fun main() {
    println("Jetpack Compose phases practice answers")
}
