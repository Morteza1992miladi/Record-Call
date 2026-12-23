package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.CallDirection
import com.example.data.model.CallRecording
import com.example.service.PlaybackState
import com.example.ui.theme.CallIncomingContainerDark
import com.example.ui.theme.CallIncomingContainerLight
import com.example.ui.theme.CallIncomingGreen
import com.example.ui.theme.CallMemoContainerDark
import com.example.ui.theme.CallMemoContainerLight
import com.example.ui.theme.CallMemoCrimson
import com.example.ui.theme.CallOutgoingContainerDark
import com.example.ui.theme.CallOutgoingContainerLight
import com.example.ui.theme.CallOutgoingOrange
import com.example.ui.theme.EmberGlowAmber
import com.example.ui.theme.EmberHaloBrush
import com.example.ui.theme.EmberRedOrange
import com.example.ui.theme.EmberScarlet
import com.example.ui.theme.StarGold
import com.example.util.Formatters

@Composable
fun HaloBrandEmblem(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(EmberRedOrange.copy(alpha = 0.28f), Color.Transparent)
                ),
                radius = this.size.minDimension / 2f
            )
            drawCircle(
                brush = EmberHaloBrush,
                radius = this.size.minDimension * 0.42f,
                style = Stroke(width = this.size.minDimension * 0.10f)
            )
        }
        Icon(
            imageVector = Icons.Filled.Mic,
            contentDescription = "نشان ریکورد کال",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(size * 0.46f)
        )
    }
}

