package com.mornelo.app

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.alarm.AlarmRingingService
import com.mornelo.app.alarm.AlarmScheduler
import com.mornelo.app.alarm.MorneloStorage
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MissionKind
import com.mornelo.app.bridge.MorneloCoreBridge
import com.mornelo.app.ui.components.AuroraGlassBackdrop
import com.mornelo.app.ui.components.BackdropStyle
import com.mornelo.app.ui.components.iosPressScale
import com.mornelo.app.update.AppUpdater
import com.mornelo.app.ui.theme.LocalMorneloPalette
import com.mornelo.app.ui.theme.MorneloTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sqrt

class AlarmRingingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        val snoozesRemaining = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_REMAINING, 3)
        val isTest = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_TEST, false)

        val state = MorneloStorage.load(this)
        val alarm = state.alarms.find { it.id == alarmId } ?: Alarm(
            id = -1L,
            label = if (isTest) "Test wake-up" else "Morning sunrise",
            mission = MissionKind.MATH_EASY
        )

        val challenge = MorneloCoreBridge.createMission(alarm.mission, System.currentTimeMillis() xor alarm.id)
        val backdropStyle = BackdropStyle.fromKey(AppUpdater.loadBackdropStyle(this))

        setContent {
            MorneloTheme(themeStyle = state.settings.themeStyle) {
                RingingScreen(
                    label = alarm.label.ifBlank { "Morning sunrise" },
                    backdropStyle = backdropStyle,
                    use24Hour = state.settings.use24Hour,
                    challengeKind = challenge.kind,
                    prompt = challenge.prompt,
                    targetCount = challenge.targetCount,
                    snoozesRemaining = snoozesRemaining,
                    snoozeMinutes = alarm.snoozeMinutes,
                    onValidate = { answer -> MorneloCoreBridge.checkMission(challenge, answer) },
                    onDismiss = {
                        if (!isTest) {
                            val updated = MorneloCoreBridge.recordWakeup(state)
                            MorneloStorage.save(this, updated)
                        }
                        AlarmRingingService.stop(this)
                        finish()
                    },
                    onSnooze = {
                        if (!isTest && snoozesRemaining > 0) {
                            AlarmScheduler.scheduleSnooze(this, alarm.id, alarm.snoozeMinutes, snoozesRemaining - 1)
                        }
                        AlarmRingingService.stop(this)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun RingingScreen(
    label: String,
    backdropStyle: BackdropStyle,
    use24Hour: Boolean,
    challengeKind: MissionKind,
    prompt: String,
    targetCount: Int,
    snoozesRemaining: Int,
    snoozeMinutes: Int,
    onValidate: (String) -> Boolean,
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    val p = LocalMorneloPalette.current
    val context = LocalContext.current
    var clockDigits by remember { mutableStateOf("") }
    var clockPeriod by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    var wrongHint by remember { mutableStateOf(false) }
    var shakes by remember { mutableIntStateOf(0) }

    val transition = rememberInfiniteTransition(label = "haloPulse")
    val outerPulse by transition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "outerHalo"
    )
    val innerPulse by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "innerHalo"
    )

    LaunchedEffect(use24Hour) {
        val digitFmt = SimpleDateFormat(if (use24Hour) "HH:mm" else "h:mm", Locale.getDefault())
        val periodFmt = SimpleDateFormat("a", Locale.getDefault())
        while (true) {
            val now = Date()
            clockDigits = digitFmt.format(now)
            clockPeriod = if (use24Hour) "" else periodFmt.format(now).uppercase(Locale.getDefault())
            delay(1000L)
        }
    }

    if (challengeKind == MissionKind.SHAKE) {
        DisposableEffect(Unit) {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            var lastShake = 0L
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    val gForce = sqrt((x * x + y * y + z * z).toDouble()) / SensorManager.GRAVITY_EARTH
                    val now = System.currentTimeMillis()
                    if (gForce > 2.0 && now - lastShake > 300L) {
                        lastShake = now
                        shakes++
                        if (onValidate(shakes.toString())) {
                            onDismiss()
                        }
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            accel?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AuroraGlassBackdrop(style = backdropStyle)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "MORNELO",
                    style = MaterialTheme.typography.labelMedium,
                    color = p.peach,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
                    color = p.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = clockDigits,
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 68.sp),
                        color = p.textPrimary
                    )
                    if (clockPeriod.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = clockPeriod,
                            style = MaterialTheme.typography.titleLarge,
                            color = p.peach,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }
            }

            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(236.dp)
                        .scale(outerPulse)
                        .clip(CircleShape)
                        .background(p.lavender.copy(alpha = 0.14f))
                        .border(1.dp, p.glassBorderTop.copy(alpha = 0.25f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(192.dp)
                        .scale(innerPulse)
                        .clip(CircleShape)
                        .background(p.peach.copy(alpha = 0.18f))
                )
                Image(
                    painter = painterResource(id = R.drawable.mornelo_mascot),
                    contentDescription = "Mornelo mascot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(148.dp)
                        .clip(RoundedCornerShape(42.dp))
                        .border(2.5.dp, p.glassBorderTop.copy(alpha = 0.75f), RoundedCornerShape(42.dp))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(p.glassSurface)
                    .border(1.dp, p.glassBorderTop.copy(alpha = 0.45f), RoundedCornerShape(30.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val btnIx = remember { MutableInteractionSource() }
                when (challengeKind) {
                    MissionKind.NONE -> {
                        Button(
                            onClick = onDismiss,
                            interactionSource = btnIx,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.peach, contentColor = p.onPeach),
                            modifier = Modifier.fillMaxWidth().height(56.dp).iosPressScale(btnIx, 0.95f)
                        ) {
                            Text("Wake up", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                    }

                    MissionKind.SHAKE -> {
                        Text(
                            text = "$shakes / $targetCount shakes",
                            style = MaterialTheme.typography.headlineMedium,
                            color = p.butter
                        )
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.textSecondary
                        )
                    }

                    MissionKind.MATH_EASY, MissionKind.MATH_MEDIUM, MissionKind.TYPING -> {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.titleLarge,
                            color = p.butter,
                            textAlign = TextAlign.Center
                        )
                        OutlinedTextField(
                            value = input,
                            onValueChange = {
                                input = it
                                wrongHint = false
                            },
                            singleLine = true,
                            isError = wrongHint,
                            placeholder = {
                                Text(
                                    if (challengeKind == MissionKind.TYPING) "Type the phrase above" else "Enter your answer"
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = p.peach,
                                unfocusedBorderColor = p.glassBorderTop.copy(alpha = 0.25f),
                                focusedTextColor = p.textPrimary,
                                unfocusedTextColor = p.textPrimary,
                                cursorColor = p.peach
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (wrongHint) {
                            Text(
                                "Almost! Try again to wake up.",
                                style = MaterialTheme.typography.labelMedium,
                                color = p.rose
                            )
                        }
                        Button(
                            onClick = {
                                if (onValidate(input)) onDismiss() else wrongHint = true
                            },
                            interactionSource = btnIx,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.peach, contentColor = p.onPeach),
                            modifier = Modifier.fillMaxWidth().height(54.dp).iosPressScale(btnIx, 0.95f)
                        ) {
                            Text("Check & wake up", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                if (snoozesRemaining > 0) {
                    TextButton(onClick = onSnooze) {
                        Text(
                            text = "Snooze ${snoozeMinutes}m ($snoozesRemaining left)",
                            color = p.textSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
