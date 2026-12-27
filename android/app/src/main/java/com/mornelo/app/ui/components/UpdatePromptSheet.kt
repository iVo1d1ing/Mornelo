package com.mornelo.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.bridge.UpdateCheckResult
import com.mornelo.app.ui.theme.LocalMorneloPalette
import com.mornelo.app.update.AppUpdater
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatePromptSheet(
    update: UpdateCheckResult,
    onLeaveIt: () -> Unit,
    onDismissSheet: () -> Unit
) {
    val p = LocalMorneloPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = { if (!downloading) onDismissSheet() },
        containerColor = p.backgroundElevated,
        shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(p.peachSoft)
                        .border(1.dp, p.peach.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = p.peach,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "New update available",
                        style = MaterialTheme.typography.titleLarge,
                        color = p.textPrimary
                    )
                    val mbText = if (update.apkSizeBytes > 0L) {
                        " · %.1f MB".format(update.apkSizeBytes / (1024f * 1024f))
                    } else {
                        ""
                    }
                    Text(
                        text = "${update.latestTag}$mbText",
                        style = MaterialTheme.typography.labelMedium,
                        color = p.peach,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(p.glassSurface)
                    .border(1.dp, p.glassBorderTop.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = update.releaseName.ifBlank { update.latestTag },
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary
                )
                val snippet = update.releaseNotes.lineSequence()
                    .filter { it.isNotBlank() }
                    .take(6)
                    .joinToString("\n")
                if (snippet.isNotBlank()) {
                    Text(
                        text = snippet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                        lineHeight = 19.sp
                    )
                }
            }

            if (downloading) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = p.peach,
                    trackColor = p.pill,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier.fillMaxWidth().height(8.dp)
                )
                Text(
                    text = "Downloading ${update.latestTag}… ${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = p.peach,
                    fontWeight = FontWeight.SemiBold
                )
            }

            notice?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelMedium,
                    color = p.mint
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = onLeaveIt,
                    enabled = !downloading,
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Text("Leave it", color = p.textSecondary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }

                val updateIx = remember { MutableInteractionSource() }
                val readyApk = downloadedApk
                Button(
                    onClick = {
                        if (readyApk != null && readyApk.exists()) {
                            val opened = AppUpdater.installApk(context, readyApk)
                            notice = if (opened) {
                                "Opening Android installer…"
                            } else {
                                "Allow 'Install unknown apps' for Mornelo, then tap Install now."
                            }
                        } else {
                            downloading = true
                            progress = 0f
                            notice = null
                            scope.launch {
                                val res = AppUpdater.downloadApk(
                                    context = context,
                                    apkUrl = update.apkUrl,
                                    apkName = update.apkName,
                                    expectedSizeBytes = update.apkSizeBytes,
                                    onProgress = { prog -> progress = prog }
                                )
                                downloading = false
                                res.onSuccess { file ->
                                    downloadedApk = file
                                    val opened = AppUpdater.installApk(context, file)
                                    notice = if (opened) {
                                        "Opening Android installer…"
                                    } else {
                                        "Allow 'Install unknown apps' for Mornelo, then tap Install now."
                                    }
                                }.onFailure { err ->
                                    notice = err.localizedMessage ?: "Download failed."
                                }
                            }
                        }
                    },
                    enabled = !downloading,
                    interactionSource = updateIx,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.peach, contentColor = p.onPeach),
                    modifier = Modifier.weight(1.7f).height(52.dp).iosPressScale(updateIx, 0.96f)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (readyApk != null && readyApk.exists()) "Install now" else "Update now",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
