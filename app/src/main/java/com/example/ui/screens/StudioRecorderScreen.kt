package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AudioFormatPreset
import com.example.data.preferences.AppSettings
import com.example.service.ActiveRecordingState
import com.example.ui.components.LiveWaveformBars
import com.example.ui.components.PulsingHaloRecorderOrb
import com.example.ui.theme.EmberGlowAmber
import com.example.ui.theme.EmberRedOrange
import com.example.util.Formatters

@Composable
fun StudioRecorderScreen(
    settings: AppSettings,
    activeRecording: ActiveRecordingState,
    hasMicPermission: Boolean,
    onRequestPermissions: () -> Unit,
    onStartManualRecording: () -> Unit,
    onStopAndSave: () -> Unit,
    onCancelRecording: () -> Unit,
    onSelectFormatPreset: (AudioFormatPreset) -> Unit,
    onOpenFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRecording = activeRecording.isRecording
    val estimatedSizeBytes = if (isRecording) {
        val seconds = activeRecording.elapsedMillis / 1000.0
        (seconds * settings.formatPreset.bitrateKbps * 1000.0 / 8.0).toLong()
    } else 0L

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .padding(bottom = 96.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "استودیو ضبط و تست صدا",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "کیفیت میکروفون را آزمایش کنید یا یادداشت صوتی سریع ذخیره نمایید",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Central Timer Readout
            Text(
                text = Formatters.formatDuration(activeRecording.elapsedMillis, settings.usePersianDigits),
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isRecording) EmberRedOrange else MaterialTheme.colorScheme.onSurface
            )

            // Status / Estimated Size Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isRecording) EmberRedOrange.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.border(
                    1.dp,
                    if (isRecording) EmberRedOrange.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(50)
                )
            ) {
                Text(
                    text = if (isRecording) {
                        "در حال ضبط · حجم تقریبی: ${Formatters.formatFileSize(estimatedSizeBytes, settings.usePersianDigits)}"
                    } else {
                        "آماده ضبط با ${settings.formatPreset.badgeLabel} (${settings.formatPreset.approxSizePerMinLabel})"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isRecording) EmberGlowAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }

            // Pulsing Red-Orange Halo Orb
            PulsingHaloRecorderOrb(
                isRecording = isRecording,
                amplitude = activeRecording.amplitudeNormalized,
                onClick = {
                    if (isRecording) {
                        onStopAndSave()
                    } else if (!hasMicPermission) {
                        onRequestPermissions()
                    } else {
                        onStartManualRecording()
                    }
                }
            )

            // Live Waveform Visualizer Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isRecording) "موج زنده صدا" else "نمایشگر صدا",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isRecording) activeRecording.activeSourceLabel else settings.audioSource.titleFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmberGlowAmber
                        )
                    }
                    LiveWaveformBars(
                        amplitudes = if (activeRecording.waveformHistory.isNotEmpty()) {
                            activeRecording.waveformHistory
                        } else {
                            List(36) { 0.08f }
                        },
                        isActive = isRecording,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    )
                }
            }

            // Active Recording Save / Cancel Controls
            if (isRecording) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancelRecording,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("studio_cancel_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("لغو")
                    }
                    Button(
                        onClick = onStopAndSave,
                        colors = ButtonDefaults.buttonColors(containerColor = EmberRedOrange),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("studio_save_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ذخیره در پوشه", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Quick Quality Preset Selector
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.HighQuality,
                                contentDescription = null,
                                tint = EmberRedOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "انتخاب سریع کیفیت و حجم فایل",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        AudioFormatPreset.entries.forEach { preset ->
                            val selected = settings.formatPreset == preset
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) EmberRedOrange.copy(alpha = 0.14f)
                                        else Color.Transparent
                                    )
                                    .border(
                                        width = if (selected) 1.dp else 0.dp,
                                        color = if (selected) EmberRedOrange.copy(alpha = 0.5f) else Color.Transparent,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectFormatPreset(preset) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = preset.titleFa,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) EmberRedOrange else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = preset.approxSizePerMinLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = preset.badgeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) EmberGlowAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Folder shortcut
                OutlinedButton(
                    onClick = onOpenFolder,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp, horizontal = 16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = EmberGlowAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("مشاهده پوشه فایل‌ها (${settings.folderName})")
                }
            }
        }
    }
}
