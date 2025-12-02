package com.plcoding.composeswipetoreveal

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import tiea207.projekti.util.toFormattedTimeString

/**
 * TODO: Documentation
 */
@Composable
fun SwipeUpMenu(
    time: Int,
    distance: Double,
    bgColor: Color
) {
    val formattedTime = time.toFormattedTimeString()

    var contextMenuHeight by remember {
        mutableFloatStateOf(0f)
    }
    val offset = remember {
        Animatable(initialValue = 0f)
    }
    val scope = rememberCoroutineScope()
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
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            //.background(currentBg)
            .background(bgColor)
    ) {
        Row(
            modifier = Modifier
                .onSizeChanged {
                    contextMenuHeight = it.height.toFloat()
                }
        ) {
            Text(
                "MATKA: $distance",
                modifier = Modifier.fillMaxHeight()
            )
        }
        Surface(
            modifier = Modifier
                .fillMaxSize() // Koko määräytyy päällä olevan boxin mukaan
                .offset { IntOffset(0, -offset.value.roundToInt()) }
                .pointerInput(contextMenuHeight) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { _, dragAmount ->
                            scope.launch {
                                val newOffset = (offset.value - dragAmount)
                                    .coerceIn(0f, contextMenuHeight)
                                offset.snapTo(newOffset)
                            }
                        },
                        onDragEnd = {
                            when {
                                offset.value >= contextMenuHeight / 2f -> {
                                    scope.launch {
                                        offset.animateTo(contextMenuHeight)
                                    }
                                }/*
                                offset.value >= contextMenuHeight / 2f -> {
                                    scope.launch {
                                        offset.animateTo(
                                            contextMenuHeight + contextMenuHeight / 2f)
                                    }
                                }*/

                                else -> {
                                    scope.launch {
                                        offset.animateTo(0f)
                                    }
                                }
                            }
                        }
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .graphicsLayer {
                        alpha = (offset.value / contextMenuHeight).coerceIn(0f, 1f)
                    }
            ) {
                //Formattia ei edes välttämättä tarvita edellä, mutta se on vaan välttämässä erroria.
                Text( // Päällä oleva kenttä joka vedetään esiin
                    text = "AIKA: $formattedTime \nMATKA: $distance", // Using projekti.util.TimeUtils.kt for formatting
                    modifier = Modifier
                        .fillMaxSize()
                        //.padding(10.dp)
                        //.padding(bottom = 50.dp)
                        .height(5.dp)
                        //.background(currentBg)
                        .background(bgColor)
                )
            }
        }
    }
}