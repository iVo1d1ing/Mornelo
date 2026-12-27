package com.mornelo.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.IntentCompat
import com.mornelo.app.alarm.CustomSoundStore
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MissionKind
import com.mornelo.app.bridge.SoundPreset
import com.mornelo.app.bridge.from12Hour
import com.mornelo.app.bridge.to12Hour
import com.mornelo.app.ui.components.CustomSnoozeDialog
import com.mornelo.app.ui.components.DayPickerRow
import com.mornelo.app.ui.components.GlassSegmentedAmPm
import com.mornelo.app.ui.components.MorneloPillToggle
import com.mornelo.app.ui.components.iosPressScale
import com.mornelo.app.ui.theme.LocalMorneloPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmEditorSheet(
    initial: Alarm,
    initialUse24Hour: Boolean,
    onDismiss: () -> Unit,
    onPreviewSound: (SoundPreset, String?) -> Unit,
    onStopPreview: () -> Unit = {},
    onAutoSave: (Alarm) -> Unit = {},
    onSave: (Alarm) -> Unit,
    onDelete: ((Long) -> Unit)?
) {
    val p = LocalMorneloPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditingExisting = initial.id != 0L

    var hour24 by remember(initial.id) { mutableIntStateOf(initial.hour) }
    var minute by remember(initial.id) { mutableIntStateOf(initial.minute) }
    var label by remember(initial.id) { mutableStateOf(initial.label) }
    var repeatDays by remember(initial.id) { mutableIntStateOf(initial.repeatDays) }
    var sound by remember(initial.id) { mutableStateOf(initial.sound) }
    var customSoundUri by remember(initial.id) { mutableStateOf(initial.customSoundUri) }
    var customSoundName by remember(initial.id) { mutableStateOf(initial.customSoundName) }
    var isImportingSound by remember(initial.id) { mutableStateOf(false) }
    var fadeIn by remember(initial.id) { mutableIntStateOf(initial.fadeInSeconds) }
    var snoozeMinutes by remember(initial.id) { mutableIntStateOf(initial.snoozeMinutes) }
    var vibrate by remember(initial.id) { mutableStateOf(initial.vibrate) }
    var mission by remember(initial.id) { mutableStateOf(initial.mission) }
    var lastSaved by remember(initial.id) { mutableStateOf(initial) }
    var showSavedBadge by remember(initial.id) { mutableStateOf(false) }
    var showQuickTypeDialog by remember(initial.id) { mutableStateOf(false) }
    var showCustomSnoozeDialog by remember(initial.id) { mutableStateOf(false) }
    val use24Hour = false

    val audioFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { pickedUri: Uri? ->
        if (pickedUri == null) return@rememberLauncherForActivityResult
        isImportingSound = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                CustomSoundStore.importFromDocumentUri(context, pickedUri)
            }
            isImportingSound = false
            result.onSuccess { imported ->
                val prevUri = customSoundUri
                if (!isEditingExisting && prevUri != null && prevUri != initial.customSoundUri) {
                    CustomSoundStore.deleteIfManaged(context, prevUri)
                }
                customSoundUri = imported.uri
                customSoundName = imported.displayName
                onPreviewSound(sound, imported.uri)
            }.onFailure { err ->
                Toast.makeText(
                    context,
                    err.message ?: "Couldn't use that audio file.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val ringtonePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val pickedUri = result.data?.let { data ->
            IntentCompat.getParcelableExtra(data, RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
        }
        if (pickedUri == null) return@rememberLauncherForActivityResult
        val prevUri = customSoundUri
        if (!isEditingExisting && prevUri != null && prevUri != initial.customSoundUri) {
            CustomSoundStore.deleteIfManaged(context, prevUri)
        }
        val title = CustomSoundStore.resolveRingtoneTitle(context, pickedUri)
        val uriStr = pickedUri.toString()
        customSoundUri = uriStr
        customSoundName = title
        onPreviewSound(sound, uriStr)
    }

    val (hour12, isPm) = to12Hour(hour24)

    fun buildUpdated(forceEnable: Boolean): Alarm = initial.copy(
        label = label.trim(),
        hour = hour24,
        minute = minute,
        enabled = if (forceEnable) true else initial.enabled,
        repeatDays = repeatDays,
        sound = sound,
        customSoundUri = customSoundUri,
        customSoundName = if (!customSoundUri.isNullOrBlank()) customSoundName else null,
        fadeInSeconds = fadeIn,
        snoozeMinutes = snoozeMinutes,
        vibrate = vibrate,
        mission = mission
    )

    fun discardUnsavedCustomSound() {
        if (!isEditingExisting && customSoundUri != null && customSoundUri != initial.customSoundUri) {
            CustomSoundStore.deleteIfManaged(context, customSoundUri)
        }
    }

    fun flushAndDismiss() {
        if (isEditingExisting) {
            val snapshot = buildUpdated(forceEnable = false)
            if (snapshot != lastSaved) {
                onAutoSave(snapshot)
                lastSaved = snapshot
            }
        } else {
            discardUnsavedCustomSound()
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                                .border(0.9.dp, p.mint.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val typeIx = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .iosPressScale(typeIx, 0.90f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.pill)
                            .border(0.8.dp, p.glassBorderTop.copy(alpha = 0.30f), RoundedCornerShape(999.dp))
                            .clickable(interactionSource = typeIx, indication = null) {
                                showQuickTypeDialog = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Keyboard,
                            contentDescription = "Type time",
                            tint = p.peach,
                            modifier = Modifier.size(16.dp)
                        )
                    }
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

            // Fast iOS-style infinite drum wheel picker with center lens highlight
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Brush.verticalGradient(listOf(p.heroStart.copy(alpha = 0.72f), p.glassSurface)))
                    .border(
                        0.9.dp,
                        Brush.linearGradient(listOf(p.glassBorderTop, p.glassBorderBottom)),
                        RoundedCornerShape(30.dp)
                    )
                    .padding(vertical = 14.dp, horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        // Frosted center highlight pill spanning across the wheel row
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(p.peachSoft.copy(alpha = if (p.isDark) 0.24f else 0.20f))
                                .border(0.9.dp, p.peach.copy(alpha = 0.38f), RoundedCornerShape(18.dp))
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            key(use24Hour) {
                                val hourValues = remember(use24Hour) {
                                    if (use24Hour) (0..23).toList() else (1..12).toList()
                                }
                                val selectedHourVal = if (use24Hour) hour24 else hour12
                                WheelNumberPicker(
                                    values = hourValues,
                                    selectedValue = selectedHourVal,
                                    format = { v -> if (use24Hour) "%02d".format(v) else "%d".format(v) },
                                    onValueChange = { next ->
                                        hour24 = if (use24Hour) next else from12Hour(next, isPm)
                                    },
                                    modifier = Modifier.width(86.dp)
                                )
                            }

                            Text(
                                text = ":",
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp),
                                color = p.peach,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )

                            val minuteValues = remember { (0..59).toList() }
                            WheelNumberPicker(
                                values = minuteValues,
                                selectedValue = minute,
                                format = { v -> "%02d".format(v) },
                                onValueChange = { next -> minute = next },
                                modifier = Modifier.width(86.dp)
                            )

                            if (!use24Hour) {
                                Spacer(modifier = Modifier.width(12.dp))
                                GlassSegmentedAmPm(
                                    isPm = isPm,
                                    onChange = { nextIsPm -> hour24 = from12Hour(hour12, nextIsPm) }
                                )
                            }
                        }
                    }
                }
            }

            // One-tap quick relative nap chips + morning presets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15 to "+15m", 30 to "+30m", 60 to "+1h", 480 to "+8h").forEach { (offsetMin, text) ->
                        SelectPill(
                            text = text,
                            selected = false,
                            accentMint = true,
                            onClick = {
                                val cal = Calendar.getInstance()
                                cal.add(Calendar.MINUTE, offsetMin)
                                hour24 = cal.get(Calendar.HOUR_OF_DAY)
                                minute = cal.get(Calendar.MINUTE)
                            }
                        )
                    }
                    val presets = if (use24Hour) {
                        listOf(
                            Triple(5, 30, "05:30"),
                            Triple(6, 0, "06:00"),
                            Triple(6, 30, "06:30"),
                            Triple(7, 0, "07:00"),
                            Triple(7, 30, "07:30"),
                            Triple(8, 0, "08:00"),
                            Triple(8, 30, "08:30"),
                            Triple(21, 0, "21:00")
                        )
                    } else {
                        listOf(
                            Triple(5, 30, "5:30 AM"),
                            Triple(6, 0, "6:00 AM"),
                            Triple(6, 30, "6:30 AM"),
                            Triple(7, 0, "7:00 AM"),
                            Triple(7, 30, "7:30 AM"),
                            Triple(8, 0, "8:00 AM"),
                            Triple(8, 30, "8:30 AM"),
                            Triple(21, 0, "9:00 PM")
                        )
                    }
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
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SelectPill("Once", repeatDays == 0) { repeatDays = 0 }
                    SelectPill("Weekdays", repeatDays == 0b0011111) { repeatDays = 0b0011111 }
                    SelectPill("Weekends", repeatDays == 0b1100000) { repeatDays = 0b1100000 }
                    SelectPill("Every day", repeatDays == 0x7F) { repeatDays = 0x7F }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Wake-up sound", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                val usingCustomSound = !customSoundUri.isNullOrBlank()
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SoundPreset.entries.forEach { preset ->
                        val selected = !usingCustomSound && preset == sound
                        val interaction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .iosPressScale(interaction, 0.94f)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) p.peachSoft else p.pill)
                                .border(
                                    0.9.dp,
                                    if (selected) p.peach else p.glassBorderTop.copy(alpha = 0.25f),
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable(interactionSource = interaction, indication = null) {
                                    if (!isEditingExisting && customSoundUri != null && customSoundUri != initial.customSoundUri) {
                                        CustomSoundStore.deleteIfManaged(context, customSoundUri)
                                    }
                                    sound = preset
                                    customSoundUri = null
                                    customSoundName = null
                                    onPreviewSound(preset, null)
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

                if (usingCustomSound) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(p.peachSoft)
                            .border(1.dp, p.peach, RoundedCornerShape(20.dp))
                            .clickable { onPreviewSound(sound, customSoundUri) }
                            .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = p.peach,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = customSoundName?.takeIf { it.isNotBlank() } ?: "Custom sound",
                                style = MaterialTheme.typography.labelLarge,
                                color = p.peach,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Tap to preview · falls back to ${sound.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onPreviewSound(sound, customSoundUri) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Preview custom sound",
                                tint = p.peach,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onStopPreview()
                                if (!isEditingExisting && customSoundUri != initial.customSoundUri) {
                                    CustomSoundStore.deleteIfManaged(context, customSoundUri)
                                }
                                customSoundUri = null
                                customSoundName = null
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove custom sound",
                                tint = p.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val fileIx = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .iosPressScale(fileIx, 0.94f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.pill)
                            .border(1.dp, p.glassBorderTop.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
                            .clickable(
                                interactionSource = fileIx,
                                indication = null,
                                enabled = !isImportingSound
                            ) {
                                audioFilePicker.launch(arrayOf("audio/*"))
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isImportingSound) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = p.peach
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AudioFile,
                                contentDescription = null,
                                tint = p.lavender,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = if (isImportingSound) "Importing..." else "Audio file",
                            color = p.textSecondary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    val sysIx = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .iosPressScale(sysIx, 0.94f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.pill)
                            .border(1.dp, p.glassBorderTop.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
                            .clickable(interactionSource = sysIx, indication = null) {
                                val existingUri = customSoundUri
                                    ?.takeIf { it.startsWith("content://") }
                                    ?.let { runCatching { Uri.parse(it) }.getOrNull() }
                                val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Choose alarm tone")
                                    if (existingUri != null) {
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
                                    }
                                }
                                ringtonePicker.launch(intent)
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = p.lavender,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "System tone",
                            color = p.textSecondary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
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
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Snooze", style = MaterialTheme.typography.titleMedium, color = p.textPrimary)
                    listOf(5, 10, 15).forEach { mins ->
                        SelectPill("${mins}m", snoozeMinutes == mins) { snoozeMinutes = mins }
                    }
                    val isCustomSnooze = snoozeMinutes !in listOf(5, 10, 15)
                    SelectPill(
                        text = if (isCustomSnooze) "${snoozeMinutes}m" else "Custom",
                        selected = isCustomSnooze,
                        accentMint = true
                    ) {
                        showCustomSnoozeDialog = true
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                MorneloPillToggle(checked = vibrate, onCheckedChange = { vibrate = it })
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isEditingExisting) {
                    TextButton(
                        onClick = {
                            discardUnsavedCustomSound()
                            onDismiss()
                        },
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

    if (showQuickTypeDialog) {
        QuickTypeTimeDialog(
            use24Hour = use24Hour,
            initialIsPm = isPm,
            onDismiss = { showQuickTypeDialog = false },
            onApply = { h, m ->
                hour24 = h
                minute = m
                showQuickTypeDialog = false
            }
        )
    }

    if (showCustomSnoozeDialog) {
        CustomSnoozeDialog(
            title = "Custom snooze",
            currentMinutes = snoozeMinutes,
            onDismiss = { showCustomSnoozeDialog = false },
            onApply = { mins ->
                snoozeMinutes = mins
                showCustomSnoozeDialog = false
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WheelNumberPicker(
    values: List<Int>,
    selectedValue: Int,
    format: (Int) -> String,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalMorneloPalette.current
    val haptic = LocalHapticFeedback.current
    val count = values.size
    val loopMultiplier = 200
    val virtualCount = count * loopMultiplier
    val initialOffset = (selectedValue.let { values.indexOf(it) }.coerceAtLeast(0))
    val baseStart = remember(count) { count * (loopMultiplier / 2) + initialOffset }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (baseStart - 1).coerceAtLeast(0))
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val centerVirtualIndex by remember {
        derivedStateOf {
            val layout = listState.layoutInfo
            val visible = layout.visibleItemsInfo
            if (visible.isEmpty()) return@derivedStateOf baseStart
            val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
            visible.minByOrNull { item -> abs((item.offset + item.size / 2) - viewportCenter) }?.index ?: baseStart
        }
    }

    // Track user wheel scrolling -> emit haptic tick & update alarm value smoothly
    var lastHapticIdx by remember { mutableIntStateOf(centerVirtualIndex) }
    LaunchedEffect(centerVirtualIndex, listState.isScrollInProgress) {
        val realVal = values[((centerVirtualIndex % count) + count) % count]
        if (listState.isScrollInProgress) {
            if (centerVirtualIndex != lastHapticIdx) {
                lastHapticIdx = centerVirtualIndex
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            if (realVal != selectedValue) {
                onValueChange(realVal)
            }
        } else if (realVal != selectedValue && centerVirtualIndex != lastHapticIdx) {
            lastHapticIdx = centerVirtualIndex
            onValueChange(realVal)
        }
    }

    // External changes (quick presets, +15m nap chips, direct typing) smoothly jump the wheel
    LaunchedEffect(selectedValue) {
        val currentReal = values[((centerVirtualIndex % count) + count) % count]
        if (currentReal != selectedValue && !listState.isScrollInProgress) {
            val targetIdx = values.indexOf(selectedValue).coerceAtLeast(0)
            val currentBase = (centerVirtualIndex / count) * count
            val candidates = listOf(currentBase + targetIdx, currentBase - count + targetIdx, currentBase + count + targetIdx)
            val nearest = candidates.minByOrNull { abs(it - centerVirtualIndex) } ?: (baseStart)
            listState.animateScrollToItem((nearest - 1).coerceAtLeast(0))
            lastHapticIdx = nearest
        }
    }

    LazyColumn(
        state = listState,
        flingBehavior = snapBehavior,
        contentPadding = PaddingValues(vertical = 0.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.height(156.dp)
    ) {
        items(count = virtualCount, key = { it }) { vIndex ->
            val realVal = values[((vIndex % count) + count) % count]
            val isCenter = vIndex == centerVirtualIndex
            Box(
                modifier = Modifier
                    .height(52.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = format(realVal),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = if (isCenter) 38.sp else 26.sp,
                        fontWeight = if (isCenter) FontWeight.ExtraBold else FontWeight.Medium,
                        letterSpacing = (-1.0).sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isCenter) p.textPrimary else p.textMuted,
                    modifier = Modifier
                        .alpha(if (isCenter) 1f else 0.36f)
                        .scale(if (isCenter) 1f else 0.86f)
                )
            }
        }
    }
}

@Composable
private fun QuickTypeTimeDialog(
    use24Hour: Boolean,
    initialIsPm: Boolean,
    onDismiss: () -> Unit,
    onApply: (hour24: Int, minute: Int) -> Unit
) {
    val p = LocalMorneloPalette.current
    var raw by remember { mutableStateOf("") }
    var isPm by remember { mutableStateOf(initialIsPm) }
    val focusRequester = remember { FocusRequester() }

    val parsed = remember(raw, use24Hour, isPm) { parseQuickTime(raw, use24Hour, isPm) }

    LaunchedEffect(Unit) {
        delay(120L)
        runCatching { focusRequester.requestFocus() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.backgroundElevated,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text("Type alarm time", color = p.textPrimary, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Type digits like 630, 745, or 1930.",
                    color = p.textSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = raw,
                    onValueChange = { next ->
                        raw = next.filter { it.isDigit() || it == ':' }.take(5)
                    },
                    singleLine = true,
                    placeholder = { Text(if (use24Hour) "e.g. 0730 or 1930" else "e.g. 630 or 745") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { parsed?.let { onApply(it.first, it.second) } }
                    ),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = p.peach,
                        unfocusedBorderColor = p.glassBorderTop.copy(alpha = 0.3f),
                        focusedTextColor = p.textPrimary,
                        unfocusedTextColor = p.textPrimary,
                        cursorColor = p.peach
                    ),
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
                )
                if (!use24Hour) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        GlassSegmentedAmPm(isPm = isPm, onChange = { isPm = it })
                    }
                }
                val preview = parsed?.let { (h, m) ->
                    if (use24Hour) {
                        "%02d:%02d".format(h, m)
                    } else {
                        val (h12, pm) = to12Hour(h)
                        "%d:%02d %s".format(h12, m, if (pm) "PM" else "AM")
                    }
                } ?: "—"
                Text(
                    text = "Sets: $preview",
                    color = if (parsed != null) p.peach else p.textMuted,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { parsed?.let { onApply(it.first, it.second) } },
                enabled = parsed != null,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.peach, contentColor = p.onPeach)
            ) {
                Text("Set", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = p.textSecondary)
            }
        }
    )
}

private fun parseQuickTime(input: String, use24Hour: Boolean, isPm: Boolean): Pair<Int, Int>? {
    val cleaned = input.trim()
    if (cleaned.isEmpty()) return null
    val (hRaw, mRaw) = if (cleaned.contains(':')) {
        val parts = cleaned.split(':')
        if (parts.size != 2 || parts[0].isEmpty() || parts[1].isEmpty()) return null
        (parts[0].toIntOrNull() ?: return null) to (parts[1].toIntOrNull() ?: return null)
    } else {
        when (cleaned.length) {
            1, 2 -> (cleaned.toIntOrNull() ?: return null) to 0
            3 -> (cleaned.substring(0, 1).toIntOrNull() ?: return null) to (cleaned.substring(1).toIntOrNull() ?: return null)
            4 -> (cleaned.substring(0, 2).toIntOrNull() ?: return null) to (cleaned.substring(2).toIntOrNull() ?: return null)
            else -> return null
        }
    }
    if (mRaw !in 0..59) return null
    return if (use24Hour || hRaw in 13..23 || hRaw == 0) {
        if (hRaw in 0..23) hRaw to mRaw else null
    } else {
        if (hRaw in 1..12) from12Hour(hRaw, isPm) to mRaw else null
    }
}

@Composable
private fun SelectPill(
    text: String,
    selected: Boolean,
    accentMint: Boolean = false,
    onClick: () -> Unit
) {
    val p = LocalMorneloPalette.current
    val accent = if (accentMint) p.mint else p.peach
    val softBg = if (accentMint) p.mint.copy(alpha = 0.14f) else p.peachSoft
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .iosPressScale(interaction, 0.93f)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) softBg else if (accentMint) softBg.copy(alpha = 0.6f) else p.pill)
            .border(
                0.9.dp,
                if (selected) accent else if (accentMint) accent.copy(alpha = 0.35f) else p.glassBorderTop.copy(alpha = 0.25f),
                RoundedCornerShape(999.dp)
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = if (selected || accentMint) accent else p.textSecondary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}
