package com.mornelo.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mornelo.app.R
import com.mornelo.app.bridge.Alarm
import com.mornelo.app.bridge.MissionKind
import com.mornelo.app.bridge.NextAlarmInfo
import com.mornelo.app.ui.theme.LocalMorneloPalette

enum class MorneloTab(val label: String, val icon: ImageVector) {
    ALARMS("Alarms", Icons.Rounded.Alarm),
    SLEEP("Sleep", Icons.Rounded.Bedtime),
    RHYTHM("Rhythm", Icons.Rounded.AutoGraph),
    SETTINGS("Settings", Icons.Rounded.Tune)
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 26,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalMorneloPalette.current
    val shape = RoundedCornerShape(cornerRadius.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = p.card,
        border = BorderStroke(1.dp, p.cardBorder),
        shadowElevation = if (p.isDark) 0.dp else 4.dp
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

@Composable
fun NextAlarmHeroCard(
    nextAlarm: NextAlarmInfo?,
    alarm: Alarm?,
    use24Hour: Boolean,
    streakDays: Int,
    onClick: () -> Unit
) {
    val p = LocalMorneloPalette.current
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = if (p.isDark) {
                        listOf(Color(0xFF282034), Color(0xFF1E1B2B), Color(0xFF1A1E2F))
                    } else {
                        listOf(Color(0xFFFFEAE0), Color(0xFFFFF2EA), Color(0xFFF1ECFF))
                    }
                )
            )
            .border(1.dp, p.cardBorder.copy(alpha = 0.85f), shape)
            .clickable(onClick = onClick)
            .padding(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.peachSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (nextAlarm != null) "${nextAlarm.dayLabel} · ${nextAlarm.countdownText}" else "All clear",
                            color = p.peach,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (streakDays > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(p.butter.copy(alpha = 0.16f))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "☀ $streakDays",
                                color = p.butter,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (nextAlarm != null && alarm != null) {
                    val (digits, period) = alarm.displayTime(use24Hour)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = digits,
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                            color = p.textPrimary
                        )
                        if (period.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = period,
                                style = MaterialTheme.typography.titleMedium,
                                color = p.peach,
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

            Image(
                painter = painterResource(id = R.drawable.mornelo_mascot),
                contentDescription = "Mornelo mascot",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(86.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, p.peach.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            )
        }
    }
}

@Composable
fun AlarmCard(
    alarm: Alarm,
    use24Hour: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val p = LocalMorneloPalette.current
    val contentAlpha by animateFloatAsState(
        targetValue = if (alarm.enabled) 1f else 0.56f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "alarmAlpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (alarm.enabled) 1f else 0.99f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "alarmScale"
    )
    val (digits, period) = alarm.displayTime(use24Hour)

    GlassCard(
        modifier = Modifier.scale(scale),
        cornerRadius = 26,
        onClick = onClick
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
                            fontWeight = FontWeight.SemiBold,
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
            .background(tint.copy(alpha = if (p.isDark) 0.14f else 0.12f))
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
    val trackColor by animateColorAsState(
        targetValue = if (checked) p.peach else p.pill,
        label = "toggleTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "toggleThumb"
    )
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .border(1.dp, if (checked) p.peach else p.cardBorder, RoundedCornerShape(999.dp))
            .clickable(interactionSource = interaction, indication = null) {
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .clip(CircleShape)
                .background(if (checked) p.onPeach else p.textMuted)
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
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (selected) p.peach else p.pill)
                    .border(1.dp, if (selected) p.peach else p.cardBorder, CircleShape)
                    .clickable {
                        onMaskChange(if (selected) mask and bit.inv() else mask or bit)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    color = if (selected) p.onPeach else p.textSecondary,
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
    modifier: Modifier = Modifier
) {
    val p = LocalMorneloPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(999.dp),
        color = p.navBar,
        border = BorderStroke(1.dp, p.cardBorder),
        shadowElevation = if (p.isDark) 8.dp else 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MorneloTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val bg by animateColorAsState(
                    targetValue = if (selected) p.peachSoft else Color.Transparent,
                    label = "navPillBg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) p.peach else p.textMuted,
                    label = "navPillFg"
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(bg)
                        .clickable { onSelect(tab) }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = fg,
                        modifier = Modifier.size(20.dp)
                    )
                    if (selected) {
                        Text(
                            text = tab.label,
                            color = fg,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
