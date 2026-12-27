package com.mornelo.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import android.os.Build
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.R
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MissionKind
import com.mornelo.app.bridge.NextAlarmInfo
import com.mornelo.app.ui.theme.AlarmLayout
import com.mornelo.app.ui.theme.BlurIntensity
import com.mornelo.app.ui.theme.GlassStyle
import com.mornelo.app.ui.theme.HeroLayout
import com.mornelo.app.ui.theme.LocalMorneloPalette
import com.mornelo.app.ui.theme.LocalUiStyleConfig
import kotlin.math.PI
import kotlin.math.sin

enum class MorneloTab(val label: String, val icon: ImageVector) {
    ALARMS("Alarms", Icons.Rounded.Alarm),
    SLEEP("Sleep", Icons.Rounded.Bedtime),
    RHYTHM("Rhythm", Icons.Rounded.AutoGraph),
    SETTINGS("Settings", Icons.Rounded.Tune)
}

/**
 * Tactile iOS-style spring squish press animation for cards, pills, and controls.
 */
fun Modifier.iosPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "iosPressScale"
    )
    this.scale(scale)
}

enum class BackdropStyle(val key: String, val displayName: String, val subtitle: String) {
    MINIMAL("minimal", "Minimal", "Clean ambient glow"),
    AURORA("aurora", "Aurora", "Blurred color mesh"),
    STARLIGHT("starlight", "Starlight", "Soft night stars"),
    SOLID("solid", "Solid", "Pure OLED surface");

    companion object {
        fun fromKey(key: String?): BackdropStyle =
            entries.find { it.key == key } ?: MINIMAL
    }
}

/**
 * Lightweight backdrop with hardware-accelerated RenderEffect blur on Android 12+
 * and smooth radial-gradient fallback on Android 8–11.
 */
