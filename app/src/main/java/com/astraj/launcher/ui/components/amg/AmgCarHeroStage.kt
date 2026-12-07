package com.astraj.launcher.ui.components.amg

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.astraj.launcher.R
import com.astraj.launcher.ui.theme.OpelPrimaryRed

/**
 * Center hero stage displaying the user's white Opel Astra J Sport sedan
 * centered cleanly with seamless 4-edge dark vignette blending into the studio stage.
 */
@Composable
fun AmgCarHeroStage(
    carHeightFraction: Float = 0.84f,
    modifier: Modifier = Modifier
) {
    val stageBg = Color(0xFF030305)

    Box(
        modifier = modifier
            .clipToBounds()
            .background(stageBg)
    ) {
        // Centered 16:9 image box sized cleanly so the car spans the center between clock and music card
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxHeight(carHeightFraction.coerceIn(0.60f, 1.15f))
                .aspectRatio(16f / 9f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.amg_astra_j_hero),
                contentDescription = "Opel Astra J Sport",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )

            // Left & right soft edge fade into stage background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to stageBg,
                            0.10f to Color.Transparent,
                            0.88f to Color.Transparent,
                            1.0f to stageBg
                        )
                    )
            )

            // Top & bottom soft edge fade into stage background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to stageBg,
                            0.14f to Color.Transparent,
                            0.86f to Color.Transparent,
                            1.0f to stageBg
                        )
                    )
            )
        }

        // Additional outer dark vignettes so clock (left) and floating music player (right) stay high-contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to stageBg,
                        0.17f to stageBg.copy(alpha = 0.85f),
                        0.28f to Color.Transparent,
                        0.70f to Color.Transparent,
                        0.82f to stageBg.copy(alpha = 0.85f),
                        1.0f to stageBg
                    )
                )
        )

        // Micro carbon-fiber texture along outer side margins
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 10.dp.toPx()
            val edgeWidth = size.width * 0.24f
            var y = 0f
            while (y < size.height) {
                var x = 0f
                while (x < edgeWidth) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.028f),
                        start = Offset(x, y),
                        end = Offset(x + step * 0.5f, y + step * 0.5f),
                        strokeWidth = 1f
                    )
                    val rx = size.width - x
                    drawLine(
                        color = Color.White.copy(alpha = 0.028f),
                        start = Offset(rx, y),
                        end = Offset(rx - step * 0.5f, y + step * 0.5f),
                        strokeWidth = 1f
                    )
                    x += step
                }
                y += step
            }
        }

        // Subtle red LED bottom ambient horizon right above dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            OpelPrimaryRed.copy(alpha = 0.16f)
                        )
                    )
                )
        )
    }
}
