package com.astraj.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.domain.model.AppStrings
import com.astraj.launcher.ui.theme.OpelCockpitSurface
import com.astraj.launcher.ui.theme.OpelMetallicBorder
import com.astraj.launcher.ui.theme.OpelTextSecondary

/**
 * 1-tap icon-only screen display mode circular toggle button (Auto <-> Always Day)
 * placed in the top-left (driver-side) corner of both Classic and Sport cockpit themes.
 */
@Composable
fun ScreenModeToggleButton(
    isAlwaysDay: Boolean,
    appLanguage: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isAlwaysDay) {
        Color(0xFF332400).copy(alpha = 0.92f)
    } else {
        OpelCockpitSurface.copy(alpha = 0.85f)
    }
    val borderColor = if (isAlwaysDay) Color(0xFFFFB300) else OpelMetallicBorder
    val iconColor = if (isAlwaysDay) Color(0xFFFFCA28) else OpelTextSecondary
    val label = if (isAlwaysDay) {
        AppStrings.screenModeDayShort(appLanguage)
    } else {
        AppStrings.screenModeAutoShort(appLanguage)
    }

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = iconColor),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isAlwaysDay) Icons.Rounded.WbSunny else Icons.Rounded.BrightnessAuto,
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(20.dp)
        )
    }
}