@Composable
fun AuroraGlassBackdrop(
    style: BackdropStyle = BackdropStyle.MINIMAL,
    modifier: Modifier = Modifier
) {
    val p = LocalMorneloPalette.current
    val cfg = LocalUiStyleConfig.current
    val blurDp = cfg.blurIntensity.radiusDp
    val useHwBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurDp > 0

    when (style) {
        BackdropStyle.SOLID -> {
            Box(modifier = modifier.fillMaxSize().background(p.background))
        }

        BackdropStyle.MINIMAL -> {
            val topGlow = p.peach.copy(alpha = if (p.isDark) 0.16f else 0.22f)
            val secondaryGlow = p.lavender.copy(alpha = if (p.isDark) 0.13f else 0.16f)
            val baseBottom = if (p.isDark) Color(0xFF040509) else p.background
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(p.background, p.background, baseBottom)))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (useHwBlur) Modifier.blur(blurDp.dp, BlurredEdgeTreatment.Unbounded) else Modifier
                        )
                ) {
                    val scale = if (useHwBlur) 0.52f else 0.92f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(topGlow, Color.Transparent),
                            center = Offset(size.width * 0.18f, size.height * 0.02f),
                            radius = size.width * scale
                        ),
                        center = Offset(size.width * 0.18f, size.height * 0.02f),
                        radius = size.width * scale
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(secondaryGlow, Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.12f),
                            radius = size.width * scale
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.12f),
                        radius = size.width * scale
                    )
                }
            }
        }

        BackdropStyle.AURORA -> {
            val animate = cfg.fluidAnimations
            val phase by if (animate) {
                val transition = rememberInfiniteTransition(label = "auroraMesh")
                transition.animateFloat(
                    initialValue = 0f,
                    targetValue = (2f * PI).toFloat(),
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 16000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "auroraPhase"
                )
            } else {
                remember { mutableFloatStateOf(0f) }
            }
            val driftX = sin(phase) * 0.08f
            val driftY = sin(phase * 0.7f + 1.2f) * 0.05f
            val baseBottom = if (p.isDark) Color(0xFF040509) else p.background

            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(p.background, baseBottom)))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (useHwBlur) Modifier.blur((blurDp * 1.15f).dp, BlurredEdgeTreatment.Unbounded) else Modifier
                        )
                ) {
                    val alphaBoost = if (useHwBlur) 0.56f else 0.34f
                    val orbs = listOf(
                        Triple(Offset(size.width * (0.20f + driftX), size.height * (0.14f + driftY)), size.width * 0.56f, p.orbOne.copy(alpha = alphaBoost)),
                        Triple(Offset(size.width * (0.85f - driftX), size.height * (0.30f - driftY)), size.width * 0.52f, p.orbTwo.copy(alpha = alphaBoost * 0.9f)),
                        Triple(Offset(size.width * (0.30f - driftX * 0.6f), size.height * (0.72f + driftY)), size.width * 0.58f, p.orbThree.copy(alpha = alphaBoost * 0.78f))
                    )
                    orbs.forEach { (center, radius, color) ->
                        if (useHwBlur) {
                            drawCircle(color = color, radius = radius * 0.62f, center = center)
                        } else {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(color, Color.Transparent),
                                    center = center,
                                    radius = radius * 1.35f
                                ),
                                radius = radius * 1.35f,
                                center = center
                            )
                        }
                    }
                }
            }
        }

        BackdropStyle.STARLIGHT -> {
            val phase by if (cfg.fluidAnimations) {
                val transition = rememberInfiniteTransition(label = "starTwinkle")
                transition.animateFloat(
                    initialValue = 0f,
                    targetValue = (2f * PI).toFloat(),
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 8000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "starPhase"
                )
            } else {
                remember { mutableFloatStateOf(0.8f) }
            }
            val stars = remember {
                List(46) { i ->
                    val fx = ((i * 73 + 19) % 100) / 100f
                    val fy = ((i * 41 + 7) % 88) / 100f
                    val r = 1.1f + (i % 3) * 0.7f
                    val offset = (i * 0.9f)
                    Triple(fx, fy, r to offset)
                }
            }
            val starBase = if (p.isDark) Color(0xFFF6F2EE) else p.lavender.copy(alpha = 0.55f)
            val bottomColor = if (p.isDark) Color(0xFF04050B) else p.background
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(p.background, bottomColor)))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (useHwBlur) Modifier.blur((blurDp * 0.8f).dp, BlurredEdgeTreatment.Unbounded) else Modifier)
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(p.heroStart.copy(alpha = if (p.isDark) 0.45f else 0.25f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.04f),
                            radius = size.width * 0.85f
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.04f),
                        radius = size.width * 0.85f
                    )
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    stars.forEach { (fx, fy, meta) ->
                        val (radius, offset) = meta
                        val alpha = (0.18f + 0.52f * ((sin(phase + offset) + 1f) * 0.5f))
                        drawCircle(
                            color = starBase.copy(alpha = alpha),
                            radius = radius.dp.toPx() * 0.65f,
                            center = Offset(fx * size.width, fy * size.height)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Multi-layered iOS liquid-glass card with translucent fill, top specular sheen, and gradient edge.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 28,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalMorneloPalette.current
    val cfg = LocalUiStyleConfig.current
    val shape = RoundedCornerShape((cornerRadius * cfg.cornerRoundness.scale).dp)
    val interaction = remember { MutableInteractionSource() }
    val hasClick = onClick != null || onLongClick != null
    val cardAlpha = when (cfg.glassStyle) {
        GlassStyle.GLASS -> when (cfg.blurIntensity) {
            BlurIntensity.DEEP -> if (p.isDark) 0.62f else 0.76f
            BlurIntensity.SOFT -> if (p.isDark) 0.76f else 0.86f
            BlurIntensity.OFF -> if (p.isDark) 0.92f else 0.94f
        }
        GlassStyle.MATTE -> if (p.isDark) 0.94f else 0.96f
        GlassStyle.OUTLINED -> if (p.isDark) 0.34f else 0.52f
    }
    val borderWidth = if (cfg.glassStyle == GlassStyle.OUTLINED) 1.15.dp else 0.8.dp
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            p.glassBorderTop.copy(alpha = if (cfg.glassStyle == GlassStyle.OUTLINED) 0.58f else p.glassBorderTop.alpha),
            p.glassBorderTop.copy(alpha = if (cfg.glassStyle == GlassStyle.MATTE) 0.06f else 0.14f),
            p.glassBorderBottom
        )
    )
    val surfaceBrush = Brush.verticalGradient(
        colors = listOf(
            p.glassSurface.copy(alpha = (cardAlpha + 0.06f).coerceAtMost(0.98f)),
            p.glassSurface.copy(alpha = cardAlpha)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (hasClick) Modifier.iosPressScale(interaction) else Modifier)
            .shadow(
                elevation = if (cfg.glassStyle == GlassStyle.OUTLINED) 0.dp else if (p.isDark) 8.dp else 12.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (p.isDark) 0.40f else 0.08f),
                spotColor = p.peach.copy(alpha = if (p.isDark) 0.08f else 0.12f)
            )
            .clip(shape)
            .background(surfaceBrush)
            .border(width = borderWidth, brush = borderBrush, shape = shape)
            .then(
                if (hasClick) {
                    Modifier.combinedClickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = { onClick?.invoke() },
                        onLongClick = onLongClick
                    )
                } else {
                    Modifier
                }
            )
    ) {
        // Delicate top specular highlight strip (gives crisp iOS glass refraction feel)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(p.glassSheenTop, Color.Transparent)
                    )
                )
        )
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NextAlarmHeroCard(
    nextAlarm: NextAlarmInfo?,
    alarm: Alarm?,
    use24Hour: Boolean,
    streakDays: Int,
    onClick: (() -> Unit)? = null
) {
    val p = LocalMorneloPalette.current
    val cfg = LocalUiStyleConfig.current
    if (cfg.heroLayout == HeroLayout.HIDDEN) return

    if (cfg.heroLayout == HeroLayout.MINIMAL && nextAlarm != null && alarm != null) {
        val (digits, period) = alarm.displayTime(use24Hour)
        GlassCard(cornerRadius = 24, onClick = onClick) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NEXT · ${nextAlarm.dayLabel.uppercase()} ${nextAlarm.countdownText.uppercase()}",
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = p.peach,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = nextAlarm.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = digits,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 28.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = p.textPrimary
                    )
                    if (period.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = period,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = p.peach,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }
            }
        }
        return
    }

    val shape = RoundedCornerShape((32 * cfg.cornerRoundness.scale).dp)
    val interaction = remember { MutableInteractionSource() }
    val animate = cfg.fluidAnimations
    val bob by if (animate) {
        val transition = rememberInfiniteTransition(label = "heroFloat")
        transition.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mascotBob"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    val dialSweep by if (animate) {
        val transition = rememberInfiniteTransition(label = "heroDialTrans")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 24000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "heroDial"
        )
    } else {
        remember { mutableFloatStateOf(30f) }
    }
    val borderBrush = Brush.linearGradient(
        colors = listOf(p.peach.copy(alpha = 0.42f), p.glassBorderTop.copy(alpha = 0.22f), p.lavender.copy(alpha = 0.36f))
    )
    val heroAlpha = when (cfg.glassStyle) {
        GlassStyle.OUTLINED -> 0.45f
        GlassStyle.GLASS -> if (cfg.blurIntensity == BlurIntensity.DEEP) 0.78f else 0.90f
        GlassStyle.MATTE -> 0.96f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.iosPressScale(interaction, pressedScale = 0.97f) else Modifier)
            .shadow(
                elevation = if (p.isDark) 20.dp else 18.dp,
                shape = shape,
                ambientColor = p.peach.copy(alpha = if (p.isDark) 0.24f else 0.18f),
                spotColor = p.lavender.copy(alpha = if (p.isDark) 0.22f else 0.18f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(p.heroStart.copy(alpha = heroAlpha), p.heroEnd.copy(alpha = heroAlpha))
                )
            )
            .border(0.9.dp, borderBrush, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
                } else {
                    Modifier
                }
            )
    ) {
        // Lightweight Mochy-inspired poster dial rings + ambient radial highlight behind mascot
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.peach.copy(alpha = if (p.isDark) 0.22f else 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.84f, size.height * 0.5f),
                    radius = size.height * 1.15f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(p.lavender.copy(alpha = if (p.isDark) 0.14f else 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.1f),
                    radius = size.width * 0.55f
                )
            )
            val cx = size.width - 66.dp.toPx()
            val cy = size.height * 0.5f
            val r1 = 56.dp.toPx()
            val r2 = 74.dp.toPx()
            drawCircle(
                color = p.glassBorderTop.copy(alpha = 0.14f),
                radius = r1,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = p.glassBorderTop.copy(alpha = 0.08f),
                radius = r2,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )
            drawArc(
                color = p.peach.copy(alpha = 0.55f),
                startAngle = dialSweep,
                sweepAngle = 64f,
                useCenter = false,
                topLeft = Offset(cx - r1, cy - r1),
                size = androidx.compose.ui.geometry.Size(r1 * 2f, r1 * 2f),
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .background(Brush.verticalGradient(listOf(p.glassSheenTop, Color.Transparent)))
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (nextAlarm != null) "${nextAlarm.dayLabel} · ${nextAlarm.countdownText}" else "All clear",
                        color = p.peach,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (streakDays > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = "Streak",
                                tint = p.butter,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "$streakDays",
                                color = p.butter,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (nextAlarm != null && alarm != null) {
                    val (digits, period) = alarm.displayTime(use24Hour)
                    Row(verticalAlignment = Alignment.Bottom) {
                        RollingTimeText(
                            text = digits,
                            fontSize = 48.sp,
                            color = p.textPrimary
                        )
                        if (period.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = period,
                                style = MaterialTheme.typography.titleMedium,
                                color = p.peach,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 9.dp)
                            )
                        }
                    }
                    Text(
                        text = nextAlarm.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.mornelo_mascot),
                    contentDescription = "Mornelo mascot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .offset(y = bob.dp)
                        .size(86.dp)
                        .shadow(16.dp, RoundedCornerShape(26.dp), spotColor = p.peach.copy(alpha = 0.4f))
                        .clip(RoundedCornerShape(26.dp))
                        .border(1.5.dp, p.glassBorderTop.copy(alpha = 0.6f), RoundedCornerShape(26.dp))
                )
            }
        }
    }
}

