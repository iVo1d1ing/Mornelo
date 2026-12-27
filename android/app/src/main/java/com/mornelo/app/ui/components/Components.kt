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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.mornelo.app.ui.theme.LocalMorneloPalette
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
    MINIMAL("minimal", "Minimal", "Clean calm gradient"),
    STARLIGHT("starlight", "Starlight", "Soft night stars"),
    SOLID("solid", "Solid", "Pure flat surface");

    companion object {
        fun fromKey(key: String?): BackdropStyle =
            entries.find { it.key == key } ?: MINIMAL
    }
}

/**
 * Clean, distraction-free backdrop with 3 refined styles (no noisy drifting blobs).
 */
@Composable
fun AuroraGlassBackdrop(
    style: BackdropStyle = BackdropStyle.MINIMAL,
    modifier: Modifier = Modifier
) {
    val p = LocalMorneloPalette.current
    when (style) {
        BackdropStyle.SOLID -> {
            Box(modifier = modifier.fillMaxSize().background(p.background))
        }

        BackdropStyle.MINIMAL -> {
            val topTint = if (p.isDark) p.heroStart.copy(alpha = 0.24f) else p.orbOne.copy(alpha = 0.22f)
            val midColor = p.background
            val bottomColor = if (p.isDark) Color(0xFF07070D) else p.background
            Canvas(modifier = modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(midColor, midColor, bottomColor)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(topTint, Color.Transparent),
                        center = Offset(size.width * 0.5f, -size.height * 0.08f),
                        radius = size.width * 0.95f
                    )
                )
            }
        }

        BackdropStyle.STARLIGHT -> {
            val transition = rememberInfiniteTransition(label = "starTwinkle")
            val phase by transition.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 8000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "starPhase"
            )
            val stars = remember {
                // Deterministic crisp star field (no random flicker on recomposition).
                List(46) { i ->
                    val fx = ((i * 73 + 19) % 100) / 100f
                    val fy = ((i * 41 + 7) % 88) / 100f
                    val r = 1.1f + (i % 3) * 0.7f
                    val offset = (i * 0.9f)
                    Triple(fx, fy, r to offset)
                }
            }
            val starBase = if (p.isDark) Color(0xFFF6F2EE) else p.lavender.copy(alpha = 0.55f)
            val bottomColor = if (p.isDark) Color(0xFF070812) else p.background
            Canvas(modifier = modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(p.background, bottomColor)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(p.heroStart.copy(alpha = if (p.isDark) 0.22f else 0.18f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.04f),
                        radius = size.width * 0.9f
                    )
                )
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
    val shape = RoundedCornerShape(cornerRadius.dp)
    val interaction = remember { MutableInteractionSource() }
    val hasClick = onClick != null || onLongClick != null
    val borderBrush = Brush.linearGradient(
        colors = listOf(p.glassBorderTop, p.glassBorderTop.copy(alpha = 0.16f), p.glassBorderBottom)
    )
    val surfaceBrush = Brush.verticalGradient(
        colors = listOf(
            p.glassSurface.copy(alpha = (p.glassSurface.alpha + 0.08f).coerceAtMost(0.95f)),
            p.glassSurface
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (hasClick) Modifier.iosPressScale(interaction) else Modifier)
            .shadow(
                elevation = if (p.isDark) 10.dp else 14.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (p.isDark) 0.35f else 0.10f),
                spotColor = p.peach.copy(alpha = if (p.isDark) 0.10f else 0.14f)
            )
            .clip(shape)
            .background(surfaceBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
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
    val shape = RoundedCornerShape(34.dp)
    val interaction = remember { MutableInteractionSource() }
    val transition = rememberInfiniteTransition(label = "heroFloat")
    val bob by transition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotBob"
    )
    val haloScale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroHalo"
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(p.glassBorderTop, p.peach.copy(alpha = 0.40f), p.lavender.copy(alpha = 0.35f))
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.iosPressScale(interaction, pressedScale = 0.97f) else Modifier)
            .shadow(
                elevation = if (p.isDark) 16.dp else 18.dp,
                shape = shape,
                ambientColor = p.peach.copy(alpha = 0.25f),
                spotColor = p.lavender.copy(alpha = 0.25f)
            )
            .clip(shape)
            .background(Brush.linearGradient(colors = listOf(p.heroStart, p.heroEnd)))
            .border(1.2.dp, borderBrush, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
                } else {
                    Modifier
                }
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Brush.verticalGradient(listOf(p.glassSheenTop, Color.Transparent)))
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.peachSoft)
                            .border(1.dp, p.peach.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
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
                    }
                    if (streakDays > 0) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(p.butter.copy(alpha = 0.18f))
                                .border(1.dp, p.butter.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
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

                Spacer(modifier = Modifier.height(14.dp))

                if (nextAlarm != null && alarm != null) {
                    val (digits, period) = alarm.displayTime(use24Hour)
                    Row(verticalAlignment = Alignment.Bottom) {
                        RollingTimeText(
                            text = digits,
                            fontSize = 46.sp,
                            color = p.textPrimary
                        )
                        if (period.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = period,
                                style = MaterialTheme.typography.titleMedium,
                                color = p.peach,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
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
                } else {
                    Text(
                        text = "Rest easy",
                        style = MaterialTheme.typography.headlineMedium,
                        color = p.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Tap + New to plan your next morning",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .scale(haloScale)
                        .clip(CircleShape)
                        .background(p.peach.copy(alpha = 0.18f))
                )
                Image(
                    painter = painterResource(id = R.drawable.mornelo_mascot),
                    contentDescription = "Mornelo mascot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .offset(y = bob.dp)
                        .size(84.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.8.dp, p.glassBorderTop.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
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

@Composable
fun AlarmCard(
    alarm: Alarm,
    use24Hour: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    val p = LocalMorneloPalette.current
    val contentAlpha by animateFloatAsState(
        targetValue = if (alarm.enabled) 1f else 0.56f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "alarmAlpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (alarm.enabled) 1f else 0.985f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "alarmScale"
    )
    val (digits, period) = alarm.displayTime(use24Hour)

    GlassCard(
        modifier = Modifier.scale(scale),
        cornerRadius = 28,
        onClick = onClick,
        onLongClick = onLongClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).alpha(contentAlpha)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = digits,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 32.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = p.textPrimary
                    )
                    if (period.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = period,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (alarm.enabled) p.peach else p.textMuted,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = alarm.label.ifBlank { "Alarm" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = p.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            MorneloPillToggle(checked = alarm.enabled, onCheckedChange = onToggle)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth().alpha(contentAlpha),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniBadge(text = alarm.repeatSummary(), tint = p.mint)
            MiniBadge(
                text = alarm.sound.displayName,
                icon = Icons.Rounded.GraphicEq,
                tint = p.lavender
            )
            if (alarm.mission != MissionKind.NONE) {
                MiniBadge(
                    text = alarm.mission.displayName,
                    icon = Icons.Rounded.Psychology,
                    tint = p.butter
                )
            }
        }
    }
}

@Composable
fun MiniBadge(
    text: String,
    tint: Color,
    icon: ImageVector? = null
) {
    val p = LocalMorneloPalette.current
    Row(
        modifier = Modifier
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
            maxLines = 1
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
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val tabs = MorneloTab.entries
    val tabCount = tabs.size
    val dockShape = RoundedCornerShape(999.dp)
    val borderBrush = Brush.linearGradient(
        colors = listOf(p.glassBorderTop, p.glassBorderTop.copy(alpha = 0.2f), p.glassBorderBottom)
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
            .padding(horizontal = 20.dp)
            .scale(dockScale)
            .shadow(
                elevation = if (isHolding) 24.dp else if (p.isDark) 18.dp else 16.dp,
                shape = dockShape,
                ambientColor = Color.Black.copy(alpha = if (p.isDark) 0.45f else 0.14f),
                spotColor = if (isHolding) p.peach.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.15f)
            )
            .clip(dockShape)
            .background(p.navBar)
            .border(1.dp, borderBrush, dockShape)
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
                .height(52.dp)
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
