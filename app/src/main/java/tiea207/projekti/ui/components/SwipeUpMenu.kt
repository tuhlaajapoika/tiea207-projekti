package tiea207.projekti.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import tiea207.projekti.util.toFormattedKilometersString
import tiea207.projekti.util.toFormattedTimeString
import kotlin.math.roundToInt

// Give the handle a fixed, reasonable height (used in Surface element)
val SwipeMenuHandleHeight = 48.dp

/**
 * A composable that represents a swipe-up menu.
 *
 * @param modifier The modifier for the composable.
 * @param time The time value to be displayed in the menu.
 * @param distance The distance value to be displayed in the menu.
 * @param onOffsetChanged A callback that is invoked when the offset of the menu changes.
 */
@Composable
fun SwipeUpMenu(
    modifier: Modifier,
    time: Int,
    distance: Float,
    onOffsetChanged: (Float) -> Unit
) {
    val backgroundColor = MaterialTheme.colorScheme.surface

    val formattedDistance = distance.toFormattedKilometersString()
    val formattedTime = time.toFormattedTimeString()

    var contextMenuHeight by remember {
        mutableFloatStateOf(0f)
    }
    val offset = remember {
        Animatable(initialValue = 0f)
    }
    val scope = rememberCoroutineScope()

    LaunchedEffect(offset.value) {
        onOffsetChanged(offset.value) // Callback for notifying other UI elements about the offset.
    }

    // This modifier contains all the drag and size logic.
    val dragModifier = Modifier
        .onSizeChanged {
            contextMenuHeight = it.height.toFloat()
        }
        .pointerInput(contextMenuHeight) {
            detectVerticalDragGestures(
                onVerticalDrag = { _, dragAmount ->
                    scope.launch {
                        val newOffset = (offset.value - dragAmount).coerceIn(0f, contextMenuHeight)
                        offset.snapTo(newOffset)
                    }
                },
                onDragEnd = {
                    scope.launch {
                        if (offset.value >= contextMenuHeight / 2f) {
                            offset.animateTo(contextMenuHeight) // Animate fully open
                        } else {
                            offset.animateTo(0f) // Animate fully closed
                        }
                    }
                }
            )
        }

    //val screenHeight = Resources.getSystem().displayMetrics.heightPixels
    //println("Height: $screenHeight")
    //val startingHeight = 50.dp
    //var opacity = remember { (offset.value/contextMenuHeight).coerceIn(0f, 1f) }
    //var currentBg: Color
    //TODO: Poista ylimääräiset muuttujat kun selvää mikä lopullinen

    /*
    if (opacity != 0f) {
        currentBg = bgColor
    } else {
        currentBg = Color.Transparent
    }*/

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            //.height(SwipeMenuHandleHeight * 2)
            .background(backgroundColor)
    ) {
        // HIDDEN content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "MATKA: $formattedDistance")
            // Add more details here later (e.g., average speed)
        }

        // VISIBLE, DRAGGABLE handle
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(SwipeMenuHandleHeight)
                .offset { IntOffset(0, -offset.value.roundToInt()) }
                .then(dragModifier), // Apply the drag logic to the handle
            color = backgroundColor // Ensure the handle has the same background color
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    //imageVector = Icons.Default.DragHandle, //TÄMÄ
                    imageVector = Icons.Default.DragIndicator, //TAI TÄMÄ
                    contentDescription = "Icon to indicate drag",
                    modifier = Modifier.align(Alignment.TopEnd)
                )

                Text(
                    text = "AIKA: $formattedTime",
                    //modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}