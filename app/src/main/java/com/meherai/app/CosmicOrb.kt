package com.meherai.app

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Lightweight Compose-rendered Meher AI energy core; avoids a continuously running 3D scene. */
@Composable
fun CosmicOrb(
    modifier: Modifier = Modifier,
    size: Dp = 116.dp,
    active: Boolean = false
) {
    val motion = rememberInfiniteTransition(label = "meherCosmicOrb")
    val pulse by motion.animateFloat(
        initialValue = 0.94f,
        targetValue = if (active) 1.10f else 1.045f,
        animationSpec = infiniteRepeatable(
            tween(if (active) 720 else 1850, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "orbPulse"
    )
    val rotation by motion.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7800, easing = LinearEasing)),
        label = "orbRotation"
    )
    val glow by motion.animateFloat(
        initialValue = 0.28f,
        targetValue = if (active) 0.82f else 0.58f,
        animationSpec = infiniteRepeatable(tween(if (active) 650 else 1700), RepeatMode.Reverse),
        label = "orbGlow"
    )

    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(size * 0.98f)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0x99FF4FA3).copy(alpha = glow), Color(0x447D35C7), Color.Transparent)
                    ), CircleShape
                ).blur(10.dp)
        )
        Box(
            Modifier.size(size * 0.91f)
                .graphicsLayer { rotationZ = rotation; scaleX = pulse; scaleY = pulse }
                .border(
                    1.4.dp,
                    Brush.sweepGradient(
                        listOf(Color.Transparent, Color(0xFFFFB3D8), Color(0xFFB76BFF), Color(0xFFFF4FA3), Color.Transparent)
                    ),
                    CircleShape
                )
        )
        Box(
            Modifier.size(size * 0.72f)
                .graphicsLayer { rotationZ = -rotation * 0.62f }
                .border(1.dp, Color(0x99FF8BC5), CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFFFFD5EA), Color(0xFFFF5EAD), Color(0xFF9C36B8), Color(0xFF29102F))
                    ), CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.AutoAwesome,
                contentDescription = "Meher AI energy core",
                tint = Color.White,
                modifier = Modifier.size(size * 0.27f)
            )
        }
        Box(
            Modifier.size(size * 0.52f)
                .graphicsLayer { rotationZ = rotation * 1.25f }
                .border(1.dp, Color(0x55FFFFFF), CircleShape)
        )
    }
}