@Composable
fun PulsingHaloRecorderOrb(
    isRecording: Boolean,
    amplitude: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "halo_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val rotationAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rotation"
    )

    val dynamicBoost = if (isRecording) (amplitude * 0.22f) else 0f
    val ringScale = if (isRecording) (pulse + dynamicBoost) else 1f

    Box(
        modifier = modifier
            .size(210.dp)
            .clip(CircleShape)
            .testTag("studio_record_orb_button")
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.minDimension * 0.36f

            // Outer ambient red-orange halo glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmberRedOrange.copy(alpha = if (isRecording) 0.42f else 0.20f),
                        EmberGlowAmber.copy(alpha = if (isRecording) 0.16f else 0.06f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.50f * ringScale
                ),
                radius = size.minDimension * 0.50f * ringScale,
                center = center
            )

            // Animated halo ring
            val ringSweep = Brush.sweepGradient(
                colors = listOf(EmberScarlet, EmberRedOrange, EmberGlowAmber, EmberRedOrange, EmberScarlet),
                center = center
            )
            drawCircle(
                brush = ringSweep,
                radius = baseRadius * (if (isRecording) 1.07f + dynamicBoost * 0.5f else 1.04f),
                center = center,
                style = Stroke(width = if (isRecording) 12.dp.toPx() else 7.dp.toPx(), cap = StrokeCap.Round),
                alpha = if (isRecording) 0.95f else 0.70f
            )

            // Subtle orbiting accent arc when recording
            if (isRecording) {
                drawArc(
                    color = EmberGlowAmber.copy(alpha = 0.6f),
                    startAngle = rotationAngle,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius * 1.24f, center.y - baseRadius * 1.24f),
                    size = Size(baseRadius * 2.48f, baseRadius * 2.48f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // Inner circular trigger surface
        Box(
            modifier = Modifier
                .size(116.dp)
                .clip(CircleShape)
                .background(EmberHaloBrush),
            contentAlignment = Alignment.Center
        ) {
            if (isRecording) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = "شروع ضبط صدا",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

@Composable
fun LiveWaveformBars(
    amplitudes: List<Float>,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val barColorActive = EmberRedOrange
    val barColorEnd = EmberGlowAmber
    val idleColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier) {
        val count = amplitudes.size.coerceAtLeast(1)
        val gap = 4.dp.toPx()
        val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2.dp.toPx())
        val centerY = size.height / 2f

        amplitudes.forEachIndexed { index, rawAmp ->
            val amp = rawAmp.coerceIn(0.06f, 1f)
            val barHeight = if (isActive) {
                (size.height * amp * 0.92f).coerceAtLeast(6.dp.toPx())
            } else {
                6.dp.toPx()
            }
            val x = index * (barWidth + gap)
            val fraction = index.toFloat() / count.coerceAtLeast(1)
            val color = if (isActive) {
                Brush.verticalGradient(
                    colors = listOf(
                        lerpColor(EmberScarlet, barColorEnd, fraction),
                        lerpColor(barColorActive, barColorEnd, fraction)
                    )
                )
            } else {
                Brush.verticalGradient(colors = listOf(idleColor, idleColor))
            }
            drawRoundRect(
                brush = color,
                topLeft = Offset(x, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * t,
        green = start.green + (end.green - start.green) * t,
        blue = start.blue + (end.blue - start.blue) * t,
        alpha = start.alpha + (end.alpha - start.alpha) * t
    )
}

@Composable
fun AutoRecordHeroCard(
    enabled: Boolean,
    ruleTitle: String,
    folderName: String,
    onToggle: (Boolean) -> Unit,
    onOpenFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (enabled) EmberRedOrange.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
        label = "hero_border"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = if (enabled) 4.dp else 1.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (enabled) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                EmberScarlet.copy(alpha = 0.16f),
                                EmberRedOrange.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    } else {
                        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    }
                )
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (enabled) EmberHaloBrush
                                    else Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surfaceContainerHighest,
                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (enabled) Icons.Filled.GraphicEq else Icons.Filled.Mic,
                                contentDescription = null,
                                tint = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (enabled) "ضبط خودکار تماس فعال است" else "ضبط خودکار خاموش است",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (enabled) "حالت پیش‌فرض: $ruleTitle" else "در حالت دستی می‌توانید از پایین ضبط کنید",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Switch(
                        checked = enabled,
                        onCheckedChange = onToggle,
                        modifier = Modifier.testTag("auto_record_master_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmberRedOrange,
                            checkedBorderColor = EmberScarlet
                        )
                    )
                }

                // Folder status bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("open_folder_chip")
                        .clickable(onClick = onOpenFolder),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FolderOpen,
                                contentDescription = "پوشه ذخیره",
                                tint = EmberGlowAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ذخیره خودکار در پوشه: $folderName",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "باز کردن",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = EmberRedOrange
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecordingItemCard(
    recording: CallRecording,
    isActive: Boolean,
    isPlaying: Boolean,
    usePersianDigits: Boolean,
    isDarkTheme: Boolean,
    onPlayPause: () -> Unit,
    onOpenDetails: () -> Unit,
    onToggleStar: () -> Unit,
    onShare: () -> Unit,
    onRenameRequest: () -> Unit,
    onDeleteRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val (dirTint, dirBg, dirIcon) = when (recording.callDirection) {
        CallDirection.INCOMING -> Triple(
            CallIncomingGreen,
            if (isDarkTheme) CallIncomingContainerDark else CallIncomingContainerLight,
            Icons.AutoMirrored.Filled.CallReceived
        )
        CallDirection.OUTGOING -> Triple(
            CallOutgoingOrange,
            if (isDarkTheme) CallOutgoingContainerDark else CallOutgoingContainerLight,
            Icons.AutoMirrored.Filled.CallMade
        )
        CallDirection.MEMO -> Triple(
            CallMemoCrimson,
            if (isDarkTheme) CallMemoContainerDark else CallMemoContainerLight,
            Icons.Filled.Mic
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = if (isActive) 1.2.dp else 0.7.dp,
                color = if (isActive) EmberRedOrange.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .testTag("recording_item_card_${recording.id}")
            .clickable(onClick = onOpenDetails),
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Play/Pause orb with direction ring
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isActive && isPlaying) EmberRedOrange else dirBg)
                    .testTag("play_button_${recording.id}")
                    .clickable(onClick = onPlayPause),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isActive && isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isActive && isPlaying) "توقف پخش" else "پخش ضبط",
                    tint = if (isActive && isPlaying) Color.White else dirTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = recording.displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (recording.isStarred) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "مهم",
                            tint = StarGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    if (recording.note.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Outlined.Notes,
                            contentDescription = "دارای یادداشت",
                            tint = EmberGlowAmber,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = dirIcon,
                        contentDescription = recording.callDirection.labelFa,
                        tint = dirTint,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${recording.callDirection.labelFa} · ${Formatters.formatJalaliDateTime(recording.timestampMillis, usePersianDigits)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetaPill(text = Formatters.formatDuration(recording.durationMillis, usePersianDigits))
                    MetaPill(text = Formatters.formatFileSize(recording.fileSizeBytes, usePersianDigits))
                    MetaPill(text = recording.formatLabel, accent = isActive)
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("recording_menu_${recording.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "گزینه‌های بیشتر",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(if (recording.isStarred) "حذف از مهم‌ها" else "نشان‌دار کردن (مهم)") },
                        leadingIcon = {
                            Icon(
                                if (recording.isStarred) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = null,
                                tint = StarGold
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleStar()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("اشتراک‌گذاری فایل") },
                        leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onShare()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("تغییر نام") },
                        leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onRenameRequest()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("حذف کامل", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDeleteRequest()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaPill(text: String, accent: Boolean = false) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (accent) EmberRedOrange.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.8f)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (accent) EmberRedOrange else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
fun MiniPlayerBar(
    playbackState: PlaybackState,
    usePersianDigits: Boolean,
    onTogglePlay: () -> Unit,
    onExpand: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rec = playbackState.activeRecording ?: return
    val progress = if (playbackState.durationMs > 0L) {
        (playbackState.currentPositionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .border(1.dp, EmberRedOrange.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .testTag("mini_player_bar")
            .clickable(onClick = onExpand),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 8.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 4.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledIconButton(
                    onClick = onTogglePlay,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = EmberRedOrange),
                    modifier = Modifier.testTag("mini_player_toggle")
                ) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) "توقف" else "پخش",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rec.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${Formatters.formatDuration(playbackState.currentPositionMs, usePersianDigits)} / ${Formatters.formatDuration(playbackState.durationMs, usePersianDigits)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("mini_player_close")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "بستن پخش‌کننده",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = EmberRedOrange,
                trackColor = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpandedPlayerSheet(
    recording: CallRecording,
    playbackState: PlaybackState,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Long) -> Unit,
    onSkipBy: (Long) -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleStar: () -> Unit,
    onShare: () -> Unit,
    onSaveNote: (String) -> Unit,
    onRenameRequest: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var noteDraft by remember(recording.id, recording.note) { mutableStateOf(recording.note) }
    val isCurrent = playbackState.activeRecording?.id == recording.id
    val position = if (isCurrent) playbackState.currentPositionMs else 0L
    val duration = if (isCurrent && playbackState.durationMs > 0L) playbackState.durationMs else recording.durationMillis.coerceAtLeast(1L)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recording.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = Formatters.formatJalaliFullDate(recording.timestampMillis, usePersianDigits),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleStar) {
                    Icon(
                        imageVector = if (recording.isStarred) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "نشان‌دار کردن",
                        tint = if (recording.isStarred) StarGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Metadata chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetaPill(text = recording.callDirection.labelFa, accent = true)
                MetaPill(text = recording.formatLabel)
                MetaPill(text = Formatters.formatFileSize(recording.fileSizeBytes, usePersianDigits))
            }

            // Seek Slider
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Slider(
                    value = position.toFloat().coerceIn(0f, duration.toFloat()),
                    onValueChange = { onSeek(it.toLong()) },
                    valueRange = 0f..duration.toFloat().coerceAtLeast(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = EmberRedOrange,
                        activeTrackColor = EmberRedOrange,
                        inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.testTag("player_seek_slider")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = Formatters.formatDuration(position, usePersianDigits),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = Formatters.formatDuration(duration, usePersianDigits),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Playback controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onCycleSpeed,
                    modifier = Modifier.testTag("player_speed_button")
                ) {
                    val speedText = Formatters.toDigits("${playbackState.speed}×", usePersianDigits)
                    Text(speedText, color = EmberGlowAmber, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { onSkipBy(-10_000L) }) {
                    Icon(Icons.Filled.Replay10, contentDescription = "۱۰ ثانیه عقب", modifier = Modifier.size(28.dp))
                }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(EmberHaloBrush)
                        .testTag("expanded_player_play_button")
                        .clickable(onClick = onTogglePlay),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isCurrent && playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isCurrent && playbackState.isPlaying) "توقف" else "پخش",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
                IconButton(onClick = { onSkipBy(10_000L) }) {
                    Icon(Icons.Filled.Forward10, contentDescription = "۱۰ ثانیه جلو", modifier = Modifier.size(28.dp))
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Filled.Share, contentDescription = "اشتراک‌گذاری", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (playbackState.errorMessage != null && isCurrent) {
                Text(
                    text = playbackState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Note editor
            OutlinedTextField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                label = { Text("یادداشت درباره این تماس") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("player_note_input"),
                shape = RoundedCornerShape(14.dp),
                maxLines = 2,
                trailingIcon = {
                    if (noteDraft.trim() != recording.note) {
                        TextButton(onClick = { onSaveNote(noteDraft) }) {
                            Text("ذخیره", color = EmberRedOrange)
                        }
                    }
                }
            )

            // File info & bottom actions
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = "مسیر: ${recording.folderPath}/${recording.fileName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onRenameRequest) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تغییر نام")
                }
                TextButton(onClick = onDeleteRequest) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حذف فایل", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
