package com.mornelo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.mornelo.app.R
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.bridge.AppSettings
import com.mornelo.app.bridge.ThemeStyle
import com.mornelo.app.bridge.UpdateCheckResult
import com.mornelo.app.ui.components.BackdropStyle
import com.mornelo.app.ui.components.GlassCard
import com.mornelo.app.ui.components.MorneloPillToggle
import com.mornelo.app.ui.components.iosPressScale
import com.mornelo.app.ui.theme.AccentTint
import com.mornelo.app.ui.theme.AlarmLayout
import com.mornelo.app.ui.theme.BlurIntensity
import com.mornelo.app.ui.theme.CornerRoundness
import com.mornelo.app.ui.theme.DockLength
import com.mornelo.app.ui.theme.GlassStyle
import com.mornelo.app.ui.theme.HeroLayout
import com.mornelo.app.ui.theme.LocalMorneloPalette
import com.mornelo.app.ui.theme.UiStyleConfig
import com.mornelo.app.ui.theme.paletteFor
import com.mornelo.app.update.AppUpdater
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SettingsScreen(
    settings: AppSettings,
    backdropStyle: BackdropStyle,
    uiStyle: UiStyleConfig,
    onSelectBackdrop: (BackdropStyle) -> Unit,
    onUpdateUiStyle: (UiStyleConfig) -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onTestAlarm: () -> Unit
) {
    val p = LocalMorneloPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currentVersion = remember { AppUpdater.currentVersionName(context) }
    var autoCheck by remember { mutableStateOf(AppUpdater.isAutoCheckEnabled(context)) }
    var checking by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var studioExpanded by remember { mutableStateOf(false) }
    var showDefaultSnoozeDialog by remember { mutableStateOf(false) }
    var mascotTaps by remember { mutableStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "PREFERENCES",
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 11.sp,
                    letterSpacing = 1.6.sp,
                    color = p.peach,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = p.textPrimary
                )
            }
        }

        // In-app GitHub Releases Updater Card
        item {
            GlassCard(cornerRadius = 28) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(p.peachSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = p.peach,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text("App Updates", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                        Text(
                            "Installed: v$currentVersion",
                            style = MaterialTheme.typography.labelMedium,
                            color = p.textMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SettingToggleRow(
                    title = "Auto-check on launch",
                    subtitle = if (autoCheck) "Asks to update or leave it when a release drops" else "Only check manually below",
                    checked = autoCheck,
                    onCheckedChange = { enabled ->
                        autoCheck = enabled
                        AppUpdater.setAutoCheckEnabled(context, enabled)
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                val checkIx = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        if (!checking && !downloading) {
                            checking = true
                            statusNotice = null
                            downloadedApk = null
                            scope.launch {
                                val res = AppUpdater.checkForUpdates(context)
                                updateResult = res
                                checking = false
                            }
                        }
                    },
                    interactionSource = checkIx,
                    enabled = !checking && !downloading,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.peach, contentColor = p.onPeach),
                    modifier = Modifier.fillMaxWidth().height(50.dp).iosPressScale(checkIx, 0.96f)
                ) {
                    if (checking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = p.onPeach,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Checking GitHub...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Check for updates", fontWeight = FontWeight.Bold)
                    }
                }

                updateResult?.let { res ->
                    Spacer(modifier = Modifier.height(14.dp))
                    val badgeColor = when (res.status) {
                        "update_available" -> p.peach
                        "up_to_date" -> p.mint
                        else -> p.butter
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(badgeColor.copy(alpha = 0.10f))
                            .border(1.dp, badgeColor.copy(alpha = 0.30f), RoundedCornerShape(20.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (res.status) {
                                    "update_available" -> "${res.latestTag} available"
                                    "up_to_date" -> "Up to date"
                                    "no_apk" -> "${res.latestTag} (no APK)"
                                    else -> "Check note"
                                },
                                color = badgeColor,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (res.apkSizeBytes > 0L) {
                                val mb = res.apkSizeBytes / (1024f * 1024f)
                                Text(
                                    text = "%.1f MB".format(mb),
                                    color = p.textMuted,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        Text(
                            text = res.message,
                            color = p.textSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (res.releaseNotes.isNotBlank() && res.status == "update_available") {
                            val snippet = res.releaseNotes.lineSequence()
                                .filter { it.isNotBlank() }
                                .take(5)
                                .joinToString("\n")
                            Text(
                                text = snippet,
                                color = p.textMuted,
                                style = MaterialTheme.typography.labelMedium,
                                lineHeight = 16.sp
                            )
                        }

                        if (downloading) {
                            LinearProgressIndicator(
                                progress = { downloadProgress },
                                color = p.peach,
                                trackColor = p.pill,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier.fillMaxWidth().height(8.dp)
                            )
                            Text(
                                text = "Downloading… ${(downloadProgress * 100).toInt()}%",
                                color = p.peach,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else if (res.status == "update_available") {
                            val dlIx = remember { MutableInteractionSource() }
                            val readyApk = downloadedApk
                            Button(
                                onClick = {
                                    if (readyApk != null && readyApk.exists()) {
                                        val opened = AppUpdater.installApk(context, readyApk)
                                        statusNotice = if (opened) {
                                            "Opening Android installer…"
                                        } else {
                                            "Allow 'Install unknown apps' for Mornelo, then tap Install now."
                                        }
                                    } else {
                                        downloading = true
                                        downloadProgress = 0f
                                        statusNotice = null
                                        scope.launch {
                                            val result = AppUpdater.downloadApk(
                                                context = context,
                                                apkUrl = res.apkUrl,
                                                apkName = res.apkName,
                                                expectedSizeBytes = res.apkSizeBytes,
                                                onProgress = { prog -> downloadProgress = prog }
                                            )
                                            downloading = false
                                            result.onSuccess { file ->
                                                downloadedApk = file
                                                val opened = AppUpdater.installApk(context, file)
                                                statusNotice = if (opened) {
                                                    "Opening Android installer…"
                                                } else {
                                                    "Allow 'Install unknown apps' for Mornelo, then tap Install now."
                                                }
                                            }.onFailure { err ->
                                                statusNotice = err.localizedMessage ?: "Download failed."
                                            }
                                        }
                                    }
                                },
                                interactionSource = dlIx,
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = p.peach, contentColor = p.onPeach),
                                modifier = Modifier.fillMaxWidth().height(48.dp).iosPressScale(dlIx, 0.96f)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (readyApk != null && readyApk.exists()) "Install now" else "Download & install",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (res.htmlUrl.isNotBlank()) {
                            TextButton(
                                onClick = { AppUpdater.openReleasePage(context, res.htmlUrl) },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Open release page", color = p.textSecondary, style = MaterialTheme.typography.labelMedium)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = p.textSecondary, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                statusNotice?.let { notice ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(notice, style = MaterialTheme.typography.labelMedium, color = p.mint)
                }
            }
        }

        // Blur & Glass Studio (Mochy-style customization with live mini-preview!)
        item {
            GlassCard(cornerRadius = 28) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(p.lavender.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = p.lavender,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text("Blur & Glass Studio", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                        Text(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                "Hardware-accelerated blur · lightweight & smooth"
                            } else {
                                "Soft gradient glow · optimized for Android 8–11"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = p.textMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Live mini-preview box
                StudioLivePreview(uiStyle = uiStyle)

                Spacer(modifier = Modifier.height(16.dp))
                Text("Glass Theme", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeStyle.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { style ->
                                ThemePreviewTile(
                                    style = style,
                                    selected = settings.themeStyle == style,
                                    onClick = {
                                        onUpdateSettings(
                                            settings.copy(
                                                themeStyle = style,
                                                darkTheme = style.isDark
                                            )
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val expandIx = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .iosPressScale(expandIx, 0.97f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(p.pill.copy(alpha = 0.72f))
                        .border(0.8.dp, p.glassBorderTop.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                        .clickable(interactionSource = expandIx, indication = null) {
                            studioExpanded = !studioExpanded
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Customize blur & layout",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 14.5.sp,
                            color = p.textPrimary
                        )
                        Text(
                            text = "${backdropStyle.displayName} · Blur ${uiStyle.blurIntensity.displayName} · ${uiStyle.glassStyle.displayName} · ${uiStyle.alarmLayout.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 11.sp,
                            color = p.textMuted,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = if (studioExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (studioExpanded) "Collapse options" else "Expand options",
                        tint = p.peach
                    )
                }

                AnimatedVisibility(visible = studioExpanded) {
                    Column(modifier = Modifier.padding(top = 14.dp)) {
                        OptionRowHeader("Background Style", backdropStyle.subtitle)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BackdropStyle.entries.forEach { bg ->
                                StudioPillOption(
                                    text = bg.displayName,
                                    selected = backdropStyle == bg,
                                    onClick = { onSelectBackdrop(bg) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OptionRowHeader("Blur Intensity", if (uiStyle.blurIntensity == BlurIntensity.OFF) "Off (fastest battery)" else "${uiStyle.blurIntensity.radiusDp}dp ambient frost")
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BlurIntensity.entries.forEach { blur ->
                                StudioPillOption(
                                    text = blur.displayName,
                                    selected = uiStyle.blurIntensity == blur,
                                    onClick = { onUpdateUiStyle(uiStyle.copy(blurIntensity = blur)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OptionRowHeader("Card Surface", "Translucency & border")
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassStyle.entries.forEach { gs ->
                                StudioPillOption(
                                    text = gs.displayName,
                                    selected = uiStyle.glassStyle == gs,
                                    onClick = { onUpdateUiStyle(uiStyle.copy(glassStyle = gs)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OptionRowHeader("Alarm Card Layout", "Clock row style")
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AlarmLayout.entries.forEach { layout ->
                                StudioPillOption(
                                    text = layout.displayName,
                                    selected = uiStyle.alarmLayout == layout,
                                    onClick = { onUpdateUiStyle(uiStyle.copy(alarmLayout = layout)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OptionRowHeader("Next Alarm Banner", "Top card on Home")
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeroLayout.entries.forEach { hl ->
                                StudioPillOption(
                                    text = hl.displayName,
                                    selected = uiStyle.heroLayout == hl,
                                    onClick = { onUpdateUiStyle(uiStyle.copy(heroLayout = hl)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OptionRowHeader("Accent Color", uiStyle.accentTint.displayName)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AccentTint.entries.forEach { tint ->
                                val selected = uiStyle.accentTint == tint
                                val swatchColor = if (p.isDark) (tint.darkColor ?: paletteFor(settings.themeStyle).peach) else (tint.lightColor ?: paletteFor(settings.themeStyle).peach)
                                val swIx = remember { MutableInteractionSource() }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .iosPressScale(swIx, 0.88f)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) p.textPrimary else p.glassBorderTop.copy(alpha = 0.35f),
                                            shape = CircleShape
                                        )
                                        .clickable(interactionSource = swIx, indication = null) {
                                            onUpdateUiStyle(uiStyle.copy(accentTint = tint))
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = tint.displayName,
                                            tint = if (p.isDark) Color(0xFF141118) else Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OptionRowHeader("Card Roundness", uiStyle.cornerRoundness.displayName)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CornerRoundness.entries.forEach { cr ->
                                StudioPillOption(
                                    text = cr.displayName,
                                    selected = uiStyle.cornerRoundness == cr,
                                    onClick = { onUpdateUiStyle(uiStyle.copy(cornerRoundness = cr)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OptionRowHeader("Bottom Slider Length", uiStyle.dockLength.displayName)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DockLength.entries.forEach { dl ->
                                StudioPillOption(
                                    text = dl.displayName,
                                    selected = uiStyle.dockLength == dl,
                                    onClick = { onUpdateUiStyle(uiStyle.copy(dockLength = dl)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        SettingToggleRow(
                            title = "Show live clock",
                            subtitle = "Ambient clock pill beside greeting",
                            checked = uiStyle.showLiveClock,
                            onCheckedChange = { onUpdateUiStyle(uiStyle.copy(showLiveClock = it)) }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        SettingToggleRow(
                            title = "Fluid animations",
                            subtitle = "Dial arcs, aurora drift & vinyl spin",
                            checked = uiStyle.fluidAnimations,
                            onCheckedChange = { onUpdateUiStyle(uiStyle.copy(fluidAnimations = it)) }
                        )
                    }
                }
            }
        }

        // Alarm Defaults Card
        item {
            GlassCard(cornerRadius = 28) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(p.mint.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = p.mint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text("Alarm Defaults", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                        Text("Applied automatically to new alarms", style = MaterialTheme.typography.labelMedium, color = p.textMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                SettingToggleRow(
                    title = "Wake-up check (5 min)",
                    subtitle = "Asks \"I'm awake!\" after dismiss, or re-rings in 2 min",
                    checked = uiStyle.wakeUpCheckEnabled,
                    onCheckedChange = { onUpdateUiStyle(uiStyle.copy(wakeUpCheckEnabled = it)) }
                )

                Spacer(modifier = Modifier.height(14.dp))
                OptionRowHeader("Default snooze", "${settings.defaultSnoozeMinutes} minutes")
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(5, 10, 15).forEach { mins ->
                        StudioPillOption(
                            text = "${mins}m",
                            selected = settings.defaultSnoozeMinutes == mins,
                            onClick = { onUpdateSettings(settings.copy(defaultSnoozeMinutes = mins)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    val isCustomDefault = settings.defaultSnoozeMinutes !in listOf(5, 10, 15)
                    StudioPillOption(
                        text = if (isCustomDefault) "${settings.defaultSnoozeMinutes}m" else "Custom",
                        selected = isCustomDefault,
                        onClick = { showDefaultSnoozeDialog = true },
                        modifier = Modifier.weight(1.15f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                OptionRowHeader("Default fade-in", if (settings.defaultFadeInSeconds == 0) "Off" else "${settings.defaultFadeInSeconds} seconds")
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(0, 15, 30, 60).forEach { secs ->
                        StudioPillOption(
                            text = if (secs == 0) "Off" else "${secs}s",
                            selected = settings.defaultFadeInSeconds == secs,
                            onClick = { onUpdateSettings(settings.copy(defaultFadeInSeconds = secs)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            GlassCard(cornerRadius = 28) {
                Text("Try the wake-up screen", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Rings immediately using the foreground alarm service and a gentle sunrise fade-in.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                val testIx = remember { MutableInteractionSource() }
                Button(
                    onClick = onTestAlarm,
                    interactionSource = testIx,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = p.peach,
                        contentColor = p.onPeach
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp).iosPressScale(testIx, 0.96f)
                ) {
                    Text("Test alarm now", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Mochy-inspired poster About Mornelo card
        item {
            GlassCard(cornerRadius = 30, modifier = Modifier.animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val mascotIx = remember { MutableInteractionSource() }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(92.dp)
                            .iosPressScale(mascotIx, 0.90f)
                            .clickable(interactionSource = mascotIx, indication = null) {
                                mascotTaps++
                                if (mascotTaps >= 5) {
                                    mascotTaps = 0
                                    Toast.makeText(context, "Good morning from Mornelo ☀", Toast.LENGTH_SHORT).show()
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(p.peach.copy(alpha = 0.28f), Color.Transparent)
                                    )
                                )
                        )
                        Image(
                            painter = painterResource(id = R.drawable.mornelo_mascot),
                            contentDescription = "Mornelo icon",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .border(1.4.dp, p.glassBorderTop.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Mornelo",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = p.textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(p.peachSoft)
                                .border(0.8.dp, p.peach.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "v$currentVersion",
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.peach
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Gentle mornings. Powered by Rust.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Rust Core" to p.lavender, "Open Source" to p.mint, "No Ads" to p.peach).forEach { (tag, tint) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(tint.copy(alpha = 0.14f))
                                    .border(0.8.dp, tint.copy(alpha = 0.3f), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = tag,
                                    color = tint,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val repoIx = remember { MutableInteractionSource() }
                        Button(
                            onClick = { AppUpdater.openReleasePage(context, "https://github.com/iVo1d1ing/Mornelo") },
                            interactionSource = repoIx,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.pill, contentColor = p.textPrimary),
                            modifier = Modifier.weight(1f).height(44.dp).iosPressScale(repoIx, 0.95f)
                        ) {
                            Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("GitHub", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }

                        val relIx = remember { MutableInteractionSource() }
                        Button(
                            onClick = { AppUpdater.openReleasePage(context, "https://github.com/iVo1d1ing/Mornelo/releases") },
                            interactionSource = relIx,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.peachSoft, contentColor = p.peach),
                            modifier = Modifier.weight(1f).height(44.dp).iosPressScale(relIx, 0.95f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Releases", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "MIT License · Built with Kotlin, Jetpack Compose & mornelo-core",
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 10.sp,
                        color = p.textMuted
                    )
                }
            }
        }
    }

    if (showDefaultSnoozeDialog) {
        var raw by remember { mutableStateOf(settings.defaultSnoozeMinutes.toString()) }
        val parsed = raw.toIntOrNull()?.takeIf { it in 1..30 }
        AlertDialog(
            onDismissRequest = { showDefaultSnoozeDialog = false },
            containerColor = p.backgroundElevated,
            shape = RoundedCornerShape(28.dp),
            title = { Text("Custom default snooze", color = p.textPrimary, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Pick any duration from 1 to 30 minutes.", color = p.textSecondary, style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = raw,
                        onValueChange = { next -> raw = next.filter { it.isDigit() }.take(2) },
                        singleLine = true,
                        placeholder = { Text("e.g. 7 or 20") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                parsed?.let {
                                    onUpdateSettings(settings.copy(defaultSnoozeMinutes = it))
                                    showDefaultSnoozeDialog = false
                                }
                            }
                        ),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = p.peach,
                            unfocusedBorderColor = p.glassBorderTop.copy(alpha = 0.3f),
                            focusedTextColor = p.textPrimary,
                            unfocusedTextColor = p.textPrimary,
                            cursorColor = p.peach
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        parsed?.let {
                            onUpdateSettings(settings.copy(defaultSnoozeMinutes = it))
                            showDefaultSnoozeDialog = false
                        }
                    },
                    enabled = parsed != null,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.peach, contentColor = p.onPeach)
                ) {
                    Text("Apply", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDefaultSnoozeDialog = false }) {
                    Text("Cancel", color = p.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun ThemePreviewTile(
    style: ThemeStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preview = paletteFor(style)
    val current = LocalMorneloPalette.current
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .iosPressScale(interaction, 0.94f)
            .clip(shape)
            .background(Brush.linearGradient(listOf(preview.background, preview.heroStart, preview.heroEnd)))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) current.peach else preview.glassBorderTop.copy(alpha = 0.35f),
                shape = shape
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(preview.peach))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(preview.lavender))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(preview.mint))
                }
                if (selected) {
                    Box(
                        modifier = Modifier.size(20.dp).clip(CircleShape).background(current.peach),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = current.onPeach,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = style.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = preview.textPrimary
            )
            Text(
                text = style.subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = preview.textSecondary
            )
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val p = LocalMorneloPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = p.textMuted)
        }
        MorneloPillToggle(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun OptionRowHeader(title: String, subtitle: String) {
    val p = LocalMorneloPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
        Text(
            subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = p.textMuted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun StudioPillOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalMorneloPalette.current
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .iosPressScale(interaction, 0.93f)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) p.peachSoft else p.pill)
            .border(
                0.9.dp,
                if (selected) p.peach else p.glassBorderTop.copy(alpha = 0.22f),
                RoundedCornerShape(16.dp)
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 9.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) p.peach else p.textSecondary,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun StudioLivePreview(uiStyle: UiStyleConfig) {
    val p = LocalMorneloPalette.current
    val blurDp = (uiStyle.blurIntensity.radiusDp * 0.45f).toInt()
    val useHwBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurDp > 0
    val cardAlpha = when (uiStyle.glassStyle) {
        GlassStyle.GLASS -> if (uiStyle.blurIntensity == BlurIntensity.DEEP) 0.56f else 0.74f
        GlassStyle.MATTE -> 0.94f
        GlassStyle.OUTLINED -> 0.28f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(p.background)
            .border(0.8.dp, p.glassBorderTop.copy(alpha = 0.22f), RoundedCornerShape(22.dp))
    ) {
        androidx.compose.foundation.Canvas(
            modifier = Modifier
                .matchParentSize()
                .then(if (useHwBlur) Modifier.blur(blurDp.dp, BlurredEdgeTreatment.Unbounded) else Modifier)
        ) {
            val alpha = if (uiStyle.blurIntensity == BlurIntensity.OFF) 0.16f else 0.52f
            drawCircle(
                color = p.peach.copy(alpha = alpha),
                radius = size.height * 0.72f,
                center = Offset(size.width * 0.22f, size.height * 0.25f)
            )
            drawCircle(
                color = p.lavender.copy(alpha = alpha * 0.9f),
                radius = size.height * 0.68f,
                center = Offset(size.width * 0.80f, size.height * 0.72f)
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(p.glassSurface.copy(alpha = cardAlpha))
                .border(
                    width = if (uiStyle.glassStyle == GlassStyle.OUTLINED) 1.1.dp else 0.8.dp,
                    color = if (uiStyle.glassStyle == GlassStyle.OUTLINED) p.peach.copy(alpha = 0.5f) else p.glassBorderTop.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 14.dp, vertical = if (uiStyle.alarmLayout == AlarmLayout.COMPACT) 9.dp else 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiStyle.alarmLayout == AlarmLayout.VINYL) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(p.peachSoft)
                        .border(1.dp, p.peach.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(p.peach))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "7:00 AM",
                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum", fontWeight = FontWeight.ExtraBold),
                    color = p.textPrimary,
                    fontSize = if (uiStyle.alarmLayout == AlarmLayout.COMPACT) 18.sp else 22.sp
                )
                Text(
                    text = "${uiStyle.glassStyle.displayName} · ${uiStyle.alarmLayout.displayName} · Blur ${uiStyle.blurIntensity.displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = p.textSecondary,
                    fontSize = 10.5.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 20.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.peach)
                    .padding(end = 3.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(Color.White))
            }
        }
    }
}
