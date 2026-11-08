package com.astraj.launcher.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.astraj.launcher.service.SpeedProvider
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.astraj.launcher.domain.model.AppLanguage
import com.astraj.launcher.domain.model.AppStrings
import com.astraj.launcher.domain.model.CenterDisplayMode
import com.astraj.launcher.domain.model.CenterWaitWidget
import com.astraj.launcher.domain.model.LauncherFontFamily
import com.astraj.launcher.domain.model.LauncherSettings
import com.astraj.launcher.ui.theme.OpelCockpitCard
import com.astraj.launcher.ui.theme.OpelCockpitSurface
import com.astraj.launcher.ui.theme.OpelMetallicBorder
import com.astraj.launcher.ui.theme.OpelPrimaryRed
import com.astraj.launcher.ui.theme.OpelPureBlack
import com.astraj.launcher.ui.theme.OpelTextMuted
import com.astraj.launcher.ui.theme.OpelTextPrimary
import java.util.Calendar
import kotlin.math.roundToInt

private enum class SettingsCategory {
    SIZE_AND_FRAME,
    PERMISSIONS
}

/**
 * Dedicated Full-Screen Automotive Settings View.
 * Replaces heavy ModalBottomSheet overlays to eliminate stutter/lag on car head units.
 * Categorized into 4 clear choices:
 *  1. Boyut ve Çerçeve Ayarları (Kenar boşlukları, zaman ayarlı kırmızı ambiyans, boyutlar)
 *  2. İzinler
 *  3. Android Ayarları
 *  4. Varsayılana Dön
 */
@Composable
fun ThemeSettingsSheet(
    currentSettings: LauncherSettings,
    isNotificationAccessGranted: Boolean,
    onSaveSettings: (LauncherSettings) -> Unit,
    onOpenSystemSettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<SettingsCategory?>(null) }

    // Intercept hardware Back button: return to category list first, or exit settings
    BackHandler {
        if (selectedCategory != null) {
            selectedCategory = null
        } else {
            onDismiss()
        }
    }

    var draftSettings by remember { mutableStateOf(currentSettings) }
    val lang = draftSettings.appLanguage

    fun updateSettings(newSettings: LauncherSettings) {
        draftSettings = newSettings
        onSaveSettings(newSettings)
    }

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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            AnimatedContent(
                targetState = selectedCategory,
                transitionSpec = {
                    if (targetState != null) {
                        (slideInHorizontally(animationSpec = tween(220)) { it / 6 } + fadeIn(animationSpec = tween(220)))
                            .togetherWith(slideOutHorizontally(animationSpec = tween(180)) { -it / 6 } + fadeOut(animationSpec = tween(180)))
                    } else {
                        (slideInHorizontally(animationSpec = tween(220)) { -it / 6 } + fadeIn(animationSpec = tween(220)))
                            .togetherWith(slideOutHorizontally(animationSpec = tween(180)) { it / 6 } + fadeOut(animationSpec = tween(180)))
                    }
                },
                label = "SettingsNavTransition"
            ) { category ->
                when (category) {
                    null -> {
                        // ROOT LEVEL: 4 Main Options
                        RootSettingsView(
                            lang = lang,
                            onLanguageChange = { newLang ->
                                updateSettings(draftSettings.copy(appLanguage = newLang))
                            },
                            onSelectCategory = { selectedCategory = it },
                            onOpenSystemSettings = onOpenSystemSettings,
                            onResetDefaults = {
                                val defaults = LauncherSettings(appLanguage = lang)
                                draftSettings = defaults
                                onSaveSettings(defaults)
                                Toast.makeText(context, AppStrings.defaultsReset(lang), Toast.LENGTH_SHORT).show()
                            },
                            onDismiss = onDismiss
                        )
                    }

                    SettingsCategory.SIZE_AND_FRAME -> {
                        // SUB-PAGE: Boyut ve Çerçeve Ayarları
                        SizeAndFrameSettingsView(
                            settings = draftSettings,
                            lang = lang,
                            onUpdateSettings = { updateSettings(it) },
                            onBack = { selectedCategory = null },
                            onDismiss = onDismiss
                        )
                    }

                    SettingsCategory.PERMISSIONS -> {
                        // SUB-PAGE: İzinler
                        PermissionsSettingsView(
                            lang = lang,
                            isNotificationAccessGranted = isNotificationAccessGranted,
                            onOpenNotificationSettings = onOpenNotificationSettings,
                            onOpenOverlaySettings = {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                                }
                            },
                            onBack = { selectedCategory = null },
                            onDismiss = onDismiss
                        )
                    }
                }
            }
        }
    }
}