/**
 * Smooth iOS-wheel-style rolling text transition for changing digits and AM/PM labels.
 */
@Composable
fun RollingTimeText(
    text: String,
    fontSize: TextUnit,
    color: Color,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            val upward = targetState >= initialState
            val enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
            ) { h -> if (upward) h / 2 else -h / 2 } + fadeIn(tween(140))
            val exit = slideOutVertically(
                animationSpec = tween(150)
            ) { h -> if (upward) -h / 2 else h / 2 } + fadeOut(tween(120))
            (enter togetherWith exit).using(SizeTransform(clip = false))
        },
        modifier = modifier,
        label = "rollingTime"
    ) { value ->
        Text(
            text = value,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = fontSize),
            color = color
        )
    }
}

/**
 * Sleek iOS-style glass segmented AM / PM control with animated sliding highlight pill.
 */
@Composable
fun GlassSegmentedAmPm(
    isPm: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalMorneloPalette.current
    val shape = RoundedCornerShape(18.dp)
    val thumbOffset by animateDpAsState(
        targetValue = if (isPm) 50.dp else 4.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ampmOffset"
    )

    Box(
        modifier = modifier
            .size(width = 100.dp, height = 42.dp)
            .clip(shape)
            .background(p.pill)
            .border(1.dp, p.glassBorderTop.copy(alpha = 0.45f), shape),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(width = 46.dp, height = 34.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(p.peach)
        )
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            listOf(false to "AM", true to "PM").forEach { (pmValue, label) ->
                val active = isPm == pmValue
                val textColor by animateColorAsState(
                    targetValue = if (active) p.onPeach else p.textSecondary,
                    label = "ampmText"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onChange(pmValue) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun AlarmCard(
    alarm: Alarm,
    use24Hour: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    val p = LocalMorneloPalette.current
    val cfg = LocalUiStyleConfig.current
    val isCompact = cfg.alarmLayout == AlarmLayout.COMPACT
    val isVinyl = cfg.alarmLayout == AlarmLayout.VINYL
    val contentAlpha by animateFloatAsState(
        targetValue = if (alarm.enabled) 1f else 0.48f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "alarmAlpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (alarm.enabled) 1f else 0.99f,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow),
        label = "alarmScale"
    )
    val activeAccent by animateColorAsState(
        targetValue = if (alarm.enabled) p.peach.copy(alpha = 0.42f) else p.glassBorderTop.copy(alpha = 0.14f),
        animationSpec = tween(220),
        label = "alarmAccentBorder"
    )
    val baseAlpha = when (cfg.glassStyle) {
        GlassStyle.GLASS -> when (cfg.blurIntensity) {
            BlurIntensity.DEEP -> if (p.isDark) 0.58f else 0.72f
            BlurIntensity.SOFT -> if (p.isDark) 0.76f else 0.85f
            BlurIntensity.OFF -> if (p.isDark) 0.92f else 0.94f
        }
        GlassStyle.MATTE -> if (p.isDark) 0.94f else 0.96f
        GlassStyle.OUTLINED -> if (p.isDark) 0.28f else 0.45f
    }
    val (digits, period) = alarm.displayTime(use24Hour)
    val shape = RoundedCornerShape(((if (isCompact) 22 else 26) * cfg.cornerRoundness.scale).dp)
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .iosPressScale(interaction, pressedScale = 0.97f)
            .shadow(
                elevation = if (cfg.glassStyle == GlassStyle.OUTLINED) 0.dp else if (alarm.enabled && p.isDark) 12.dp else if (p.isDark) 4.dp else 10.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (p.isDark) 0.45f else 0.07f),
                spotColor = if (alarm.enabled) p.peach.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.08f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = if (alarm.enabled) {
                        listOf(
                            p.peachSoft.copy(alpha = if (p.isDark) 0.18f else 0.20f),
                            p.glassSurface.copy(alpha = baseAlpha)
                        )
                    } else {
                        listOf(
                            p.glassSurface.copy(alpha = (baseAlpha * 0.82f).coerceAtLeast(0.22f)),
                            p.glassSurface.copy(alpha = (baseAlpha * 0.70f).coerceAtLeast(0.18f))
                        )
                    }
                )
            )
            .border(
                width = if (cfg.glassStyle == GlassStyle.OUTLINED) 1.1.dp else 0.85.dp,
                brush = Brush.linearGradient(listOf(activeAccent, p.glassBorderBottom.copy(alpha = if (alarm.enabled) 0.35f else 0.08f))),
                shape = shape
            )
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = if (isCompact) 16.dp else 18.dp, vertical = if (isCompact) 12.dp else 16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isVinyl) {
                    Box(
                        modifier = Modifier.size(44.dp).alpha(contentAlpha),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(color = if (alarm.enabled) p.peachSoft else p.pill)
                            drawCircle(
                                color = if (alarm.enabled) p.peach.copy(alpha = 0.55f) else p.textMuted.copy(alpha = 0.28f),
                                radius = size.minDimension * 0.36f,
                                style = Stroke(width = 1.dp.toPx())
                            )
                            drawCircle(
                                color = if (alarm.enabled) p.peach else p.textMuted,
                                radius = size.minDimension * 0.14f
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f).alpha(contentAlpha)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = digits,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = if (isCompact) 30.sp else 38.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = if (isCompact) (-1.0).sp else (-1.4).sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = p.textPrimary
                        )
                        if (period.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = period,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isCompact) 11.sp else 13.sp,
                                color = if (alarm.enabled) p.peach else p.textMuted,
                                modifier = Modifier.padding(bottom = if (isCompact) 5.dp else 7.dp)
                            )
                        }
                    }
                    Text(
                        text = if (isCompact) {
                            "${alarm.label.ifBlank { "Morning alarm" }} · ${alarm.repeatSummary()}"
                        } else {
                            alarm.label.ifBlank { "Morning alarm" }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = p.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                MorneloPillToggle(checked = alarm.enabled, onCheckedChange = onToggle)
            }

            if (!isCompact) {
                Spacer(modifier = Modifier.height(8.dp))

                val metaParts = buildList {
                    add(alarm.repeatSummary())
                    add(alarm.soundDisplayName())
                    if (alarm.mission != MissionKind.NONE) add(alarm.mission.displayName)
                }
                Text(
                    text = metaParts.joinToString("  ·  "),
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 11.5.sp,
                    color = p.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.alpha(contentAlpha)
                )
            }
        }
    }
}

