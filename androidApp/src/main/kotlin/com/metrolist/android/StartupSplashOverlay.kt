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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun StartupSplashOverlay(
    modifier: Modifier = Modifier,
    onVisible: () -> Unit = {},
) {
    var visibilityReported by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val motion = rememberInfiniteTransition(label = "startupSplashMotion")
    val reelRotation by motion.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "cassetteReels",
    )
    val waveformPhase by motion.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "orangeWaveform",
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
                }
                // Draw the moving signal inside the cassette's display window.
                // No backing panel is added, so the original cassette artwork stays visible.
                Canvas(
                    Modifier
                        .align(Alignment.Center)
                        .offset(y = 23.dp)
                        .size(width = 72.dp, height = 20.dp),
                ) {
                    val path = Path()
                    val midY = size.height / 2f
                    val amplitude = size.height * 0.34f
                    val cycles = 1.8f
                    val steps = 72
                    for (step in 0..steps) {
                        val x = size.width * step / steps
                        val phase = (x / size.width) * (2f * Math.PI.toFloat() * cycles) - waveformPhase
                        val y = midY + sin(phase) * amplitude
                        if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFFFFD9A4),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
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

        }
    }
}
