package com.astraj.launcher.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astraj.launcher.domain.model.AppInfo
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.domain.model.AppStrings
import com.astraj.launcher.ui.theme.OpelCockpitCard
import com.astraj.launcher.ui.theme.OpelMetallicBorder
import com.astraj.launcher.ui.theme.OpelMetallicDark
import com.astraj.launcher.ui.theme.OpelMetallicSilver
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelPureBlack
import com.astraj.launcher.ui.theme.OpelTextMuted
import com.astraj.launcher.ui.theme.OpelTextPrimary
import com.astraj.launcher.ui.theme.OpelTextSecondary
import kotlinx.coroutines.launch

/**
 * Dedicated Full-Screen Automotive App Drawer (5 columns x 2 rows, Horizontal Pager).
 * Replaces heavy ModalBottomSheet overlays to eliminate GPU/CPU lag on aftermarket car head units.
 */
@Composable
fun AppDrawerScreen(
    apps: List<AppInfo>,
    appLanguage: AppLanguage = AppLanguage.TURKISH,
    onAppClick: (AppInfo) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    var searchQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val filteredApps = remember(apps, searchQuery) {
        if (searchQuery.isBlank()) {
            apps
        } else {
            apps.filter {
                it.label.contains(searchQuery, ignoreCase = true) ||
                        it.packageName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    // 5 columns x 2 rows = 10 apps per screen page
    val pageSize = 10
    val pages = remember(filteredApps) {
        val chunks = filteredApps.chunked(pageSize)
        if (chunks.isEmpty()) listOf(emptyList()) else chunks
    }
    val pageCount = pages.size
    val pagerState = rememberPagerState { pageCount }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OpelPureBlack)
    ) {
        // Subtle Red Cockpit Horizon Accents (Top and Bottom)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x35E10613),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x40E10613)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // 1. TOP HEADER BAR: Title, Search Field & Big Exit Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Title & App Count
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(24.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(OpelPrimaryRed)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppStrings.appsTitle(appLanguage),
                        color = OpelTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF181A20))
                            .border(1.dp, OpelMetallicDark, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${filteredApps.size}",
                            color = OpelPrimaryRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Center: Automotive Search Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = AppStrings.searchApps(appLanguage),
                            color = OpelTextMuted,
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = OpelTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear",
                                    tint = OpelTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = OpelTextPrimary,
                        unfocusedTextColor = OpelTextPrimary,
                        focusedBorderColor = OpelPrimaryRed,
                        unfocusedBorderColor = OpelMetallicBorder,
                        focusedContainerColor = OpelCockpitCard,
                        unfocusedContainerColor = OpelCockpitCard
                    ),
                    modifier = Modifier
                        .width(280.dp)
                        .height(44.dp),
                    shape = RoundedCornerShape(8.dp)
                )

                // Right: Dedicated OEM Close Button
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E0709))
                        .border(1.2.dp, OpelPrimaryRed.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .clickable(
                            indication = ripple(color = OpelPrimaryRed),
                            interactionSource = null,
                            onClick = onDismiss
                        )
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        modifier = Modifier.size(18.dp),
                        tint = OpelPrimaryRed
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "KAPAT",
                        color = OpelTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. CENTER: 5 columns x 2 rows Horizontal Pager
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { pageIndex ->
                    val pageApps = pages.getOrElse(pageIndex) { emptyList() }
                    val row1 = pageApps.take(5)
                    val row2 = pageApps.drop(5).take(5)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // ROW 1: Up to 5 apps
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (i in 0 until 5) {
                                val app = row1.getOrNull(i)
                                if (app != null) {
                                    AppGridTile(
                                        app = app,
                                        onClick = {
                                            onAppClick(app)
                                            onDismiss()
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        // ROW 2: Up to 5 apps
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (i in 0 until 5) {
                                val app = row2.getOrNull(i)
                                if (app != null) {
                                    AppGridTile(
                                        app = app,
                                        onClick = {
                                            onAppClick(app)
                                            onDismiss()
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 3. BOTTOM PAGE INDICATORS (Pill dots)
            if (pageCount > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until pageCount) {
                        val isSelected = pagerState.currentPage == i
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(
                                    width = if (isSelected) 22.dp else 8.dp,
                                    height = 7.dp
                                )
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) OpelPrimaryRed else OpelMetallicDark
                                )
                                .clickable {
                                    scope.launch {
                                        pagerState.animateScrollToPage(i)
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppGridTile(
    app: AppInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(app) { app.icon?.let { drawableToBitmap(it) } }

    Column(
        modifier = modifier
            .height(115.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF131418))
            .border(1.2.dp, OpelMetallicDark.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable(
                indication = ripple(color = OpelPrimaryRed),
                interactionSource = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = app.label,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Apps,
                contentDescription = app.label,
                modifier = Modifier.size(54.dp),
                tint = OpelMetallicSilver
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = app.label,
            color = OpelTextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

private fun drawableToBitmap(drawable: Drawable): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        return drawable.bitmap
    }
    val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
    val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}
