package tiea207.projekti.ui.components


import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import tiea207.projekti.services.trails.Trail
import kotlin.math.abs
import kotlin.math.roundToInt


/**
 * Class representing the anchors for the AnchoredDraggableState.
 */
private enum class DragAnchors {
    Start,
    End
}

@Composable
fun SwipeableItemWithActions(
    trail: Trail,
    onEdit: (Trail) -> Unit,
    content: @Composable () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    // Directly manage the offset as a float, used for animation.
    var offset by remember { mutableFloatStateOf(0f) }
    var isEditTriggered by remember { mutableStateOf(false) }

    val state =
        rememberSaveable(saver = AnchoredDraggableState.Saver()) {
            AnchoredDraggableState(initialValue = DragAnchors.Start)
        }
    val draggableWidth = 100.dp
    val containerWidthPx = with(density) { draggableWidth.toPx() }

    // Our anchors depend on the density which is obtained from composition, so we update them using
    // updateAnchors whenever they are available
    SideEffect {
        state.updateAnchors(
            DraggableAnchors {
                DragAnchors.Start at 0f
                //DragAnchors.Center at containerWidthPx / 2f
                DragAnchors.End at containerWidthPx
            }
        )
    }

    // This effect handles triggering the edit action and resetting the state.
    LaunchedEffect(isEditTriggered) {
        if (isEditTriggered) {
            // Animate back to the start after triggering the action.
            animate(offset, state.anchors.positionOf(DragAnchors.Start)) { value, _ ->
                offset = value
            }
            onEdit(trail)
            isEditTriggered = false // Reset the trigger, ignore linter.
        }
    }

    val endAnchorPosition = state.anchors.positionOf(DragAnchors.End)

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Background content (the Edit button)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onEdit(trail) }) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Muokkaa reittiä",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Foreground content (the TrailItem) which is draggable
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(x = offset.roundToInt(), y = 0) }
                .draggable(
                    state = rememberDraggableState { delta ->
                        // Update the offset during the drag, constrained to our anchor bounds.
                        offset = (offset + delta).coerceIn(
                            state.anchors.minPosition(),
                            state.anchors.maxPosition()
                        )
                    },
                    orientation = Orientation.Horizontal,
                    onDragStopped = { velocity ->
                        // We decide the target based on position only (no fling issues)
                        val positionalThreshold = endAnchorPosition * 0.5f
                        val targetAnchor = if (abs(offset) > positionalThreshold) {
                            state.anchors.positionOf(DragAnchors.End)
                        } else {
                            state.anchors.positionOf(DragAnchors.Start)
                        }

                        coroutineScope.launch {
                            // Animate to the determined target anchor.
                            animate(
                                offset,
                                targetAnchor,
                                velocity
                            ) { value, _ ->
                                offset = value
                            }

                            // If we settled at the end, trigger the edit action.
                            if (offset == endAnchorPosition) {
                                isEditTriggered = true
                            }
                        }
                    }
                )
        ) {
            content()
        }
    }
}