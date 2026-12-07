package com.astraj.launcher.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun `normalize strips prefix and prerelease suffixes`() {
        assertEquals("1.0.0", VersionComparator.normalize("v1.0.0"))
        assertEquals("1.2.3", VersionComparator.normalize(" V1.2.3-beta.1 "))
        assertEquals("2.0.1", VersionComparator.normalize("v2.0.1+build42"))
    }

    @Test
    fun `isNewer detects patch minor and major bumps`() {
        assertTrue(VersionComparator.isNewer("v1.0.1", "1.0.0"))
        assertTrue(VersionComparator.isNewer("v1.1.0", "1.0.9"))
        assertTrue(VersionComparator.isNewer("v2.0.0", "1.9.9"))
        assertTrue(VersionComparator.isNewer("v1.0.10", "1.0.2"))
        assertTrue(VersionComparator.isNewer("1.0.0.1", "1.0.0"))
    }

    @Test
    fun `isNewer returns false for equal or older versions`() {
        assertFalse(VersionComparator.isNewer("v1.0.0", "1.0.0"))
        assertFalse(VersionComparator.isNewer("1.0", "1.0.0"))
        assertFalse(VersionComparator.isNewer("v0.9.9", "1.0.0"))
        assertFalse(VersionComparator.isNewer("v1.0.2", "1.0.10"))
        assertFalse(VersionComparator.isNewer("", "1.0.0"))
    }

    @Test
    fun `selectApkAsset picks release or debug matching preferDebug`() {
        val candidates = listOf(
            ApkAssetCandidate("AstraJDrive-v1.0.0-debug.apk", "https://example.com/debug.apk", 100L),
            ApkAssetCandidate("AstraJDrive-v1.0.0.apk", "https://example.com/release.apk", 90L)
        )

        val releasePick = selectApkAsset(candidates, preferDebug = false)
        assertEquals("AstraJDrive-v1.0.0.apk", releasePick?.name)

        val debugPick = selectApkAsset(candidates, preferDebug = true)
        assertEquals("AstraJDrive-v1.0.0-debug.apk", debugPick?.name)
    }
}
