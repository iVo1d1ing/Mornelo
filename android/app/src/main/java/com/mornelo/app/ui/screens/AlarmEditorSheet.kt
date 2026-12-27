package com.mornelo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MissionKind
import com.mornelo.app.bridge.SoundPreset
import com.mornelo.app.ui.components.DayPickerRow
import com.mornelo.app.ui.components.MorneloPillToggle
import com.mornelo.app.ui.theme.LocalMorneloPalette

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmEditorSheet(
    initial: Alarm,
    onDismiss: () -> Unit,
    onPreviewSound: (SoundPreset) -> Unit,
    onSave: (Alarm) -> Unit,
    onDelete: ((Long) -> Unit)?
) {
    val p = LocalMorneloPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var hour by remember { mutableIntStateOf(initial.hour) }
    var minute by remember { mutableIntStateOf(initial.minute) }
    var label by remember { mutableStateOf(initial.label) }
    var repeatDays by remember { mutableIntStateOf(initial.repeatDays) }
    var sound by remember { mutableStateOf(initial.sound) }
    var fadeIn by remember { mutableIntStateOf(initial.fadeInSeconds) }
    var snoozeMinutes by remember { mutableIntStateOf(initial.snoozeMinutes) }
    var vibrate by remember { mutableStateOf(initial.vibrate) }
    var mission by remember { mutableStateOf(initial.mission) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = p.backgroundElevated,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initial.id == 0L) "New Alarm" else "Edit Alarm",
                    style = MaterialTheme.typography.titleLarge,
                    color = p.textPrimary
                )
                if (onDelete != null && initial.id != 0L) {
                    IconButton(onClick = { onDelete(initial.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete alarm",
                            tint = p.rose
                        )
                    }
                }
            }

            // Sleek time stepper card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(p.card)
                    .border(1.dp, p.cardBorder, RoundedCornerShape(28.dp))
                    .padding(vertical = 18.dp, horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TimeStepperUnit(
                        value = "%02d".format(hour),
                        label = "HOUR",
                        onMinus = { hour = (hour + 23) % 24 },
                        onPlus = { hour = (hour + 1) % 24 }
                    )
                    Text(
                        text = ":",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                        color = p.peach,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    TimeStepperUnit(
                        value = "%02d".format(minute),
                        label = "MIN",
                        onMinus = { minute = (minute + 59) % 60 },
                        onPlus = { minute = (minute + 1) % 60 }
                    )
                }
            }

            // Quick time pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(6 to 30, 7 to 0, 7 to 30, 8 to 0).forEach { (h, m) ->
                    val active = hour == h && minute == m
                    SelectPill(
                        text = "%02d:%02d".format(h, m),
                        selected = active,
                        onClick = {
                            hour = h
                            minute = m
                        }
                    )
                }
            }

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Label") },
                placeholder = { Text("Morning sunrise") },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = p.peach,
                    unfocusedBorderColor = p.cardBorder,
                    focusedTextColor = p.textPrimary,
                    unfocusedTextColor = p.textPrimary,
                    focusedLabelColor = p.peach,
                    unfocusedLabelColor = p.textMuted,
                    cursorColor = p.peach
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Repeat days
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Repeat", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                DayPickerRow(mask = repeatDays, onMaskChange = { repeatDays = it })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectPill("Once", repeatDays == 0) { repeatDays = 0 }
                    SelectPill("Weekdays", repeatDays == 0b0011111) { repeatDays = 0b0011111 }
                    SelectPill("Weekends", repeatDays == 0b1100000) { repeatDays = 0b1100000 }
                    SelectPill("Every day", repeatDays == 0x7F) { repeatDays = 0x7F }
                }
            }

            // Sound picker with live preview
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Wake-up sound", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SoundPreset.entries.forEach { preset ->
                        val selected = preset == sound
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) p.peachSoft else p.pill)
                                .border(1.dp, if (selected) p.peach else p.cardBorder, RoundedCornerShape(999.dp))
                                .clickable {
                                    sound = preset
                                    onPreviewSound(preset)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Preview",
                                tint = if (selected) p.peach else p.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = preset.displayName,
                                color = if (selected) p.peach else p.textSecondary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Gentle fade-in slider
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Gentle fade-in", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                    Text(
                        text = if (fadeIn == 0) "Off" else "${fadeIn}s",
                        style = MaterialTheme.typography.labelMedium,
                        color = p.peach,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = fadeIn.toFloat(),
                    onValueChange = { fadeIn = it.toInt() },
                    valueRange = 0f..90f,
                    colors = SliderDefaults.colors(
                        thumbColor = p.peach,
                        activeTrackColor = p.peach,
                        inactiveTrackColor = p.pill
                    )
                )
            }

            // Mission picker
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Wake-up mission", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MissionKind.entries.forEach { kind ->
                        SelectPill(
                            text = kind.displayName,
                            selected = mission == kind,
                            onClick = { mission = kind }
                        )
                    }
                }
            }

            // Snooze + Vibrate
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Snooze", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                    listOf(5, 10, 15).forEach { mins ->
                        SelectPill("${mins}m", snoozeMinutes == mins) { snoozeMinutes = mins }
                    }
                }
                MorneloPillToggle(checked = vibrate, onCheckedChange = { vibrate = it })
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Text("Cancel", color = p.textSecondary, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        onSave(
                            initial.copy(
                                label = label.trim(),
                                hour = hour,
                                minute = minute,
                                enabled = true,
                                repeatDays = repeatDays,
                                sound = sound,
                                fadeInSeconds = fadeIn,
                                snoozeMinutes = snoozeMinutes,
                                vibrate = vibrate,
                                mission = mission
                            )
                        )
                    },
                    modifier = Modifier.weight(2f).height(52.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = p.peach,
                        contentColor = p.onPeach
                    )
                ) {
                    Text("Save alarm", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun TimeStepperUnit(
    value: String,
    label: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    val p = LocalMorneloPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(p.pill)
                    .clickable(onClick = onMinus),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = p.textSecondary, modifier = Modifier.size(18.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                color = p.textPrimary
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(p.pill)
                    .clickable(onClick = onPlus),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = p.textSecondary, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = p.textMuted, fontSize = 10.sp)
    }
}

@Composable
private fun SelectPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val p = LocalMorneloPalette.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) p.peachSoft else p.pill)
            .border(1.dp, if (selected) p.peach else p.cardBorder, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = if (selected) p.peach else p.textSecondary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
