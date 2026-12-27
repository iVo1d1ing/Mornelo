package com.mornelo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MissionKind
import com.mornelo.app.bridge.SoundPreset
import com.mornelo.app.bridge.from12Hour
import com.mornelo.app.bridge.to12Hour
import com.mornelo.app.ui.components.DayPickerRow
import com.mornelo.app.ui.components.GlassSegmentedAmPm
import com.mornelo.app.ui.components.MorneloPillToggle
import com.mornelo.app.ui.components.RollingTimeText
import com.mornelo.app.ui.components.iosPressScale
import com.mornelo.app.ui.theme.LocalMorneloPalette
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmEditorSheet(
    initial: Alarm,
    initialUse24Hour: Boolean,
    onDismiss: () -> Unit,
    onPreviewSound: (SoundPreset) -> Unit,
    onAutoSave: (Alarm) -> Unit = {},
    onSave: (Alarm) -> Unit,
    onDelete: ((Long) -> Unit)?
) {
    val p = LocalMorneloPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditingExisting = initial.id != 0L

    var hour24 by remember(initial.id) { mutableIntStateOf(initial.hour) }
    var minute by remember(initial.id) { mutableIntStateOf(initial.minute) }
    var use24Hour by remember(initial.id) { mutableStateOf(initialUse24Hour) }
    var label by remember(initial.id) { mutableStateOf(initial.label) }
    var repeatDays by remember(initial.id) { mutableIntStateOf(initial.repeatDays) }
    var sound by remember(initial.id) { mutableStateOf(initial.sound) }
    var fadeIn by remember(initial.id) { mutableIntStateOf(initial.fadeInSeconds) }
    var snoozeMinutes by remember(initial.id) { mutableIntStateOf(initial.snoozeMinutes) }
    var vibrate by remember(initial.id) { mutableStateOf(initial.vibrate) }
    var mission by remember(initial.id) { mutableStateOf(initial.mission) }
    var lastSaved by remember(initial.id) { mutableStateOf(initial) }
    var showSavedBadge by remember(initial.id) { mutableStateOf(false) }

    val (hour12, isPm) = to12Hour(hour24)

    fun buildUpdated(forceEnable: Boolean): Alarm = initial.copy(
        label = label.trim(),
        hour = hour24,
        minute = minute,
        enabled = if (forceEnable) true else initial.enabled,
        repeatDays = repeatDays,
        sound = sound,
        fadeInSeconds = fadeIn,
        snoozeMinutes = snoozeMinutes,
        vibrate = vibrate,
        mission = mission
    )

    fun flushAndDismiss() {
        if (isEditingExisting) {
            val snapshot = buildUpdated(forceEnable = false)
            if (snapshot != lastSaved) {
                onAutoSave(snapshot)
                lastSaved = snapshot
            }
        }
        onDismiss()
    }

    // Auto-save live whenever editing a pre-made alarm so changes are never lost.
    if (isEditingExisting) {
        val currentSnapshot = buildUpdated(forceEnable = false)
        LaunchedEffect(currentSnapshot) {
            if (currentSnapshot != lastSaved) {
                delay(250L)
                onAutoSave(currentSnapshot)
                lastSaved = currentSnapshot
                showSavedBadge = true
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = ::flushAndDismiss,
        sheetState = sheetState,
        containerColor = p.backgroundElevated,
        shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isEditingExisting) "Edit Alarm" else "New Alarm",
                        style = MaterialTheme.typography.titleLarge,
                        color = p.textPrimary
                    )
                    if (isEditingExisting && showSavedBadge) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(p.mint.copy(alpha = 0.16f))
                                .border(1.dp, p.mint.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Saved",
                                style = MaterialTheme.typography.labelMedium,
                                color = p.mint,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SelectPill(
                        text = if (use24Hour) "24h" else "AM/PM",
                        selected = true,
                        onClick = { use24Hour = !use24Hour }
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
            }

            // Liquid-glass time card with rolling digits + AM/PM segmented toggle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Brush.verticalGradient(listOf(p.heroStart, p.glassSurface)))
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(p.glassBorderTop, p.glassBorderBottom)),
                        RoundedCornerShape(30.dp)
                    )
                    .padding(vertical = 20.dp, horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TimeStepperUnit(
                            value = if (use24Hour) "%02d".format(hour24) else "%d".format(hour12),
                            label = "HOUR",
                            onMinus = {
                                hour24 = if (use24Hour) {
                                    (hour24 + 23) % 24
                                } else {
                                    val prev12 = if (hour12 == 1) 12 else hour12 - 1
                                    from12Hour(prev12, isPm)
                                }
                            },
                            onPlus = {
                                hour24 = if (use24Hour) {
                                    (hour24 + 1) % 24
                                } else {
                                    val next12 = if (hour12 == 12) 1 else hour12 + 1
                                    from12Hour(next12, isPm)
                                }
                            }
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

                    if (!use24Hour) {
                        GlassSegmentedAmPm(
                            isPm = isPm,
                            onChange = { nextIsPm -> hour24 = from12Hour(hour12, nextIsPm) }
                        )
                    }
                }
            }

            // Quick time pills (respect AM/PM vs 24h)
            val presets = if (use24Hour) {
                listOf(Triple(6, 30, "06:30"), Triple(7, 0, "07:00"), Triple(7, 30, "07:30"), Triple(8, 0, "08:00"))
            } else {
                listOf(
                    Triple(6, 30, "6:30 AM"),
                    Triple(7, 0, "7:00 AM"),
                    Triple(7, 30, "7:30 AM"),
                    Triple(21, 0, "9:00 PM")
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { (h, m, text) ->
                    SelectPill(
                        text = text,
                        selected = hour24 == h && minute == m,
                        onClick = {
                            hour24 = h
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
                    unfocusedBorderColor = p.glassBorderTop.copy(alpha = 0.25f),
                    focusedTextColor = p.textPrimary,
                    unfocusedTextColor = p.textPrimary,
                    focusedLabelColor = p.peach,
                    unfocusedLabelColor = p.textMuted,
                    cursorColor = p.peach
                ),
                modifier = Modifier.fillMaxWidth()
            )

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

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Wake-up sound", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SoundPreset.entries.forEach { preset ->
                        val selected = preset == sound
                        val interaction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .iosPressScale(interaction, 0.94f)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) p.peachSoft else p.pill)
                                .border(
                                    1.dp,
                                    if (selected) p.peach else p.glassBorderTop.copy(alpha = 0.25f),
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable(interactionSource = interaction, indication = null) {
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Snooze", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                    listOf(5, 10, 15).forEach { mins ->
                        SelectPill("${mins}m", snoozeMinutes == mins) { snoozeMinutes = mins }
                    }
                }
                MorneloPillToggle(checked = vibrate, onCheckedChange = { vibrate = it })
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isEditingExisting) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Text("Cancel", color = p.textSecondary, fontWeight = FontWeight.SemiBold)
                    }
                }
                val saveInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        if (isEditingExisting) {
                            flushAndDismiss()
                        } else {
                            onSave(buildUpdated(forceEnable = true))
                        }
                    },
                    interactionSource = saveInteraction,
                    modifier = Modifier.weight(2f).height(52.dp).iosPressScale(saveInteraction, 0.96f),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = p.peach,
                        contentColor = p.onPeach
                    )
                ) {
                    Text(
                        text = if (isEditingExisting) "Done" else "Save alarm",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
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
    val minusIx = remember { MutableInteractionSource() }
    val plusIx = remember { MutableInteractionSource() }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .iosPressScale(minusIx, 0.88f)
                    .clip(CircleShape)
                    .background(p.pill)
                    .border(1.dp, p.glassBorderTop.copy(alpha = 0.35f), CircleShape)
                    .clickable(interactionSource = minusIx, indication = null, onClick = onMinus),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = p.textSecondary, modifier = Modifier.size(18.dp))
            }
            RollingTimeText(
                text = value,
                fontSize = 44.sp,
                color = p.textPrimary
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .iosPressScale(plusIx, 0.88f)
                    .clip(CircleShape)
                    .background(p.pill)
                    .border(1.dp, p.glassBorderTop.copy(alpha = 0.35f), CircleShape)
                    .clickable(interactionSource = plusIx, indication = null, onClick = onPlus),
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
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .iosPressScale(interaction, 0.93f)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) p.peachSoft else p.pill)
            .border(
                1.dp,
                if (selected) p.peach else p.glassBorderTop.copy(alpha = 0.25f),
                RoundedCornerShape(999.dp)
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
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
