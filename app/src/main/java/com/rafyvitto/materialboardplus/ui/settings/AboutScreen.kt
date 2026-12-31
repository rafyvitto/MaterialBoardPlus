package com.rafyvitto.materialboardplus.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.rafyvitto.materialboardplus.R
import com.rafyvitto.materialboardplus.ui.components.InAppUpdateActionBlock
import com.rafyvitto.materialboardplus.ui.components.PageScaffold
import com.rafyvitto.materialboardplus.ui.components.openUnknownAppsPermission
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveButton
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveButtonSize
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveButtonVariant
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveHeroBadge
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveLoadingIndicator
import com.rafyvitto.materialboardplus.ui.theme.LocalGlass
import com.rafyvitto.materialboardplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.materialboardplus.ui.theme.glassBorder
import com.rafyvitto.materialboardplus.ui.theme.glassSheen
import com.rafyvitto.materialboardplus.update.GitHubReleaseInfo
import com.rafyvitto.materialboardplus.update.GitHubReleaseUpdateMath
import com.rafyvitto.materialboardplus.update.GitHubUpdateManager
import com.rafyvitto.materialboardplus.update.InAppInstallStage
import com.rafyvitto.materialboardplus.update.ReleaseUpdateStatus

private const val REPO_OWNER = "rafyvitto"
private const val REPO_NAME = "MaterialBoardPlus"
private const val REPO_URL = "https://github.com/$REPO_OWNER/$REPO_NAME"
private const val ISSUES_URL = "$REPO_URL/issues"
private const val KOFI_URL = "https://ko-fi.com/rafyvitto"

/**
 * About page matching PhoneMaterial+ & LauncherMaterialPlus: developer hero card, shared live
 * in-app GitHub Releases updater card, Ko-fi support card, and Credits sub-page link.
 */
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onOpenCredits: () -> Unit,
    onOpenWelcome: () -> Unit = {},
) {
    PageScaffold(title = "About", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AboutContent(
                onOpenCredits = onOpenCredits,
                onOpenWelcome = onOpenWelcome,
            )
        }
    }
}

@Composable
internal fun AboutContent(
    onOpenCredits: () -> Unit,
    onOpenWelcome: () -> Unit = {},
) {
    val context = LocalContext.current
    val versionName = remember(context) { GitHubUpdateManager.installedVersion(context) }
    val updateState by GitHubUpdateManager.state.collectAsState()

    LaunchedEffect(versionName) {
        if (updateState.status is ReleaseUpdateStatus.Idle) {
            GitHubUpdateManager.checkNow(context, versionName, forceRefresh = false)
        }
    }

    DeveloperCard(versionName)
    UpdateCard(
        versionName = versionName,
        status = updateState.status,
        installStage = updateState.installStage,
        onCheck = { force -> GitHubUpdateManager.checkNow(context, versionName, forceRefresh = force) },
        onStartUpdate = { release -> GitHubUpdateManager.startUpdate(context, release) },
        onCancelDownload = { GitHubUpdateManager.cancelDownload() },
        onRequestInstallPermission = { openUnknownAppsPermission(context) },
    )
    SupportCard()
    WelcomeGuideEntryCard(onClick = onOpenWelcome)
    CreditsEntryCard(onClick = onOpenCredits)
}

/** Credits sub-page: open-source libraries, design systems, word lists, and license. */
@Composable
fun CreditsScreen(onBack: () -> Unit) {
    PageScaffold(title = "Credits", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "MaterialBoard+ stands on the shoulders of these projects. Tap one to open it. Each keeps its own license.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 4.dp),
            )
            CREDITS.forEach { CreditCard(it) }
        }
    }
}

// ---- Developer & GitHub -----------------------------------------------------------------------