@Composable
fun MiniBadge(
    text: String,
    tint: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalMorneloPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(tint.copy(alpha = if (p.isDark) 0.16f else 0.13f))
            .border(0.8.dp, tint.copy(alpha = 0.28f), RoundedCornerShape(999.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = text,
            color = tint,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun MorneloPillToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val p = LocalMorneloPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val trackColor by animateColorAsState(
        targetValue = if (checked) p.peach else p.pill,
        animationSpec = tween(220),
        label = "toggleTrack"
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (pressed) 30.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "thumbWidth"
    )
    val thumbOffset by animateDpAsState(
        targetValue = when {
            checked && pressed -> 18.dp
            checked -> 24.dp
            else -> 3.dp
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        label = "toggleThumb"
    )

    Box(
        modifier = Modifier
            .size(width = 52.dp, height = 30.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .border(
                1.dp,
                if (checked) p.glassBorderTop.copy(alpha = 0.6f) else p.glassBorderTop.copy(alpha = 0.25f),
                RoundedCornerShape(999.dp)
            )
            .clickable(interactionSource = interaction, indication = null) {
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(width = thumbWidth, height = 24.dp)
                .shadow(4.dp, CircleShape)
                .clip(RoundedCornerShape(999.dp))
                .background(if (checked) p.onPeach else p.textPrimary.copy(alpha = 0.72f))
        )
    }
}

@Composable
fun DayPickerRow(
    mask: Int,
    onMaskChange: (Int) -> Unit
) {
    val p = LocalMorneloPalette.current
    val letters = listOf("M", "T", "W", "T", "F", "S", "S")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        letters.forEachIndexed { index, letter ->
            val bit = 1 shl index
            val selected = (mask and bit) != 0
            val interaction = remember { MutableInteractionSource() }
            val bg by animateColorAsState(if (selected) p.peach else p.pill, label = "dayBg")
            val fg by animateColorAsState(if (selected) p.onPeach else p.textSecondary, label = "dayFg")
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .iosPressScale(interaction, pressedScale = 0.90f)
                    .clip(CircleShape)
                    .background(bg)
                    .border(
                        1.dp,
                        if (selected) p.glassBorderTop.copy(alpha = 0.65f) else p.glassBorderTop.copy(alpha = 0.25f),
                        CircleShape
                    )
                    .clickable(interactionSource = interaction, indication = null) {
                        onMaskChange(if (selected) mask and bit.inv() else mask or bit)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    color = fg,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun FloatingPillNav(
    selectedTab: MorneloTab,
    onSelect: (MorneloTab) -> Unit,
    modifier: Modifier = Modifier,
    showUpdateBadge: Boolean = false
) {
    val p = LocalMorneloPalette.current
    val cfg = LocalUiStyleConfig.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val tabs = MorneloTab.entries
    val tabCount = tabs.size
    val dockShape = RoundedCornerShape(999.dp)
    val navAlpha = when (cfg.glassStyle) {
        GlassStyle.GLASS -> when (cfg.blurIntensity) {
            BlurIntensity.DEEP -> if (p.isDark) 0.72f else 0.84f
            BlurIntensity.SOFT -> if (p.isDark) 0.84f else 0.90f
            BlurIntensity.OFF -> 0.96f
        }
        GlassStyle.MATTE -> 0.96f
        GlassStyle.OUTLINED -> if (p.isDark) 0.56f else 0.74f
    }
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            p.glassBorderTop.copy(alpha = if (cfg.glassStyle == GlassStyle.OUTLINED) 0.62f else 0.42f),
            p.glassBorderTop.copy(alpha = 0.14f),
            p.glassBorderBottom
        )
    )

    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var dragCenterX by remember { mutableFloatStateOf(0f) }
    var previewIndex by remember { mutableIntStateOf(selectedTab.ordinal) }

    val slotWidthPx = if (trackWidthPx > 0f) trackWidthPx / tabCount else 0f
    val activeIndex = if (isHolding) previewIndex else selectedTab.ordinal
    val targetCenterX = if (isHolding && slotWidthPx > 0f) {
        dragCenterX.coerceIn(slotWidthPx / 2f, trackWidthPx - slotWidthPx / 2f)
    } else {
        slotWidthPx * (selectedTab.ordinal + 0.5f)
    }

    // Smooth liquid-glass tracking when sliding, snappy spring settle on tap or release.
    val animatedCenterX by animateFloatAsState(
        targetValue = targetCenterX,
        animationSpec = if (isHolding) {
            spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
        },
        label = "glassPillX"
    )
    val pillScaleX by animateFloatAsState(
        targetValue = if (isHolding) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "glassPillScaleX"
    )
    val pillScaleY by animateFloatAsState(
        targetValue = if (isHolding) 1.16f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "glassPillScaleY"
    )
    val dockScale by animateFloatAsState(
        targetValue = if (isHolding) 1.015f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "dockScale"
    )

    val pillFillBrush = Brush.verticalGradient(
        colors = if (isHolding) {
            listOf(
                p.peach.copy(alpha = if (p.isDark) 0.34f else 0.28f),
                Color.White.copy(alpha = if (p.isDark) 0.14f else 0.65f)
            )
        } else {
            listOf(
                p.peachSoft.copy(alpha = (p.peachSoft.alpha + 0.06f).coerceAtMost(0.45f)),
                p.peachSoft
            )
        }
    )
    val pillBorderBrush = Brush.verticalGradient(
        colors = if (isHolding) {
            listOf(Color.White.copy(alpha = 0.78f), p.peach.copy(alpha = 0.55f))
        } else {
            listOf(p.glassBorderTop.copy(alpha = 0.55f), p.peach.copy(alpha = 0.32f))
        }
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = cfg.dockLength.horizontalPaddingDp.dp)
            .scale(dockScale)
            .shadow(
                elevation = if (isHolding) 24.dp else if (p.isDark) 18.dp else 16.dp,
                shape = dockShape,
                ambientColor = Color.Black.copy(alpha = if (p.isDark) 0.45f else 0.14f),
                spotColor = if (isHolding) p.peach.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.15f)
            )
            .clip(dockShape)
            .background(p.navBar.copy(alpha = navAlpha))
            .border(0.9.dp, borderBrush, dockShape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .background(Brush.verticalGradient(listOf(p.glassSheenTop, Color.Transparent)))
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
                .height(58.dp)
                .onSizeChanged { trackWidthPx = it.width.toFloat() }
                .pointerInput(selectedTab, tabCount) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val sw = w / tabCount
                        isHolding = true
                        dragCenterX = down.position.x.coerceIn(sw / 2f, w - sw / 2f)
                        var lastIdx = (down.position.x / sw).toInt().coerceIn(0, tabCount - 1)
                        previewIndex = lastIdx
                        if (lastIdx != selectedTab.ordinal) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }

                        var released = false
                        try {
                            while (!released) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                if (change == null || !change.pressed) {
                                    released = true
                                } else {
                                    val x = change.position.x
                                    dragCenterX = x.coerceIn(sw / 2f, w - sw / 2f)
                                    val idx = (x / sw).toInt().coerceIn(0, tabCount - 1)
                                    if (idx != lastIdx) {
                                        lastIdx = idx
                                        previewIndex = idx
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    change.consume()
                                }
                            }
                        } finally {
                            isHolding = false
                        }

                        if (released) {
                            val target = tabs[previewIndex]
                            if (target != selectedTab) {
                                onSelect(target)
                            }
                        }
                    }
                }
        ) {
            // Sliding frosted liquid-glass indicator capsule
            if (slotWidthPx > 0f) {
                val pillWidthDp = with(density) { slotWidthPx.toDp() }
                val offsetX = (animatedCenterX - slotWidthPx / 2f).roundToInt()
                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetX, 0) }
                        .width(pillWidthDp)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp, vertical = 2.dp)
                        .scale(scaleX = pillScaleX, scaleY = pillScaleY)
                        .clip(RoundedCornerShape(999.dp))
                        .background(pillFillBrush)
                        .border(width = if (isHolding) 1.3.dp else 0.9.dp, brush = pillBorderBrush, shape = RoundedCornerShape(999.dp))
                )
            }

            // Equal-width tab items (icon + crisp label, just like iOS & Mochy Music)
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, tab ->
                    val highlighted = index == activeIndex
                    val fg by animateColorAsState(
                        targetValue = if (highlighted) p.peach else p.textMuted,
                        animationSpec = tween(160),
                        label = "navItemFg"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (highlighted && isHolding) 1.18f else if (highlighted) 1.08f else 0.96f,
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
                        label = "navIconScale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = fg,
                                modifier = Modifier.size(21.dp).scale(iconScale)
                            )
                            if (showUpdateBadge && tab == MorneloTab.SETTINGS) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 3.dp, y = (-2).dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(p.peach)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = fg,
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 10.sp,
                            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Shared glass dialog with a haptic 1–30 minute slider for picking any custom snooze duration.
 */