/**
 * Root Settings View: 4 Automotive Category Cards + Language Toggle
 */
@Composable
private fun RootSettingsView(
    lang: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onSelectCategory: (SettingsCategory) -> Unit,
    onOpenSystemSettings: () -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = AppStrings.back(lang),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = AppStrings.back(lang), fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                    text = AppStrings.settings(lang),
                    color = OpelTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            // Right side: Language Selector pills & Close button
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(OpelCockpitCard)
                        .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (lang == AppLanguage.TURKISH) OpelPrimaryRed else Color.Transparent)
                            .clickable { onLanguageChange(AppLanguage.TURKISH) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "TÜRKÇE",
                            color = if (lang == AppLanguage.TURKISH) Color.White else OpelTextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (lang == AppLanguage.ENGLISH) OpelPrimaryRed else Color.Transparent)
                            .clickable { onLanguageChange(AppLanguage.ENGLISH) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ENGLISH",
                            color = if (lang == AppLanguage.ENGLISH) Color.White else OpelTextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(OpelCockpitCard)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = OpelTextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4 Options Grid (2 rows x 2 columns)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Row 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingsMenuCard(
                    title = AppStrings.catSizeAndFrame(lang),
                    subtitle = AppStrings.catSizeAndFrameDesc(lang),
                    icon = Icons.Filled.Tune,
                    accentColor = OpelPrimaryRed,
                    onClick = { onSelectCategory(SettingsCategory.SIZE_AND_FRAME) },
                    modifier = Modifier.weight(1f)
                )

                SettingsMenuCard(
                    title = AppStrings.catPermissions(lang),
                    subtitle = AppStrings.catPermissionsDesc(lang),
                    icon = Icons.Filled.Security,
                    accentColor = Color(0xFF4CAF50),
                    onClick = { onSelectCategory(SettingsCategory.PERMISSIONS) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SettingsMenuCard(
                    title = AppStrings.catAndroidSettings(lang),
                    subtitle = AppStrings.catAndroidSettingsDesc(lang),
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    accentColor = Color(0xFF29B6F6),
                    onClick = onOpenSystemSettings,
                    modifier = Modifier.weight(1f)
                )

                SettingsMenuCard(
                    title = AppStrings.catResetDefaults(lang),
                    subtitle = AppStrings.catResetDefaultsDesc(lang),
                    icon = Icons.Filled.RestartAlt,
                    accentColor = Color(0xFFFF9800),
                    onClick = onResetDefaults,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Automotive Dashboard Style Menu Tile
 */
@Composable
private fun SettingsMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(125.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(OpelCockpitSurface)
            .border(1.2.dp, OpelMetallicBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.15f))
                    .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = OpelTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    color = OpelTextMuted,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

/**
 * Sub-Page: Boyut ve Çerçeve Ayarları (Zaman Ayarlı Kırmızı Ambiyans Dahil)
 */
@Composable
private fun SizeAndFrameSettingsView(
    settings: LauncherSettings,
    lang: AppLanguage,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onBack: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OpelCockpitCard,
                        contentColor = OpelTextPrimary
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OpelMetallicBorder),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = AppStrings.back(lang),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = AppStrings.back(lang), fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                    text = AppStrings.catSizeAndFrame(lang).uppercase(),
                    color = OpelTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(OpelCockpitCard)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Kapat",
                    tint = OpelTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. EKRAN KENAR BOŞLUKLARI (ÇERÇEVE AYARI)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OpelCockpitSurface)
                    .border(1.2.dp, OpelPrimaryRed.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = AppStrings.settingPaddingSection(lang).uppercase(),
                    color = OpelPrimaryRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = AppStrings.settingPaddingDesc(lang),
                    color = OpelTextMuted,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Row 1: Alt & Üst Boşluk
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Alt Boşluk
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(OpelCockpitCard)
                            .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = AppStrings.settingBottomOffset(lang).uppercase(), color = OpelPrimaryRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${settings.bottomOffsetDp.roundToInt()} dp", color = OpelTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = settings.bottomOffsetDp,
                            onValueChange = { onUpdateSettings(settings.copy(bottomOffsetDp = it)) },
                            valueRange = 0f..80f,
                            steps = 80,
                            colors = SliderDefaults.colors(
                                thumbColor = OpelPrimaryRed,
                                activeTrackColor = OpelPrimaryRed,
                                inactiveTrackColor = OpelCockpitSurface
                            )
                        )
                    }

                    // Üst Boşluk
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(OpelCockpitCard)
                            .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = AppStrings.settingTopOffset(lang).uppercase(), color = OpelPrimaryRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${settings.topOffsetDp.roundToInt()} dp", color = OpelTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = settings.topOffsetDp,
                            onValueChange = { onUpdateSettings(settings.copy(topOffsetDp = it)) },
                            valueRange = 0f..60f,
                            steps = 60,
                            colors = SliderDefaults.colors(
                                thumbColor = OpelPrimaryRed,
                                activeTrackColor = OpelPrimaryRed,
                                inactiveTrackColor = OpelCockpitSurface
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Row 2: Sol & Sağ Boşluk
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Sol Boşluk
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(OpelCockpitCard)
                            .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = AppStrings.settingLeftOffset(lang).uppercase(), color = OpelPrimaryRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${settings.leftOffsetDp.roundToInt()} dp", color = OpelTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = settings.leftOffsetDp,
                            onValueChange = { onUpdateSettings(settings.copy(leftOffsetDp = it)) },
                            valueRange = 0f..60f,
                            steps = 60,
                            colors = SliderDefaults.colors(
                                thumbColor = OpelPrimaryRed,
                                activeTrackColor = OpelPrimaryRed,
                                inactiveTrackColor = OpelCockpitSurface
                            )
                        )
                    }

                    // Sağ Boşluk
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(OpelCockpitCard)
                            .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = AppStrings.settingRightOffset(lang).uppercase(), color = OpelPrimaryRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${settings.rightOffsetDp.roundToInt()} dp", color = OpelTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = settings.rightOffsetDp,
                            onValueChange = { onUpdateSettings(settings.copy(rightOffsetDp = it)) },
                            valueRange = 0f..60f,
                            steps = 60,
                            colors = SliderDefaults.colors(
                                thumbColor = OpelPrimaryRed,
                                activeTrackColor = OpelPrimaryRed,
                                inactiveTrackColor = OpelCockpitSurface
                            )
                        )
                    }
                }
            }

            // 2. KIRMIZI AMBİYANS PARLAMA SEVİYESİ & ZAMAN AYARI (GÜNDÜZ / GECE)
            val scheduleEnabled = settings.redAmbientScheduleEnabled
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OpelCockpitSurface)
                    .border(1.2.dp, OpelPrimaryRed.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.settingRedAmbient(lang).uppercase(),
                            color = OpelPrimaryRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (scheduleEnabled)
                                AppStrings.settingScheduleDesc(lang)
                            else
                                if (lang == AppLanguage.TURKISH) "Sabit parlaklık ayarı (%0 - %250)" else "Static brightness level (0% - 250%)",
                            color = OpelTextMuted,
                            fontSize = 11.sp
                        )
                    }

                    // Zaman Ayarı Aç/Kapat Butonu
                    Button(
                        onClick = { onUpdateSettings(settings.copy(redAmbientScheduleEnabled = !scheduleEnabled)) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (scheduleEnabled) OpelPrimaryRed else OpelCockpitCard,
                            contentColor = if (scheduleEnabled) Color.White else OpelTextPrimary
                        ),
                        border = if (!scheduleEnabled) androidx.compose.foundation.BorderStroke(1.dp, OpelMetallicBorder) else null,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (scheduleEnabled) (if (lang == AppLanguage.TURKISH) "ZAMANLI: AÇIK" else "SCHEDULED: ON") else (if (lang == AppLanguage.TURKISH) "ZAMAN AYARLA" else "SET SCHEDULE"),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (!scheduleEnabled) {
                    // Tekil Sabit Parlaklık Sliderı
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = if (lang == AppLanguage.TURKISH) "PARLAKLIK SEVİYESİ" else "BRIGHTNESS LEVEL", color = OpelTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${(settings.redAmbientGlowIntensity * 100).roundToInt()} %",
                            color = OpelTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Slider(
                        value = settings.redAmbientGlowIntensity,
                        onValueChange = { onUpdateSettings(settings.copy(redAmbientGlowIntensity = (it * 100).roundToInt() / 100f)) },
                        valueRange = 0.0f..2.5f,
                        steps = 250,
                        colors = SliderDefaults.colors(
                            thumbColor = OpelPrimaryRed,
                            activeTrackColor = OpelPrimaryRed,
                            inactiveTrackColor = OpelCockpitCard
                        )
                    )
                } else {
                    // Zaman Ayarlı Mod: 2 Farklı Saat Aralığı & Yüzde
                    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                    val dayStartHour = settings.redAmbientDayStartHour
                    val dayEndHour = settings.redAmbientDayEndHour
                    val isCurrentlyDay = if (dayStartHour <= dayEndHour) {
                        currentHour in dayStartHour until dayEndHour
                    } else {
                        currentHour >= dayStartHour || currentHour < dayEndHour
                    }

                    // Durum Rozeti
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isCurrentlyDay) Color(0xFF221100) else Color(0xFF1E0A0C))
                            .border(
                                1.dp,
                                if (isCurrentlyDay) Color(0xFFFF9800) else OpelPrimaryRed,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isCurrentlyDay)
                                if (lang == AppLanguage.TURKISH) "GÜNDÜZ MODU AKTİF (Saat $currentHour:00 -> %${(settings.redAmbientDayIntensity * 100).roundToInt()})" else "DAY MODE ACTIVE (Time $currentHour:00 -> ${(settings.redAmbientDayIntensity * 100).roundToInt()}%)"
                            else
                                if (lang == AppLanguage.TURKISH) "GECE MODU AKTİF (Saat $currentHour:00 -> %${(settings.redAmbientNightIntensity * 100).roundToInt()})" else "NIGHT MODE ACTIVE (Time $currentHour:00 -> ${(settings.redAmbientNightIntensity * 100).roundToInt()}%)",
                            color = if (isCurrentlyDay) Color(0xFFFFB74D) else Color(0xFFFF8A80),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Gündüz Saatleri Aralığı
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Başlangıç Saati
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OpelCockpitCard)
                                .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = AppStrings.settingDayStartHour(lang).uppercase(), color = Color(0xFFFF9800), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(text = "${dayStartHour.toString().padStart(2, '0')}:00", color = OpelTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = dayStartHour.toFloat(),
                                onValueChange = { onUpdateSettings(settings.copy(redAmbientDayStartHour = it.roundToInt())) },
                                valueRange = 0f..23f,
                                steps = 23,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFFFF9800),
                                    activeTrackColor = Color(0xFFFF9800),
                                    inactiveTrackColor = OpelCockpitSurface
                                )
                            )
                        }

                        // Bitiş Saati
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OpelCockpitCard)
                                .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = AppStrings.settingDayEndHour(lang).uppercase(), color = Color(0xFFFF9800), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(text = "${dayEndHour.toString().padStart(2, '0')}:00", color = OpelTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = dayEndHour.toFloat(),
                                onValueChange = { onUpdateSettings(settings.copy(redAmbientDayEndHour = it.roundToInt())) },
                                valueRange = 0f..23f,
                                steps = 23,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFFFF9800),
                                    activeTrackColor = Color(0xFFFF9800),
                                    inactiveTrackColor = OpelCockpitSurface
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Parlaklık Seviyeleri (Gündüz vs Gece)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Gündüz Parlaklığı
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OpelCockpitCard)
                                .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = AppStrings.settingDayIntensity(lang).uppercase(), color = Color(0xFFFF9800), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(text = "${(settings.redAmbientDayIntensity * 100).roundToInt()} %", color = OpelTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = settings.redAmbientDayIntensity,
                                onValueChange = { onUpdateSettings(settings.copy(redAmbientDayIntensity = (it * 100).roundToInt() / 100f)) },
                                valueRange = 0f..2.5f,
                                steps = 250,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFFFF9800),
                                    activeTrackColor = Color(0xFFFF9800),
                                    inactiveTrackColor = OpelCockpitSurface
                                )
                            )
                        }

                        // Gece Parlaklığı
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OpelCockpitCard)
                                .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = AppStrings.settingNightIntensity(lang).uppercase(), color = OpelPrimaryRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(text = "${(settings.redAmbientNightIntensity * 100).roundToInt()} %", color = OpelTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = settings.redAmbientNightIntensity,
                                onValueChange = { onUpdateSettings(settings.copy(redAmbientNightIntensity = (it * 100).roundToInt() / 100f)) },
                                valueRange = 0f..2.5f,
                                steps = 250,
                                colors = SliderDefaults.colors(
                                    thumbColor = OpelPrimaryRed,
                                    activeTrackColor = OpelPrimaryRed,
                                    inactiveTrackColor = OpelCockpitSurface
                                )
                            )
                        }
                    }
                }
            }

            // 2.5 MERKEZ GÖSTERGE MODU SEÇİCİSİ
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OpelCockpitSurface)
                    .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = AppStrings.settingCenterMode(lang).uppercase(),
                    color = OpelPrimaryRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CenterDisplayMode.values().forEach { mode ->
                        val isSelected = (settings.centerDisplayMode == mode)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFF221111) else OpelCockpitCard)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) OpelPrimaryRed else OpelMetallicBorder,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onUpdateSettings(settings.copy(centerDisplayMode = mode)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.getLabel(lang),
                                color = if (isSelected) OpelPrimaryRed else OpelTextPrimary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2.6 GPS BEKLEME EKRANI (Yalnızca Merkez Bileşen Hız Göstergesiyken Görünür)
            if (settings.centerDisplayMode == CenterDisplayMode.DIGITAL_SPEEDOMETER ||
                settings.centerDisplayMode == CenterDisplayMode.ANALOG_SPEEDOMETER
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(OpelCockpitSurface)
                        .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = AppStrings.settingGpsWaitWidget(lang).uppercase(),
                        color = OpelPrimaryRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = AppStrings.settingGpsWaitWidgetDesc(lang),
                        color = OpelTextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CenterWaitWidget.values().forEach { waitWidget ->
                            val isSelected = (settings.centerWaitWidget == waitWidget)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFF221111) else OpelCockpitCard)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) OpelPrimaryRed else OpelMetallicBorder,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onUpdateSettings(settings.copy(centerWaitWidget = waitWidget)) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = waitWidget.getLabel(lang),
                                    color = if (isSelected) OpelPrimaryRed else OpelTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // 3. ORTADAKİ GÖSTERGE BOYUTU (140dp - 240dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OpelCockpitSurface)
                    .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.settingLogoSize(lang).uppercase(),
                        color = OpelPrimaryRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${settings.centerLogoSize.roundToInt()} dp",
                        color = OpelTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Slider(
                    value = settings.centerLogoSize,
                    onValueChange = { onUpdateSettings(settings.copy(centerLogoSize = it)) },
                    valueRange = 140f..240f,
                    steps = 20,
                    colors = SliderDefaults.colors(
                        thumbColor = OpelPrimaryRed,
                        activeTrackColor = OpelPrimaryRed,
                        inactiveTrackColor = OpelCockpitCard
                    )
                )
            }

            // 4. YAN MENÜLER: YAZI BOYUTU VE DİKEY GENİŞLEME
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OpelCockpitSurface)
                    .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = if (lang == AppLanguage.TURKISH) "YAN MENÜLER: YAZI BOYUTU VE DİKEY GENİŞLEME" else "SIDE MENUS: TEXT SIZE & ROW HEIGHT",
                    color = OpelPrimaryRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Yazı Boyutu (11sp - 22sp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(OpelCockpitCard)
                            .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = AppStrings.settingMenuTextSize(lang).uppercase(), color = OpelPrimaryRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${settings.menuTextSizeSp.roundToInt()} sp", color = OpelTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = settings.menuTextSizeSp,
                            onValueChange = { onUpdateSettings(settings.copy(menuTextSizeSp = it)) },
                            valueRange = 11f..22f,
                            steps = 11,
                            colors = SliderDefaults.colors(
                                thumbColor = OpelPrimaryRed,
                                activeTrackColor = OpelPrimaryRed,
                                inactiveTrackColor = OpelCockpitSurface
                            )
                        )
                    }

                    // Dikey Genişleme (40dp - 75dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(OpelCockpitCard)
                            .border(1.dp, OpelMetallicBorder, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = AppStrings.settingMenuItemHeight(lang).uppercase(), color = OpelPrimaryRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${settings.menuItemHeightDp.roundToInt()} dp", color = OpelTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = settings.menuItemHeightDp,
                            onValueChange = { onUpdateSettings(settings.copy(menuItemHeightDp = it)) },
                            valueRange = 40f..75f,
                            steps = 35,
                            colors = SliderDefaults.colors(
                                thumbColor = OpelPrimaryRed,
                                activeTrackColor = OpelPrimaryRed,
                                inactiveTrackColor = OpelCockpitSurface
                            )
                        )
                    }
                }
            }

            // 5. YAN MENÜ İKON VE LOGO BOYUTU (18dp - 32dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OpelCockpitSurface)
                    .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.settingMenuIconSize(lang).uppercase(),
                        color = OpelPrimaryRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${settings.menuIconSize.roundToInt()} dp",
                        color = OpelTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Slider(
                    value = settings.menuIconSize,
                    onValueChange = { onUpdateSettings(settings.copy(menuIconSize = it)) },
                    valueRange = 18f..32f,
                    steps = 14,
                    colors = SliderDefaults.colors(
                        thumbColor = OpelPrimaryRed,
                        activeTrackColor = OpelPrimaryRed,
                        inactiveTrackColor = OpelCockpitCard
                    )
                )
            }

            // 6. ALT MEDYA VE KONTROL BARI BOYUTU (60dp - 110dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OpelCockpitSurface)
                    .border(1.2.dp, OpelPrimaryRed.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = AppStrings.settingBottomBarHeight(lang).uppercase(),
                            color = OpelPrimaryRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (lang == AppLanguage.TURKISH) "Alt bar yüksekliği, şarkı yazıları ve butonların büyüklüğü" else "Bottom bar height, song info and control button sizing",
                            color = OpelTextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = "${settings.bottomBarHeightDp.roundToInt()} dp",
                        color = OpelTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Slider(
                    value = settings.bottomBarHeightDp,
                    onValueChange = { onUpdateSettings(settings.copy(bottomBarHeightDp = it)) },
                    valueRange = 60f..110f,
                    steps = 25,
                    colors = SliderDefaults.colors(
                        thumbColor = OpelPrimaryRed,
                        activeTrackColor = OpelPrimaryRed,
                        inactiveTrackColor = OpelCockpitCard
                    )
                )
            }

            // 7. YAZI TİPİ (FONT)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OpelCockpitSurface)
                    .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = AppStrings.settingFontFamily(lang).uppercase(),
                    color = OpelPrimaryRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LauncherFontFamily.values().forEach { font ->
                        val isSelected = (settings.fontFamily == font)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFF221111) else OpelCockpitCard)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) OpelPrimaryRed else OpelMetallicBorder,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onUpdateSettings(settings.copy(fontFamily = font)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = font.label,
                                color = if (isSelected) OpelPrimaryRed else OpelTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = when (font) {
                                    LauncherFontFamily.MODERN_SANS -> FontFamily.SansSerif
                                    LauncherFontFamily.DIGITAL_TECH -> FontFamily.Monospace
                                    LauncherFontFamily.CLASSIC_SERIF -> FontFamily.Serif
                                }
                            )
                        }
                    }
                }
            }

            // 8. GENEL ARAYÜZ ÖLÇEĞİ (80% - 120%)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OpelCockpitSurface)
                    .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.settingUiScale(lang).uppercase(),
                        color = OpelPrimaryRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${settings.uiScalePercent} %",
                        color = OpelTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Slider(
                    value = settings.uiScalePercent.toFloat(),
                    onValueChange = { onUpdateSettings(settings.copy(uiScalePercent = it.roundToInt())) },
                    valueRange = 80f..120f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = OpelPrimaryRed,
                        activeTrackColor = OpelPrimaryRed,
                        inactiveTrackColor = OpelCockpitCard
                    )
                )
            }
        }
    }
}