@Composable
private fun DeveloperCard(versionName: String) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    AboutCard(shape = RoundedCornerShape(24.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AppAvatar(onClick = { openUrl(context, REPO_URL) })
            Spacer(Modifier.size(4.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("by $REPO_OWNER • v$versionName", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            Text(
                "A private Material 3 Expressive keyboard with English & Spanish correction. Typing and clipboard data stay on-device; internet is used only for GitHub updates.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Surface(shape = RoundedCornerShape(50), color = cs.tertiaryContainer, contentColor = cs.onTertiaryContainer) {
                Text(
                    "Early alpha • on-device typing",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.size(6.dp))
            ExpressiveButton(
                onClick = { openUrl(context, REPO_URL) },
                variant = ExpressiveButtonVariant.TONAL,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "GitHub • $REPO_OWNER/$REPO_NAME",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            }
            ExpressiveButton(
                onClick = { openUrl(context, ISSUES_URL) },
                variant = ExpressiveButtonVariant.OUTLINED,
                size = ExpressiveButtonSize.S,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.BugReport, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Report a bug or request a feature")
            }
        }
    }
}

/** Displays the installed launcher icon without any network call. */
@Composable
private fun AppAvatar(onClick: () -> Unit) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val iconBitmap = remember(context) {
        runCatching {
            context.packageManager.getApplicationIcon(context.applicationInfo)
                .toBitmap(width = 192, height = 192)
                .asImageBitmap()
        }.getOrNull()
    }
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .border(2.dp, cs.primary, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(76.dp),
            )
        } else {
            ExpressiveHeroBadge(icon = Icons.Filled.Code, size = 76.dp, iconSize = 32.dp, shape = CircleShape)
        }
    }
}

// ---- App Updates ------------------------------------------------------------------------------

