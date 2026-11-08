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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astraj.launcher.domain.model.ActionType
import com.astraj.launcher.domain.model.AppInfo
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.domain.model.AppStrings
import com.astraj.launcher.domain.model.AutomotiveIconPack
import com.astraj.launcher.domain.model.CockpitMenuItem
import com.astraj.launcher.domain.repository.CustomShortcutConfig
import com.astraj.launcher.ui.theme.OpelCockpitCard
import com.astraj.launcher.ui.theme.OpelCockpitSurface
import com.astraj.launcher.ui.theme.OpelMetallicBorder
import com.astraj.launcher.ui.theme.OpelMetallicDark
import com.astraj.launcher.ui.theme.OpelMetallicSilver
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelPureBlack
import com.astraj.launcher.ui.theme.OpelTextMuted
import com.astraj.launcher.ui.theme.OpelTextPrimary
import com.astraj.launcher.ui.theme.OpelTextSecondary

/**
 * Dedicated In-Window Cockpit Shortcut Customizer.
 * Replaces the heavy ModalBottomSheet to eliminate all GPU/CPU stutter and lag on automotive head units.
 * Features a landscape 1024x600 dual-panel layout, cached bitmap decoding, and expanded automotive icons.
 */
@Composable
fun ShortcutAssignSheet(
    slot: CockpitMenuItem,
    apps: List<AppInfo>,
    appLanguage: AppLanguage = AppLanguage.TURKISH,
    onSaveCustomShortcut: (CustomShortcutConfig) -> Unit,
    onResetToDefault: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    // In-memory icon cache so scrolling and recomposition never re-decode drawables on the UI thread
    val bitmapCache = remember { mutableMapOf<String, ImageBitmap>() }

    fun getAppBitmap(app: AppInfo): ImageBitmap? {
        return bitmapCache.getOrPut(app.packageName) {
            app.icon?.let { drawableToBitmap(it).asImageBitmap() } ?: return null
        }
    }

    var selectedApp by remember {
        mutableStateOf<AppInfo?>(
            apps.firstOrNull { it.packageName == slot.customPackageName } ?: apps.firstOrNull()
        )
    }
    var customLabel by remember { mutableStateOf(slot.customLabel ?: slot.title) }
    var useOriginalIcon by remember { mutableStateOf(slot.useOriginalAppIcon) }

    val defaultIconPackId = when (slot.type) {
        ActionType.RADIO -> "radio"
        ActionType.NAVIGATION -> "nav"
        ActionType.MUSIC -> "music"
        ActionType.PHONE -> "phone"
        ActionType.INTERNET -> "globe"
        ActionType.FILES -> "folder"
        ActionType.APPLICATIONS -> "apps"
        ActionType.SETTINGS -> "settings"
    }
    var selectedIconPackId by remember {
        mutableStateOf(slot.customIconPackId ?: defaultIconPackId)
    }
    var searchQuery by remember { mutableStateOf("") }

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

    val selectedAppBitmap = selectedApp?.let { getAppBitmap(it) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OpelPureBlack)
    ) {
        // Cockpit Ambient Horizon Accents
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x35E10613), Color.Transparent)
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
                        colors = listOf(Color.Transparent, Color(0x40E10613))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // TOP HEADER BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OpelCockpitCard,
                            contentColor = OpelTextPrimary
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OpelMetallicBorder),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Geri",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = AppStrings.back(appLanguage), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.width(14.dp))
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(20.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(OpelPrimaryRed)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${AppStrings.customizeShortcut(appLanguage)}:",
                        color = OpelTextMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF200609))
                            .border(1.dp, OpelPrimaryRed.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = slot.getDisplayTitle(appLanguage),
                            color = OpelPrimaryRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (slot.isCustomized) {
                        Button(
                            onClick = onResetToDefault,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF221111),
                                contentColor = OpelPrimaryRed
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, OpelPrimaryRed.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RestartAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = AppStrings.resetToDefault(appLanguage),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF22080B),
                            contentColor = OpelPrimaryRed
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, OpelPrimaryRed.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (appLanguage == AppLanguage.TURKISH) "KAPAT" else "CLOSE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // MAIN TWO-PANEL CONTENT ROW (Optimized for 1024x600 widescreen)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // LEFT PANEL: Preview, Label Input, Icon Picker, Save Button
                Column(
                    modifier = Modifier
                        .width(420.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicDark, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // 1. Live Preview Box
                    Text(
                        text = "CANLI KOKPİT ÖNİZLEMESİ",
                        color = OpelTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0C0D10))
                            .border(1.2.dp, OpelPrimaryRed.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(1.5.dp))
                                .background(OpelPrimaryRed)
                        )
                        Spacer(modifier = Modifier.width(10.dp))

                        if (useOriginalIcon && selectedAppBitmap != null) {
                            Image(
                                bitmap = selectedAppBitmap,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        } else {
                            val vectorIcon = AutomotiveIconPack.getIconById(selectedIconPackId) ?: slot.icon
                            Icon(
                                imageVector = vectorIcon,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = OpelMetallicSilver
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = customLabel.ifBlank { selectedApp?.label ?: slot.title }.uppercase(),
                            color = OpelTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2. Custom Label TextField
                    OutlinedTextField(
                        value = customLabel,
                        onValueChange = { customLabel = it },
                        label = {
                            Text(
                                text = "MERKEZDE YAZACAK İSİM",
                                color = OpelPrimaryRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = OpelTextPrimary,
                            unfocusedTextColor = OpelTextPrimary,
                            focusedBorderColor = OpelPrimaryRed,
                            unfocusedBorderColor = OpelMetallicBorder,
                            focusedContainerColor = Color(0xFF0F1014),
                            unfocusedContainerColor = Color(0xFF0F1014)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3. Icon Gallery (Original Icon + Expanded Automotive Icon Pack)
                    Text(
                        text = if (appLanguage == AppLanguage.TURKISH)
                            "İKON SEÇİN (Monokrom ikonlar kokpitle tam uyum sağlar):"
                        else
                            "SELECT ICON (Monochrome icons match cockpit styling):",
                        color = OpelTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Option 1: Original App Colorful Icon
                        val isOrigSelected = useOriginalIcon
                        Column(
                            modifier = Modifier
                                .size(64.dp, 60.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isOrigSelected) Color(0xFF2E090D) else OpelCockpitCard)
                                .border(
                                    width = if (isOrigSelected) 1.5.dp else 1.dp,
                                    color = if (isOrigSelected) OpelPrimaryRed else OpelMetallicDark.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable(
                                    indication = ripple(color = OpelPrimaryRed),
                                    interactionSource = null
                                ) {
                                    useOriginalIcon = true
                                }
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (selectedAppBitmap != null) {
                                Image(
                                    bitmap = selectedAppBitmap,
                                    contentDescription = "Original Icon",
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "Original Icon",
                                    modifier = Modifier.size(24.dp),
                                    tint = if (isOrigSelected) OpelPrimaryRed else OpelMetallicSilver
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Orijinal Logo",
                                color = if (isOrigSelected) OpelPrimaryRed else OpelTextSecondary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Options 2..N: All Automotive Pack Icons (CarPlay, Auto, Spotify, Waze, etc.)
                        AutomotiveIconPack.icons.forEach { packIcon ->
                            val isPackSelected = (!useOriginalIcon && selectedIconPackId == packIcon.id)
                            Column(
                                modifier = Modifier
                                    .size(60.dp, 60.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isPackSelected) Color(0xFF2E090D) else OpelCockpitCard)
                                    .border(
                                        width = if (isPackSelected) 1.5.dp else 1.dp,
                                        color = if (isPackSelected) OpelPrimaryRed else OpelMetallicDark.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable(
                                        indication = ripple(color = OpelPrimaryRed),
                                        interactionSource = null
                                    ) {
                                        useOriginalIcon = false
                                        selectedIconPackId = packIcon.id
                                    }
                                    .padding(vertical = 4.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = packIcon.icon,
                                    contentDescription = packIcon.label,
                                    modifier = Modifier.size(24.dp),
                                    tint = if (isPackSelected) OpelPrimaryRed else OpelMetallicSilver
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = packIcon.label,
                                    color = if (isPackSelected) OpelPrimaryRed else OpelTextSecondary,
                                    fontSize = 8.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4. Save & Apply Button
                    Button(
                        onClick = {
                            val targetApp = selectedApp
                            if (targetApp != null) {
                                onSaveCustomShortcut(
                                    CustomShortcutConfig(
                                        packageName = targetApp.packageName,
                                        activityName = targetApp.activityName,
                                        label = customLabel.ifBlank { targetApp.label },
                                        iconPackId = if (useOriginalIcon) null else selectedIconPackId,
                                        useOriginalIcon = useOriginalIcon
                                    )
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OpelPrimaryRed,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (appLanguage == AppLanguage.TURKISH) "KAYDET VE KOKPİTE UYGULA" else "SAVE & APPLY TO COCKPIT",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // RIGHT PANEL: App Search & Cached Grid
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicDark, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    // Header with Search bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (appLanguage == AppLanguage.TURKISH) "AÇILACAK HEDEF UYGULAMA (${filteredApps.size})" else "TARGET APPLICATION (${filteredApps.size})",
                            color = OpelTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = AppStrings.searchApps(appLanguage),
                                    color = OpelTextMuted,
                                    fontSize = 11.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = OpelTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = OpelTextPrimary,
                                unfocusedTextColor = OpelTextPrimary,
                                focusedBorderColor = OpelPrimaryRed,
                                unfocusedBorderColor = OpelMetallicBorder,
                                focusedContainerColor = Color(0xFF0F1014),
                                unfocusedContainerColor = Color(0xFF0F1014)
                            ),
                            modifier = Modifier
                                .width(220.dp)
                                .height(44.dp),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (filteredApps.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Uygulama bulunamadı",
                                color = OpelTextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 96.dp),
                            contentPadding = PaddingValues(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredApps, key = { it.packageName + it.activityName }) { app ->
                                val isCurrentSelected = (selectedApp?.packageName == app.packageName)
                                val appBitmap = getAppBitmap(app)

                                FastAppGridItem(
                                    app = app,
                                    bitmap = appBitmap,
                                    isSelected = isCurrentSelected,
                                    onClick = {
                                        selectedApp = app
                                        if (customLabel.isBlank() || customLabel == slot.title) {
                                            customLabel = app.label
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FastAppGridItem(
    app: AppInfo,
    bitmap: ImageBitmap?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)

    Column(
        modifier = Modifier
            .height(84.dp)
            .clip(shape)
            .border(
                width = if (isSelected) 1.8.dp else 1.dp,
                color = if (isSelected) OpelPrimaryRed else OpelMetallicDark.copy(alpha = 0.5f),
                shape = shape
            )
            .background(
                Brush.verticalGradient(
                    if (isSelected) listOf(
                        Color(0xFF33080C),
                        Color(0xFF140204)
                    ) else listOf(
                        OpelCockpitCard,
                        OpelPureBlack
                    )
                )
            )
            .clickable(
                indication = ripple(color = OpelPrimaryRed),
                interactionSource = null,
                onClick = onClick
            )
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = app.label,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1E2026)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.label.take(1).uppercase(),
                    color = OpelPrimaryRed,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = app.label,
            color = if (isSelected) OpelPrimaryRed else OpelTextPrimary,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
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