/**
 * Sub-Page: İzinler
 */
@Composable
private fun PermissionsSettingsView(
    lang: AppLanguage,
    isNotificationAccessGranted: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onBack: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isDefaultLauncher by remember {
        mutableStateOf(checkIsDefaultLauncher(context))
    }
    var isLocationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isLocationGranted = granted
        SpeedProvider.refresh(context)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefaultLauncher = checkIsDefaultLauncher(context)
                isLocationGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                SpeedProvider.refresh(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val openDefaultHomeSettings = {
        try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS)
            context.startActivity(intent)
        } catch (e: Exception) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                context.startActivity(intent)
            } catch (e2: Exception) {
                context.startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OpelCockpitCard,
                        contentColor = OpelTextPrimary
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OpelMetallicBorder),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = AppStrings.back(lang),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = AppStrings.back(lang), fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                    text = AppStrings.catPermissions(lang).uppercase(),
                    color = OpelTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(OpelCockpitCard)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close",
                    tint = OpelTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. VARSAYILAN TEMA (BAŞLATICI) KONTROLÜ
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isDefaultLauncher) Color(0xFF0D140E) else Color(0xFF1F0B0D))
                    .border(
                        1.2.dp,
                        if (isDefaultLauncher) Color(0xFF2E7D32) else OpelPrimaryRed,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { openDefaultHomeSettings() }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = AppStrings.permDefaultLauncherTitle(lang),
                                color = if (isDefaultLauncher) Color(0xFF81C784) else OpelPrimaryRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isDefaultLauncher) AppStrings.permDefaultLauncherBadgeGranted(lang) else AppStrings.permDefaultLauncherBadgeDenied(lang),
                                color = if (isDefaultLauncher) Color(0xFF4CAF50) else OpelPrimaryRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isDefaultLauncher)
                                AppStrings.permDefaultLauncherDescGranted(lang)
                            else
                                AppStrings.permDefaultLauncherDescDenied(lang),
                            color = OpelTextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = openDefaultHomeSettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDefaultLauncher) OpelCockpitCard else OpelPrimaryRed,
                            contentColor = if (isDefaultLauncher) OpelTextPrimary else Color.White
                        ),
                        border = if (isDefaultLauncher) androidx.compose.foundation.BorderStroke(1.dp, OpelMetallicBorder) else null,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isDefaultLauncher) AppStrings.btnOpenSettings(lang) else AppStrings.btnSetDefault(lang),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 2. BLUETOOTH & MEDYA BİLGİ ERİŞİMİ
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isNotificationAccessGranted) Color(0xFF0D140E) else Color(0xFF1F0B0D))
                    .border(
                        1.2.dp,
                        if (isNotificationAccessGranted) Color(0xFF2E7D32) else OpelPrimaryRed,
                        RoundedCornerShape(10.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = AppStrings.permBluetoothTitle(lang),
                                color = if (isNotificationAccessGranted) Color(0xFF81C784) else OpelPrimaryRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isNotificationAccessGranted) AppStrings.permBadgeOn(lang) else AppStrings.permBadgeOff(lang),
                                color = if (isNotificationAccessGranted) Color(0xFF4CAF50) else OpelPrimaryRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isNotificationAccessGranted)
                                AppStrings.permBluetoothDescGranted(lang)
                            else
                                AppStrings.permBluetoothDescDenied(lang),
                            color = OpelTextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = onOpenNotificationSettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isNotificationAccessGranted) OpelCockpitCard else OpelPrimaryRed,
                            contentColor = if (isNotificationAccessGranted) OpelTextPrimary else Color.White
                        ),
                        border = if (isNotificationAccessGranted) androidx.compose.foundation.BorderStroke(1.dp, OpelMetallicBorder) else null,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isNotificationAccessGranted) AppStrings.btnOpenSettings(lang) else AppStrings.btnGrantPermission(lang),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3. KONUM / GPS HIZ ERİŞİMİ
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isLocationGranted) Color(0xFF0D140E) else Color(0xFF1F0B0D))
                    .border(
                        1.2.dp,
                        if (isLocationGranted) Color(0xFF2E7D32) else OpelPrimaryRed,
                        RoundedCornerShape(10.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = AppStrings.permLocationTitle(lang),
                                color = if (isLocationGranted) Color(0xFF81C784) else OpelPrimaryRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isLocationGranted) AppStrings.permBadgeOn(lang) else AppStrings.permBadgeOff(lang),
                                color = if (isLocationGranted) Color(0xFF4CAF50) else OpelPrimaryRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isLocationGranted)
                                AppStrings.permLocationDescGranted(lang)
                            else
                                AppStrings.permLocationDescDenied(lang),
                            color = OpelTextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (isLocationGranted) {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                                try { context.startActivity(intent) } catch (_: Exception) {}
                            } else {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLocationGranted) OpelCockpitCard else OpelPrimaryRed,
                            contentColor = if (isLocationGranted) OpelTextPrimary else Color.White
                        ),
                        border = if (isLocationGranted) androidx.compose.foundation.BorderStroke(1.dp, OpelMetallicBorder) else null,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isLocationGranted) AppStrings.btnOpenSettings(lang) else AppStrings.btnGrantPermission(lang),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 4. AÇILIŞTA OTOMATİK ÖNE GEL (OVERLAY İZNİ)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(OpelCockpitSurface)
                    .border(1.dp, OpelMetallicBorder, RoundedCornerShape(10.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.permOverlayTitle(lang),
                            color = OpelTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AppStrings.permOverlayDesc(lang),
                            color = OpelTextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = onOpenOverlaySettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OpelCockpitCard,
                            contentColor = OpelTextPrimary
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OpelMetallicBorder),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = AppStrings.btnOpenSettings(lang),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun checkIsDefaultLauncher(context: Context): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        val defaultPackage = resolveInfo?.activityInfo?.packageName
        defaultPackage == context.packageName
    } catch (e: Exception) {
        false
    }
}
