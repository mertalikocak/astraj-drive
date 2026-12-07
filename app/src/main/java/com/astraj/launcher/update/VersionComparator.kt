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

internal data class ApkAssetCandidate(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long
)

/**
 * Selects the matching `.apk` asset for the running build type ([preferDebug]).
 */
internal fun selectApkAsset(
    candidates: List<ApkAssetCandidate>,
    preferDebug: Boolean
): ApkAssetCandidate? {
    val validApks = candidates.filter {
        it.name.endsWith(".apk", ignoreCase = true) && it.downloadUrl.isNotBlank()
    }
    if (validApks.isEmpty()) return null

    return if (preferDebug) {
        validApks.firstOrNull { it.name.contains("debug", ignoreCase = true) }
            ?: validApks.first()
    } else {
        validApks.firstOrNull { !it.name.contains("debug", ignoreCase = true) }
            ?: validApks.first()
    }
}

/**
 * Parses the GitHub `/releases/latest` JSON payload into [ReleaseInfo], or returns null
 * if the JSON is invalid or contains no `.apk` asset.
 */
fun parseLatestReleaseJson(jsonText: String, preferDebug: Boolean = false): ReleaseInfo? {
    return try {
        val root = JSONObject(jsonText)
        val tagName = root.optString("tag_name", "").trim()
        if (tagName.isEmpty()) return null

        val releaseNotes = root.optString("body", "").trim()
        val publishedAt = root.optString("published_at", "").trim()
        val assets = root.optJSONArray("assets") ?: return null

        val candidates = buildList {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                add(
                    ApkAssetCandidate(
                        name = asset.optString("name", "").trim(),
                        downloadUrl = asset.optString("browser_download_url", "").trim(),
                        sizeBytes = asset.optLong("size", 0L)
                    )
                )
            }
        }

        val selected = selectApkAsset(candidates, preferDebug) ?: return null
        val versionName = VersionComparator.normalize(tagName).ifBlank { tagName }
        ReleaseInfo(
            tagName = tagName,
            versionName = versionName,
            releaseNotes = releaseNotes,
            apkDownloadUrl = selected.downloadUrl,
            apkFileName = selected.name,
            apkSizeBytes = selected.sizeBytes,
            publishedAt = publishedAt
        )
    } catch (_: Exception) {
        null
    }
}
