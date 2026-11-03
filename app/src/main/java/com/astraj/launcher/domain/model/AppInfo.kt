package com.astraj.launcher.domain.model

import android.graphics.drawable.Drawable

/**
 * Representation of an installed launchable application.
 */
data class AppInfo(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: Drawable? = null,
    val isSystemApp: Boolean = false
)

