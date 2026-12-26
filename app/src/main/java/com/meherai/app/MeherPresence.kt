package com.meherai.app

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** What Meher is doing right now. Drives her avatar's motion. */
enum class Presence { IDLE, THINKING, SPEAKING, LISTENING }

private val PresenceGold = Color(0xFFE9C77E)

/**
 * Haptics that match the moment: a soft tick for small confirmations, a firm
 * tap for something that matters (send, stop, save).
 */
@Composable
fun rememberMeherHaptic(): (Boolean) -> Unit {
    val haptic = LocalHapticFeedback.current
    return remember(haptic) {
        { strong: Boolean ->
            haptic.performHapticFeedback(
                if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
            )
        }
    }
}

/**
 * Meher's face, used everywhere she appears. She breathes when idle, her ring
 * spins faster while she thinks, and she glows while she speaks.
 */
@Composable
fun MeherAvatar(size: Dp = 34.dp, state: Presence = Presence.IDLE, showRing: Boolean = true) {
    val motion = rememberInfiniteTransition(label = "presence")
    val breath by motion.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath"
    )
    val spin by motion.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(if (state == Presence.THINKING) 2200 else 7000, easing = LinearEasing)
        ),
        label = "spin"
    )
    val glow by motion.animateFloat(
        initialValue = 0.3f,
        targetValue = if (state == Presence.SPEAKING) 0.95f else 0.5f,
        animationSpec = infiniteRepeatable(
            tween(if (state == Presence.SPEAKING) 420 else 1700, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "glow"
    )
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        if (showRing) {
            Box(
                Modifier
                    .size(size)
                    .graphicsLayer {
                        rotationZ = spin
                        scaleX = breath
                        scaleY = breath
                    }
                    .border(
                        1.4.dp,
                        Brush.sweepGradient(
                            listOf(
                                PresenceGold.copy(alpha = 0.05f),
                                PresenceGold,
                                Color(0xFF9C62FF),
                                PresenceGold.copy(alpha = 0.05f)
                            )
                        ),
                        CircleShape
                    )
            )
        }
        Image(
            painter = painterResource(id = R.drawable.meher_splash_girl),
            contentDescription = "Meher",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .size(size - 6.dp)
                .graphicsLayer {
                    scaleX = breath
                    scaleY = breath
                }
                .clip(CircleShape)
                .border(1.dp, PresenceGold.copy(alpha = glow), CircleShape)
        )
    }
}
