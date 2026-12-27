package com.mornelo.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mornelo.app.bridge.AppSettings
import com.mornelo.app.ui.components.GlassCard
import com.mornelo.app.ui.components.MorneloPillToggle
import com.mornelo.app.ui.theme.LocalMorneloPalette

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
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
            GlassCard(cornerRadius = 26) {
                SettingToggleRow(
                    title = "Twilight Dark theme",
                    subtitle = if (settings.darkTheme) "Deep sleep-friendly palette" else "Soft sunrise cream palette",
                    checked = settings.darkTheme,
                    onCheckedChange = { onUpdateSettings(settings.copy(darkTheme = it)) }
                )
                Spacer(modifier = Modifier.height(18.dp))
                SettingToggleRow(
                    title = "24-hour clock",
                    subtitle = if (settings.use24Hour) "Showing 19:30 format" else "Showing 7:30 PM format",
                    checked = settings.use24Hour,
                    onCheckedChange = { onUpdateSettings(settings.copy(use24Hour = it)) }
                )
            }
        }

        item {
            GlassCard(cornerRadius = 26) {
                Text("Try the wake-up screen", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Rings immediately using the foreground alarm service and a gentle sunrise fade-in.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onTestAlarm,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = p.peach,
                        contentColor = p.onPeach
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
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
                    "v0.1.0 · Powered by mornelo-core (Rust) + Kotlin & Jetpack Compose.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textMuted
                )
            }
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
