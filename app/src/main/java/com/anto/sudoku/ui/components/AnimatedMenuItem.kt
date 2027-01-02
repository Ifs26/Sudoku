package com.anto.sudoku.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class SlideDirection {
    LEFT,
    RIGHT
}

@Composable
fun AnimatedMenuItem(
    visible: Boolean,
    direction: SlideDirection,
    delayMillis: Int = 0,
    durationMillis: Int = 450,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val directionFactor = when (direction) {
        SlideDirection.LEFT -> -1
        SlideDirection.RIGHT -> 1
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInHorizontally(
            initialOffsetX = { it * directionFactor },
            animationSpec = tween(
                durationMillis = durationMillis,
                delayMillis = delayMillis,
                easing = FastOutSlowInEasing
            )
        ) + fadeIn(
            animationSpec = tween(
                durationMillis = durationMillis,
                delayMillis = delayMillis
            )
        ),
        exit = slideOutHorizontally(
            targetOffsetX = { it * directionFactor },
            animationSpec = tween(
                durationMillis = durationMillis,
                easing = FastOutSlowInEasing
            )
        ) + fadeOut(
            animationSpec = tween(
                durationMillis = durationMillis
            )
        )
    ) {
        content()
    }
}