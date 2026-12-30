package com.rafyvitto.materialboardplus

import com.rafyvitto.materialboardplus.update.GitHubReleaseInfo
import com.rafyvitto.materialboardplus.update.GitHubReleaseUpdateMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubUpdateCheckerTest {

    @Test
    fun versionComparison_handlesPrefixesMultiDigitSegmentsAndPrereleases() {
        assertTrue(GitHubReleaseUpdateMath.isUpdateAvailable("0.1.0-alpha", "v0.1.1-alpha"))
        assertTrue(GitHubReleaseUpdateMath.isUpdateAvailable("0.1.0-alpha", "v0.1.0"))
        assertTrue(GitHubReleaseUpdateMath.isUpdateAvailable("0.1.9", "v0.1.10"))
        assertTrue(GitHubReleaseUpdateMath.isUpdateAvailable("1.6", "v1.6.9"))

        assertFalse(GitHubReleaseUpdateMath.isUpdateAvailable("0.1.0-alpha", "v0.1.0-alpha"))
        assertFalse(GitHubReleaseUpdateMath.isUpdateAvailable("v0.1.0", "0.1.0"))
        assertFalse(GitHubReleaseUpdateMath.isUpdateAvailable("0.2.0", "v0.2.0-beta1"))
        assertFalse(GitHubReleaseUpdateMath.isUpdateAvailable("0.3.0", "v0.1.9"))
        assertFalse(GitHubReleaseUpdateMath.isUpdateAvailable("0.1.0", ""))
    }

    @Test
    fun updateUrls_pointAtMaterialBoardPlusRepository() {
        assertEquals(
            "https://api.github.com/repos/rafyvitto/MaterialBoardPlus/releases?per_page=10",
            GitHubReleaseUpdateMath.RELEASES_API_URL,
        )
        assertEquals(
            "https://github.com/rafyvitto/MaterialBoardPlus/releases",
            GitHubReleaseUpdateMath.RELEASES_PAGE_URL,
        )
    }

    @Test
    fun parseReleaseJson_handlesArraySkippingDraftsAndPrefersMaterialBoardPlusApk() {
        val json = """
            [
              {
                "tag_name": "v0.1.2-draft",
                "draft": true,
                "prerelease": true,
                "assets": []
              },
              {
                "tag_name": "v0.1.1-alpha",
                "name": "MaterialBoard+ v0.1.1-alpha",
                "body": "Added in-app GitHub updater.",
                "html_url": "https://github.com/rafyvitto/MaterialBoardPlus/releases/tag/v0.1.1-alpha",
                "published_at": "2026-12-29T22:00:00Z",
                "draft": false,
                "prerelease": true,
                "assets": [
                  {
                    "name": "other.apk",
                    "size": 1000,
                    "browser_download_url": "https://example.com/other.apk"
                  },
                  {
                    "name": "MaterialBoardPlus-v0.1.1-alpha.apk",
                    "size": 4243168,
                    "browser_download_url": "https://github.com/rafyvitto/MaterialBoardPlus/releases/download/v0.1.1-alpha/MaterialBoardPlus-v0.1.1-alpha.apk"
                  }
                ]
              }
            ]
        """.trimIndent()

        val parsed = GitHubReleaseUpdateMath.parseReleaseJson(json)
        assertNotNull(parsed)
        parsed!!
        assertEquals("v0.1.1-alpha", parsed.tagName)
        assertTrue(parsed.isPrerelease)
        assertEquals("MaterialBoardPlus-v0.1.1-alpha.apk", parsed.apkAssetName)
        assertEquals(4243168L, parsed.apkSizeBytes)
        assertEquals("4.0 MB", GitHubReleaseUpdateMath.formatAssetSize(parsed.apkSizeBytes))
        assertEquals("2026-12-29", GitHubReleaseUpdateMath.formatPublishedDate(parsed.publishedAt))
    }

    @Test
    fun resolveDownloadUrl_fallsBackToHttpsHtmlUrlAndRejectsInsecureUrls() {
        val noApk = GitHubReleaseInfo(
            tagName = "v0.1.1-alpha",
            releaseName = "v0.1.1-alpha",
            body = "",
            htmlUrl = "https://github.com/rafyvitto/MaterialBoardPlus/releases/tag/v0.1.1-alpha",
            apkDownloadUrl = null,
            apkAssetName = null,
            apkSizeBytes = null,
            publishedAt = null,
        )
        assertEquals(
            "https://github.com/rafyvitto/MaterialBoardPlus/releases/tag/v0.1.1-alpha",
            GitHubReleaseUpdateMath.resolveDownloadUrl(noApk),
        )

        val insecureJson = """
            {
              "tag_name": "v0.1.1-alpha",
              "html_url": "http://insecure.example.com/release",
              "assets": [
                {
                  "name": "MaterialBoardPlus-v0.1.1-alpha.apk",
                  "browser_download_url": "javascript:alert(1)"
                }
              ]
            }
        """.trimIndent()
        val parsed = GitHubReleaseUpdateMath.parseReleaseJson(insecureJson)!!
        assertNull(parsed.apkDownloadUrl)
        assertEquals(GitHubReleaseUpdateMath.RELEASES_PAGE_URL, parsed.htmlUrl)
        assertEquals(
            GitHubReleaseUpdateMath.RELEASES_PAGE_URL,
            GitHubReleaseUpdateMath.resolveDownloadUrl(parsed),
        )
        assertNull(GitHubReleaseUpdateMath.parseReleaseJson("{bad json"))
        assertNull(GitHubReleaseUpdateMath.parseReleaseJson("""{"tag_name": ""}"""))
    }

    @Test
    fun autoCheckThrottle_respectsIntervalAndClockSkew() {
        val interval = GitHubReleaseUpdateMath.AUTO_CHECK_INTERVAL_MS
        assertTrue(GitHubReleaseUpdateMath.shouldAutoCheck(lastCheckedAtMs = 0L, nowMs = 1_000L))
        assertFalse(GitHubReleaseUpdateMath.shouldAutoCheck(lastCheckedAtMs = 10_000L, nowMs = 10_000L + interval - 1L))
        assertTrue(GitHubReleaseUpdateMath.shouldAutoCheck(lastCheckedAtMs = 10_000L, nowMs = 10_000L + interval))
        assertTrue(GitHubReleaseUpdateMath.shouldAutoCheck(lastCheckedAtMs = 50_000L, nowMs = 10_000L))
    }

    @Test
    fun updateDialogVisibility_respectsSkippedAndSessionDismissedVersions() {
        assertTrue(
            GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                availableTag = "v0.1.1-alpha",
                skippedTag = null,
                sessionDismissedTag = null,
            ),
        )
        assertFalse(
            GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                availableTag = "v0.1.1-alpha",
                skippedTag = "0.1.1-alpha",
                sessionDismissedTag = null,
            ),
        )
        assertFalse(
            GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                availableTag = "v0.1.1-alpha",
                skippedTag = null,
                sessionDismissedTag = "V0.1.1-alpha",
            ),
        )
        assertTrue(
            GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                availableTag = "v0.1.2-alpha",
                skippedTag = "v0.1.1-alpha",
                sessionDismissedTag = "v0.1.1-alpha",
            ),
        )
        assertFalse(
            GitHubReleaseUpdateMath.shouldShowUpdateDialog(
                availableTag = "   ",
                skippedTag = null,
                sessionDismissedTag = null,
            ),
        )
    }

    @Test
    fun sanitizeApkFileName_andDownloadFraction_handleEdgeCases() {
        assertEquals(
            "MaterialBoardPlus-v0.1.1-alpha.apk",
            GitHubReleaseUpdateMath.sanitizeApkFileName("MaterialBoardPlus-v0.1.1-alpha.apk", "v0.1.1-alpha"),
        )
        assertEquals(
            "evil.apk",
            GitHubReleaseUpdateMath.sanitizeApkFileName("../../etc/evil.apk", "v0.1.1-alpha"),
        )
        assertEquals(
            "MaterialBoardPlus-v0.1.1-alpha.apk",
            GitHubReleaseUpdateMath.sanitizeApkFileName(null, "v0.1.1-alpha"),
        )
        assertEquals(
            "custom_build.apk",
            GitHubReleaseUpdateMath.sanitizeApkFileName("custom build", "v0.1.1-alpha"),
        )

        assertNull(GitHubReleaseUpdateMath.downloadFraction(downloadedBytes = 1024L, totalBytes = -1L))
        assertNull(GitHubReleaseUpdateMath.downloadFraction(downloadedBytes = 1024L, totalBytes = 0L))
        assertEquals(0.5f, GitHubReleaseUpdateMath.downloadFraction(500L, 1000L)!!, 0.001f)
        assertEquals(1.0f, GitHubReleaseUpdateMath.downloadFraction(2000L, 1000L)!!, 0.001f)
    }
}
