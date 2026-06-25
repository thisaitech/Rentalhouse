package com.example.rentalhub.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale

private const val ENTER_DURATION = 420
private const val STAGGER_STEP = 70

@Composable
fun SlideUpFadeIn(
    index: Int = 0,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(
            animationSpec = tween(ENTER_DURATION, index * STAGGER_STEP, FastOutSlowInEasing)
        ) + slideInVertically(
            animationSpec = tween(ENTER_DURATION, index * STAGGER_STEP, FastOutSlowInEasing),
            initialOffsetY = { fullHeight -> fullHeight / 4 }
        )
    ) {
        content()
    }
}

fun Modifier.pressScaleEffect(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.97f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) pressedScale else 1f,
        animationSpec = tween(120),
        label = "pressScale"
    )
    scale(scale)
}
