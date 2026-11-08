package com.astraj.launcher.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.astraj.launcher.R
import com.astraj.launcher.ui.theme.OpelMetallicDark
import com.astraj.launcher.ui.theme.OpelMetallicSilver
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelSecondaryRed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val cachedLogoBitmaps = mutableMapOf<Int, ImageBitmap>()

@Composable
fun CentralOpelLogo(
    modifier: Modifier = Modifier,
    size: Dp = 190.dp,
    glowIntensity: Float = 0.7f,
    logoResId: Int = R.drawable.logo
) {
    val context = LocalContext.current
    val logoBitmap by produceState<ImageBitmap?>(initialValue = cachedLogoBitmaps[logoResId], key1 = logoResId) {
        if (value == null) {
            value = withContext(Dispatchers.IO) {
                try {
                    val bmp = BitmapFactory.decodeResource(context.resources, logoResId)
                    val imgBmp = bmp?.asImageBitmap()
                    if (imgBmp != null) {
                        cachedLogoBitmaps[logoResId] = imgBmp
                    }
                    imgBmp
                } catch (e: Exception) {
                    null
                }
            }
        }
    }
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // 0. Real Radiating Red Cockpit Halo
        if (glowIntensity > 0.05f) {
            val haloScale = 1.35f + (0.25f * (glowIntensity - 1.0f).coerceAtLeast(0f))
            Box(
                modifier = Modifier
                    .size(size * haloScale)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                OpelPrimaryRed.copy(alpha = (0.85f * glowIntensity).coerceIn(0f, 0.95f)),
                                Color(0xFFFF2A36).copy(alpha = (0.50f * glowIntensity).coerceIn(0f, 0.80f)),
                                Color(0xFFB3000C).copy(alpha = (0.20f * glowIntensity).coerceIn(0f, 0.50f)),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )
        }

        // 1. Red Illuminated Outer Accent Ring
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 2.5.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            OpelPrimaryRed,
                            Color(0xFFFF333D),
                            OpelSecondaryRed,
                            Color(0xFFFF5252),
                            OpelPrimaryRed
                        )
                    ),
                    shape = CircleShape
                )
        )

        // 2. Dark Ring Gap with Red Ambient Glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
                .clip(CircleShape)
                .background(Color(0xFF090304))
                .border(
                    width = 1.dp,
                    color = OpelPrimaryRed.copy(alpha = (0.45f * glowIntensity).coerceIn(0f, 0.85f)),
                    shape = CircleShape
                )
        )

        // 3. Subtle Metallic Silver Ring
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(9.dp)
                .clip(CircleShape)
                .border(
                    width = 1.8.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            OpelMetallicSilver,
                            OpelMetallicDark,
                            Color.White,
                            OpelMetallicDark,
                            OpelMetallicSilver
                        )
                    ),
                    shape = CircleShape
                )
        )

        // 4. Central Core with Subtle Crimson Backlight & Chrome Opel Logo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF2E0206),
                            Color(0xFF140103),
                            Color(0xFF050507)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            val logo = logoBitmap
            if (logo != null) {
                Image(
                    bitmap = logo,
                    contentDescription = "Logo",
                    modifier = Modifier
                        .fillMaxSize(0.76f)
                        .padding(bottom = 2.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}
