package com.astraj.launcher.update

import org.json.JSONObject

/**
 * Semantic version comparison and GitHub Release JSON parsing utilities.
 */
object VersionComparator {

    /**
     * Strips leading 'v'/'V', whitespace, and any '-prerelease' or '+build' suffixes.
     */
    fun normalize(version: String): String {
        val trimmed = version.trim()
        val withoutPrefix = if (trimmed.startsWith("v", ignoreCase = true)) {
            trimmed.substring(1)
        } else {
            trimmed
        }
        return withoutPrefix
            .substringBefore('-')
            .substringBefore('+')
            .trim()
    }

    /**
     * Returns true iff [remoteVersion] is strictly newer than [currentVersion].
     */
    fun isNewer(remoteVersion: String, currentVersion: String): Boolean {
        val remoteParts = normalize(remoteVersion)
            .split('.')
            .filter { it.isNotEmpty() }
            .map { it.toIntOrNull() ?: 0 }
        val currentParts = normalize(currentVersion)
            .split('.')
            .filter { it.isNotEmpty() }
            .map { it.toIntOrNull() ?: 0 }

        if (remoteParts.isEmpty()) return false

        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val remote = remoteParts.getOrElse(i) { 0 }
            val current = currentParts.getOrElse(i) { 0 }
            if (remote != current) {
                return remote > current
            }
        }
        return false
    }
}

/**
 * Parses the GitHub `/releases/latest` JSON payload into [ReleaseInfo], or returns null
 * if the JSON is invalid or contains no `.apk` asset.
 */
fun parseLatestReleaseJson(jsonText: String): ReleaseInfo? {
    return try {
        val root = JSONObject(jsonText)
        val tagName = root.optString("tag_name", "").trim()
        if (tagName.isEmpty()) return null

        val releaseNotes = root.optString("body", "").trim()
        val publishedAt = root.optString("published_at", "").trim()
        val assets = root.optJSONArray("assets") ?: return null

        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "").trim()
            val downloadUrl = asset.optString("browser_download_url", "").trim()
            if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotEmpty()) {
                val versionName = VersionComparator.normalize(tagName).ifBlank { tagName }
                return ReleaseInfo(
                    tagName = tagName,
                    versionName = versionName,
                    releaseNotes = releaseNotes,
                    apkDownloadUrl = downloadUrl,
                    apkFileName = name,
                    apkSizeBytes = asset.optLong("size", 0L),
                    publishedAt = publishedAt
                )
            }
        }
        null
    } catch (_: Exception) {
        null
    }
}