@Composable
private fun UpdateCard(
    versionName: String,
    status: ReleaseUpdateStatus,
    installStage: InAppInstallStage,
    onCheck: (force: Boolean) -> Unit,
    onStartUpdate: (GitHubReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onRequestInstallPermission: () -> Unit,
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val available = status is ReleaseUpdateStatus.UpdateAvailable
    AboutCard(
        shape = RoundedCornerShape(24.dp),
        color = if (available) cs.primaryContainer.copy(alpha = 0.36f) else cs.surfaceContainerLow,
        borderWidth = if (available) 1.25f else 1f,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(18.dp).animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedContent(status::class, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "updateBadge") { kind ->
                    when (kind) {
                        ReleaseUpdateStatus.Checking::class -> Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            ExpressiveLoadingIndicator(size = 44.dp)
                        }
                        ReleaseUpdateStatus.UpdateAvailable::class -> ExpressiveHeroBadge(
                            Icons.Filled.NewReleases,
                            size = 48.dp,
                            shape = M3ExpressivePolygons.Sunny,
                        )
                        ReleaseUpdateStatus.UpToDate::class -> ExpressiveHeroBadge(
                            Icons.Filled.CheckCircle,
                            size = 48.dp,
                            shape = M3ExpressivePolygons.Clover4Leaf,
                            containerColor = cs.secondaryContainer,
                            contentColor = cs.onSecondaryContainer,
                        )
                        ReleaseUpdateStatus.Error::class -> ExpressiveHeroBadge(
                            Icons.Filled.ErrorOutline,
                            size = 48.dp,
                            containerColor = cs.errorContainer,
                            contentColor = cs.onErrorContainer,
                        )
                        else -> ExpressiveHeroBadge(Icons.Filled.SystemUpdate, size = 48.dp)
                    }
                }
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text(updateTitle(status), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        updateSubtitle(versionName, status),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (status is ReleaseUpdateStatus.Error) cs.error else cs.onSurfaceVariant,
                    )
                }
            }

            if (status is ReleaseUpdateStatus.UpdateAvailable) {
                ReleaseNotes(status.release)
                InAppUpdateActionBlock(
                    release = status.release,
                    installStage = installStage,
                    onStartUpdate = { onStartUpdate(status.release) },
                    onCancelDownload = onCancelDownload,
                    onRequestInstallPermission = onRequestInstallPermission,
                    onOpenUrl = { url -> openUrl(context, url) },
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    when (status) {
                        is ReleaseUpdateStatus.UpToDate -> {
                            ExpressiveButton(
                                onClick = { onCheck(true) },
                                variant = ExpressiveButtonVariant.TONAL,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Check again", maxLines = 1)
                            }
                            ExpressiveButton(
                                onClick = { openUrl(context, status.release.htmlUrl) },
                                variant = ExpressiveButtonVariant.OUTLINED,
                            ) {
                                Text("Release notes", maxLines = 1)
                            }
                        }
                        is ReleaseUpdateStatus.Error -> {
                            ExpressiveButton(
                                onClick = { onCheck(true) },
                                variant = ExpressiveButtonVariant.TONAL,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Try again", maxLines = 1)
                            }
                            ExpressiveButton(
                                onClick = { openUrl(context, status.releasesPageUrl) },
                                variant = ExpressiveButtonVariant.OUTLINED,
                            ) {
                                Text("Open Releases", maxLines = 1)
                            }
                        }
                        ReleaseUpdateStatus.Idle -> ExpressiveButton(
                            onClick = { onCheck(true) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Check for updates", maxLines = 1)
                        }
                        ReleaseUpdateStatus.Checking -> Unit
                        is ReleaseUpdateStatus.UpdateAvailable -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun ReleaseNotes(release: GitHubReleaseInfo) {
    if (release.body.isBlank()) return
    var expanded by rememberSaveable { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(16.dp), color = cs.surfaceContainerHigh.copy(alpha = 0.78f), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp).animateContentSize()) {
            Text(
                "WHAT'S NEW IN ${release.tagName.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = cs.primary,
            )
            Spacer(Modifier.size(6.dp))
            Text(
                release.body,
                style = MaterialTheme.typography.bodySmall,
                maxLines = if (expanded) Int.MAX_VALUE else 6,
                overflow = TextOverflow.Ellipsis,
            )
            if (release.body.length > 260) {
                TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Show less" else "Show more") }
            }
        }
    }
}

private fun updateTitle(status: ReleaseUpdateStatus): String = when (status) {
    ReleaseUpdateStatus.Idle -> "App updates"
    ReleaseUpdateStatus.Checking -> "Checking GitHub Releases…"
    is ReleaseUpdateStatus.UpToDate -> "You're up to date"
    is ReleaseUpdateStatus.UpdateAvailable -> "Update available (${status.release.tagName})"
    is ReleaseUpdateStatus.Error -> "Couldn't check for updates"
}

private fun updateSubtitle(installed: String, status: ReleaseUpdateStatus): String = when (status) {
    ReleaseUpdateStatus.Idle -> "Installed: v$installed • Check GitHub for newer APKs"
    ReleaseUpdateStatus.Checking -> "Installed: v$installed"
    is ReleaseUpdateStatus.UpToDate -> buildString {
        append("Installed v$installed matches ${status.release.tagName}")
        GitHubReleaseUpdateMath.formatPublishedDate(status.release.publishedAt)?.let { append(" ($it)") }
    }
    is ReleaseUpdateStatus.UpdateAvailable -> listOfNotNull(
        "Installed v$installed",
        GitHubReleaseUpdateMath.formatAssetSize(status.release.apkSizeBytes),
        GitHubReleaseUpdateMath.formatPublishedDate(status.release.publishedAt),
        if (status.release.isPrerelease) "Pre-release" else null,
    ).joinToString(" • ")
    is ReleaseUpdateStatus.Error -> status.message
}

// ---- Support & Credits ------------------------------------------------------------------------

@Composable
private fun SupportCard() {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    AboutCard(shape = RoundedCornerShape(24.dp), color = cs.tertiaryContainer.copy(alpha = 0.36f)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ExpressiveHeroBadge(
                    Icons.Filled.Favorite,
                    size = 48.dp,
                    shape = M3ExpressivePolygons.Cookie9Sided,
                    containerColor = cs.tertiaryContainer,
                    contentColor = cs.onTertiaryContainer,
                )
                Column(Modifier.weight(1f).padding(start = 14.dp)) {
                    Text("Support development", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${stringResource(R.string.app_name)} is free and open source. If you enjoy it, you can buy me a coffee.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    openUrl(context, KOFI_URL)
                },
                shape = RoundedCornerShape(50),
                color = cs.primaryContainer,
                contentColor = cs.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.LocalCafe, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Support me on Ko-fi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun WelcomeGuideEntryCard(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    AboutCard(shape = RoundedCornerShape(24.dp), onClick = onClick) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            ExpressiveHeroBadge(
                Icons.Filled.AutoAwesome,
                size = 48.dp,
                shape = M3ExpressivePolygons.Sunny,
                containerColor = cs.primaryContainer,
                contentColor = cs.onPrimaryContainer,
            )
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text("Welcome & setup guide", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Replay the interactive feature showcase & keyboard setup",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = cs.onSurfaceVariant)
        }
    }
}

@Composable
private fun CreditsEntryCard(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    AboutCard(shape = RoundedCornerShape(24.dp), onClick = onClick) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            ExpressiveHeroBadge(
                Icons.Filled.Code,
                size = 48.dp,
                shape = M3ExpressivePolygons.Cookie9Sided,
                containerColor = cs.secondaryContainer,
                contentColor = cs.onSecondaryContainer,
            )
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text("Credits", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "${CREDITS.size} open-source projects & licenses",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = cs.onSurfaceVariant)
        }
    }
}

private data class Credit(val title: String, val subtitle: String, val label: String, val url: String)

private val CREDITS = listOf(
    Credit(
        "PhoneMaterial+ (rafyvitto)",
        "Theme engine, Aurora Expressive design system, M3 Expressive components & glass chrome",
        "rafyvitto/PhoneMaterialPlus",
        "https://github.com/rafyvitto/PhoneMaterialPlus",
    ),
    Credit(
        "LauncherMaterialPlus (rafyvitto)",
        "Foldate Settings kit, Red Crimson design system, welcome showcase, glass foundations & in-app GitHub updater",
        "rafyvitto/LauncherMaterialPlus",
        "https://github.com/rafyvitto/LauncherMaterialPlus",
    ),
    Credit(
        "QWEA0 — Liquid-Glass-Android",
        "AGSL lens-rim refraction & dispersion shader and gravity-sensor specular light",
        "QWEA0/Liquid-Glass-Android",
        "https://github.com/QWEA0/Liquid-Glass-Android",
    ),
    Credit(
        "Chris Banes — Haze",
        "Real-time backdrop blur (hazeBlur) and refractive glass (hazeGlass)",
        "chrisbanes/haze",
        "https://github.com/chrisbanes/haze",
    ),
    Credit(
        "marodriguezd — material-3-frosted",
        "Material 3 Frosted design guidelines: translucent blurred chrome over M3 Expressive",
        "marodriguezd/material-3-frosted",
        "https://github.com/marodriguezd/material-3-frosted",
    ),
    Credit(
        "FrequencyWords (Hermit Dave)",
        "English & Spanish word lists built from OpenSubtitles 2018 (CC BY-SA 4.0)",
        "hermitdave/FrequencyWords",
        "https://github.com/hermitdave/FrequencyWords",
    ),
    Credit(
        "GNU GPL v3 License",
        "MaterialBoard+ is free software. Features inspired by Gboard & FUTO Keyboard; no FUTO code included",
        "gnu.org/licenses/gpl-3.0",
        "https://www.gnu.org/licenses/gpl-3.0.html",
    ),
)

@Composable
private fun CreditCard(credit: Credit) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    AboutCard(shape = RoundedCornerShape(18.dp), borderAlpha = 0.45f, onClick = { openUrl(context, credit.url) }) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(credit.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(credit.subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                Text(credit.label, style = MaterialTheme.typography.labelSmall, color = cs.primary)
            }
            Icon(
                Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open link",
                tint = cs.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp).size(18.dp),
            )
        }
    }
}

// ---- Shared -----------------------------------------------------------------------------------

@Composable
private fun AboutCard(
    shape: RoundedCornerShape,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    borderWidth: Float = 1f,
    borderAlpha: Float = 0.55f,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val glass = LocalGlass.current
    val border = glassBorder(glass) ?: BorderStroke(borderWidth.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = borderAlpha))
    Surface(
        shape = shape,
        color = color,
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .glassSheen(glass)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        content = content,
    )
}

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure { Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show() }
}
