package com.metrolist.android

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun StartupSplashOverlay(
    modifier: Modifier = Modifier,
    onVisible: () -> Unit = {},
) {
    var visibilityReported by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val motion = rememberInfiniteTransition(label = "startupSplashMotion")
    // Drive all cassette motion from one clock to avoid independent animation
    // invalidations and keep the waveform and reels synchronised.
    val animationPhase = motion.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "cassetteMotion",
    )

    Box(modifier = modifier.fillMaxSize().onGloballyPositioned {
        if (!visibilityReported) {
            visibilityReported = true
            onVisible()
        }
    }) {
        Image(
            painter = painterResource(R.drawable.splash_music_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(Modifier.fillMaxSize().background(Color(0xA91B1009)))
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(232.dp)) {
                Image(
                    painter = painterResource(R.drawable.sursargam_cassette_foreground),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
                Canvas(Modifier.fillMaxSize()) {
                    // Read animated state in the draw phase so each frame redraws the
                    // cassette without recomposing the surrounding splash layout.
                    val phase = animationPhase.value
                    val reelRotation = phase * (360f / (2f * Math.PI.toFloat()))
                    val centers = listOf(
                        Offset(size.width * 0.305f, size.height * 0.60f),
                        Offset(size.width * 0.695f, size.height * 0.60f),
                    )
                    val radius = size.width * 0.052f
                    centers.forEach { center ->
                        repeat(3) { spoke ->
                            val angle = Math.toRadians((reelRotation + spoke * 120f).toDouble())
                            val start = Offset(
                                center.x + cos(angle).toFloat() * radius * 0.22f,
                                center.y + sin(angle).toFloat() * radius * 0.22f,
                            )
                            val end = Offset(
                                center.x + cos(angle).toFloat() * radius * 0.78f,
                                center.y + sin(angle).toFloat() * radius * 0.78f,
                            )
                            drawLine(Color(0xFFFFD9A4), start, end, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                        }
                    }

                    // Flowing waveform drawn inside the cassette display window.
                    val waveLeft = size.width * 0.265f
                    val waveRight = size.width * 0.735f
                    val waveCenterY = size.height * 0.382f
                    val waveAmplitude = size.height * 0.045f
                    val samples = 56
                    val wavePath = androidx.compose.ui.graphics.Path()
                    repeat(samples) { index ->
                        val progress = index / (samples - 1f)
                        val x = waveLeft + (waveRight - waveLeft) * progress
                        val primary = sin(progress * 5.5f * Math.PI.toFloat() - phase * 1.8f)
                        val detail = sin(progress * 11f * Math.PI.toFloat() - phase * 2.7f) * 0.24f
                        val y = waveCenterY - (primary + detail) * waveAmplitude
                        if (index == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                    }
                    drawPath(
                        path = wavePath,
                        color = Color(0xFFFFA33D),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 2.4.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = androidx.compose.ui.graphics.StrokeJoin.Round,
                        ),
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "SurSargam",
                color = Color(0xFFFFE7C4),
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "The cassette era begins.",
                color = Color(0xFFE8C8A1),
                fontSize = 13.sp,
                letterSpacing = 1.1.sp,
            )
            Spacer(Modifier.height(22.dp))
        }
    }
}
