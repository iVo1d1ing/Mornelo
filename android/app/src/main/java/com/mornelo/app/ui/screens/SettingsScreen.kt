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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mornelo.app.bridge.AppSettings
import com.mornelo.app.bridge.ThemeStyle
import com.mornelo.app.ui.components.GlassCard
import com.mornelo.app.ui.components.MorneloPillToggle
import com.mornelo.app.ui.components.iosPressScale
import com.mornelo.app.ui.theme.LocalMorneloPalette
import com.mornelo.app.ui.theme.paletteFor

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onTestAlarm: () -> Unit
) {
    val p = LocalMorneloPalette.current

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
                    "v0.2.0 · Liquid glass edition powered by mornelo-core (Rust) + Jetpack Compose.",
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
