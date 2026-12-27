package com.mornelo.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.bridge.AppSettings
import com.mornelo.app.bridge.ThemeStyle
import com.mornelo.app.bridge.UpdateCheckResult
import com.mornelo.app.ui.components.GlassCard
import com.mornelo.app.ui.components.MorneloPillToggle
import com.mornelo.app.ui.components.iosPressScale
import com.mornelo.app.ui.theme.LocalMorneloPalette
import com.mornelo.app.ui.theme.paletteFor
import com.mornelo.app.update.AppUpdater
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onTestAlarm: () -> Unit
) {
    val p = LocalMorneloPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currentVersion = remember { AppUpdater.currentVersionName(context) }
    var checking by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var showTokenBox by remember { mutableStateOf(false) }
    var tokenInput by remember { mutableStateOf(AppUpdater.loadSavedToken(context)) }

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
                    color = p.peach,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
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
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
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

                    TextButton(onClick = { showTokenBox = !showTokenBox }) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = "Optional token",
                            tint = if (tokenInput.isNotBlank()) p.mint else p.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (tokenInput.isNotBlank()) "Token set" else "Token",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (tokenInput.isNotBlank()) p.mint else p.textMuted
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showTokenBox,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Optional read-only GitHub token (only needed while the repo is private). Stored locally on this device.",
                            style = MaterialTheme.typography.labelMedium,
                            color = p.textMuted
                        )
                        OutlinedTextField(
                            value = tokenInput,
                            onValueChange = { tokenInput = it },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            placeholder = { Text("github_pat_...") },
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = p.peach,
                                unfocusedBorderColor = p.glassBorderTop.copy(alpha = 0.25f),
                                focusedTextColor = p.textPrimary,
                                unfocusedTextColor = p.textPrimary,
                                cursorColor = p.peach
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    tokenInput = ""
                                    AppUpdater.saveToken(context, "")
                                    statusNotice = "Saved token cleared."
                                },
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text("Clear", color = p.textSecondary)
                            }
                            Button(
                                onClick = {
                                    AppUpdater.saveToken(context, tokenInput)
                                    showTokenBox = false
                                    statusNotice = "Token saved locally."
                                },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = p.mint, contentColor = p.onPeach)
                            ) {
                                Text("Save token", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val checkIx = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        if (!checking && !downloading) {
                            checking = true
                            statusNotice = null
                            downloadedApk = null
                            scope.launch {
                                val res = AppUpdater.checkForUpdates(context, tokenInput)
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

                // Result panel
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
                                                apkApiUrl = res.apkApiUrl,
                                                apkName = res.apkName,
                                                expectedSizeBytes = res.apkSizeBytes,
                                                tokenOverride = tokenInput,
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

        // Glass Theme Selector
        item {
            GlassCard(cornerRadius = 28) {
                Text("Glass Theme", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Translucent iOS-style frosted glass over live drifting aurora glows.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textMuted
                )
                Spacer(modifier = Modifier.height(14.dp))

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
            }
        }

        item {
            GlassCard(cornerRadius = 28) {
                SettingToggleRow(
                    title = "Use 24-hour clock",
                    subtitle = if (settings.use24Hour) "Showing 19:30 format" else "Showing 7:30 PM (AM / PM) format",
                    checked = settings.use24Hour,
                    onCheckedChange = { onUpdateSettings(settings.copy(use24Hour = it)) }
                )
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

        item {
            GlassCard(cornerRadius = 26) {
                Text("About Mornelo", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "v$currentVersion · Powered by mornelo-core (Rust) + Jetpack Compose.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textMuted
                )
            }
        }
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
