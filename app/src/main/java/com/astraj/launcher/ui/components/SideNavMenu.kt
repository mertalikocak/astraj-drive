package com.astraj.launcher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.domain.model.CockpitMenuItem
import com.astraj.launcher.ui.theme.OpelMetallicSilver
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelTextPrimary

@Composable
fun SideNavMenu(
    items: List<CockpitMenuItem>,
    fontFamily: FontFamily,
    iconSize: Dp,
    textSize: TextUnit = 14.sp,
    itemHeight: Dp = 50.dp,
    onItemClick: (CockpitMenuItem) -> Unit,
    onItemLongClick: (CockpitMenuItem) -> Unit,
    modifier: Modifier = Modifier,
    isRightAligned: Boolean = false,
    appLanguage: AppLanguage = AppLanguage.TURKISH
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center
    ) {
        items.forEachIndexed { index, item ->
            SideNavMenuItem(
                item = item,
                fontFamily = fontFamily,
                iconSize = iconSize,
                textSize = textSize,
                itemHeight = itemHeight,
                isRightAligned = isRightAligned,
                appLanguage = appLanguage,
                onClick = { onItemClick(item) },
                onLongClick = { onItemLongClick(item) }
            )

            if (index < items.lastIndex) {
                // Automotive laser-cut accent separator with subtle Opel red edge glow
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                if (isRightAligned) listOf(
                                    Color.Transparent,
                                    com.astraj.launcher.ui.theme.OpelMetallicBorder,
                                    OpelPrimaryRed.copy(alpha = 0.45f)
                                ) else listOf(
                                    OpelPrimaryRed.copy(alpha = 0.45f),
                                    com.astraj.launcher.ui.theme.OpelMetallicBorder,
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SideNavMenuItem(
    item: CockpitMenuItem,
    fontFamily: FontFamily,
    iconSize: Dp,
    textSize: TextUnit,
    itemHeight: Dp,
    isRightAligned: Boolean,
    appLanguage: AppLanguage,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val displayLabel = item.getDisplayTitle(appLanguage)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(color = OpelPrimaryRed),
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isRightAligned) Arrangement.End else Arrangement.Start
    ) {
        if (!isRightAligned) {
            // Left menu: [Indicator bar] [Icon/Logo] [Label]
            Box(
                modifier = Modifier
                    .size(3.dp, 18.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(
                        when {
                            isPressed -> OpelPrimaryRed
                            item.isCustomized -> OpelPrimaryRed
                            else -> OpelPrimaryRed.copy(alpha = 0.35f)
                        }
                    )
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Display custom app logo if user chose original icon, otherwise display custom pack vector icon
            if (item.useOriginalAppIcon && item.customIcon != null) {
                Image(
                    bitmap = item.customIcon.asImageBitmap(),
                    contentDescription = displayLabel,
                    modifier = Modifier
                        .size(iconSize)
                        .clip(RoundedCornerShape(4.dp))
                )
            } else {
                Icon(
                    imageVector = item.resolvedVectorIcon,
                    contentDescription = displayLabel,
                    modifier = Modifier.size(iconSize),
                    tint = if (isPressed) OpelPrimaryRed else OpelMetallicSilver
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = displayLabel,
                color = if (isPressed) OpelPrimaryRed else OpelTextPrimary,
                fontSize = textSize,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                letterSpacing = 1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            // Right menu: [Label] [Icon/Logo] [Indicator bar]
            Text(
                text = displayLabel,
                color = if (isPressed) OpelPrimaryRed else OpelTextPrimary,
                fontSize = textSize,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                letterSpacing = 1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.width(12.dp))

            if (item.useOriginalAppIcon && item.customIcon != null) {
                Image(
                    bitmap = item.customIcon.asImageBitmap(),
                    contentDescription = displayLabel,
                    modifier = Modifier
                        .size(iconSize)
                        .clip(RoundedCornerShape(4.dp))
                )
            } else {
                Icon(
                    imageVector = item.resolvedVectorIcon,
                    contentDescription = displayLabel,
                    modifier = Modifier.size(iconSize),
                    tint = if (isPressed) OpelPrimaryRed else OpelMetallicSilver
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(3.dp, 18.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(
                        when {
                            isPressed -> OpelPrimaryRed
                            item.isCustomized -> OpelPrimaryRed
                            else -> OpelPrimaryRed.copy(alpha = 0.35f)
                        }
                    )
            )
        }
    }
}