@Composable
fun CustomSnoozeDialog(
    title: String,
    currentMinutes: Int,
    onDismiss: () -> Unit,
    onApply: (Int) -> Unit
) {
    val p = LocalMorneloPalette.current
    val haptic = LocalHapticFeedback.current
    var minutes by remember { mutableIntStateOf(currentMinutes.coerceIn(1, 30)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.backgroundElevated,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(title, color = p.textPrimary, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$minutes",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 46.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = p.peach
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (minutes == 1) "min" else "mins",
                        style = MaterialTheme.typography.titleMedium,
                        color = p.textSecondary,
                        modifier = Modifier.padding(bottom = 9.dp)
                    )
                }

                Slider(
                    value = minutes.toFloat(),
                    onValueChange = { next ->
                        val rounded = next.roundToInt().coerceIn(1, 30)
                        if (rounded != minutes) {
                            minutes = rounded
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    valueRange = 1f..30f,
                    colors = SliderDefaults.colors(
                        thumbColor = p.peach,
                        activeTrackColor = p.peach,
                        inactiveTrackColor = p.pill
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("1m", "15m", "30m").forEach { mark ->
                        Text(
                            text = mark,
                            style = MaterialTheme.typography.labelMedium,
                            color = p.textMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(minutes) },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.peach, contentColor = p.onPeach)
            ) {
                Text("Apply", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = p.textSecondary)
            }
        }
    )
}
