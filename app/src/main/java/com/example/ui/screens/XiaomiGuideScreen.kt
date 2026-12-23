package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CallIncomingGreen
import com.example.ui.theme.EmberGlowAmber
import com.example.ui.theme.EmberRedOrange
import com.example.ui.theme.WarningAmber
import com.example.util.DeviceHealthStatus

@Composable
fun XiaomiGuideScreen(
    deviceHealth: DeviceHealthStatus,
    onBack: () -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenAutostartSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "guide_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("xiaomi_guide_back")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "بازگشت",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "بهینه‌سازی شیائومی 11T Pro",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "دستگاه شما: ${deviceHealth.deviceModelLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmberGlowAmber
                        )
                    }
                }
            }

            item(key = "guide_intro") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, EmberRedOrange.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    color = EmberRedOrange.copy(alpha = 0.10f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = EmberRedOrange, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "سیستم‌عامل MIUI و HyperOS در گوشی‌های شیائومی به‌صورت پیش‌فرض برنامه‌های پس‌زمینه را می‌بندد. با انجام ۴ تنظیم زیر، «ریکورد کال» همیشه آماده ضبط خودکار تماس‌ها می‌ماند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item(key = "step_permissions") {
                ChecklistCard(
                    icon = Icons.Filled.Mic,
                    title = "۱. دسترسی میکروفون، تماس و مخاطبین",
                    description = "برای شروع خودکار ضبط هنگام زنگ خوردن یا شماره‌گیری و ثبت نام مخاطب روی فایل ضروری است.",
                    isDone = deviceHealth.hasCorePermissions && deviceHealth.hasCallLogPermission,
                    actionLabel = if (deviceHealth.hasCorePermissions) "بررسی دسترسی‌ها" else "اعطای دسترسی‌ها",
                    onAction = {
                        if (deviceHealth.hasCorePermissions) onOpenAppSettings() else onRequestPermissions()
                    }
                )
            }

            item(key = "step_notif") {
                ChecklistCard(
                    icon = Icons.Filled.Notifications,
                    title = "۲. اجازه نمایش اعلان‌ها",
                    description = "در اندروید ۱۳ و ۱۴ برای نمایش وضعیت ضبط فعال و اعلان پخش سریع پس از تماس لازم است.",
                    isDone = deviceHealth.hasNotificationPermission,
                    actionLabel = "مدیریت اعلان",
                    onAction = onOpenAppSettings
                )
            }

            item(key = "step_battery") {
                ChecklistCard(
                    icon = Icons.Filled.BatteryChargingFull,
                    title = "۳. حذف محدودیت باتری (بدون محدودیت)",
                    description = "در تنظیمات باتری شیائومی، گزینه «No restrictions / بدون محدودیت» را برای ریکورد کال انتخاب کنید.",
                    isDone = deviceHealth.isBatteryUnrestricted,
                    actionLabel = "باز کردن تنظیمات باتری",
                    onAction = onOpenBatterySettings
                )
            }

            item(key = "step_autostart") {
                ChecklistCard(
                    icon = Icons.Filled.PlayArrow,
                    title = "۴. فعال‌سازی شروع خودکار (Autostart)",
                    description = "در HyperOS/MIUI گزینه Background Autostart را روشن کنید تا بعد از ری‌استارت گوشی هم فعال بماند.",
                    isDone = false,
                    isOptionalStatus = true,
                    actionLabel = "تنظیم شروع خودکار",
                    onAction = onOpenAutostartSettings
                )
            }

            item(key = "step_accessibility") {
                ChecklistCard(
                    icon = Icons.Filled.Security,
                    title = "۵. سرویس کمکی دسترسی‌پذیری (اختیاری)",
                    description = "اولویت سرویس ضبط را در حین مکالمه بالا نگه می‌دارد و هیچ محتوای صفحه‌ای را نمی‌خواند.",
                    isDone = deviceHealth.isAccessibilityEnabled,
                    isOptionalStatus = true,
                    actionLabel = if (deviceHealth.isAccessibilityEnabled) "فعال است — مدیریت" else "باز کردن Accessibility",
                    onAction = onOpenAccessibilitySettings
                )
            }

            item(key = "android_note") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.7.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "نکته مهم درباره ضبط صدای طرف مقابل در 11T Pro",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = WarningAmber
                        )
                        Text(
                            text = "گوگل در اندروید ۱۱ تا ۱۴ به‌صورت سیستمی ضبط مستقیم صدای خط تماس (VOICE_CALL) را برای برنامه‌های غیراصلی محدود کرده است. در «ریکورد کال» به‌طور پیش‌فرض منبع «تشخیص صدا (Voice Recognition)» انتخاب شده که روی شیائومی 11T Pro شفاف‌ترین نتیجه را دارد. برای بهترین شفافیت صدای طرف مقابل، استفاده از بلندگو (اسپیکر) در مکالمه‌های مهم باعث می‌شود هر دو طرف با وضوح کامل ضبط شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistCard(
    icon: ImageVector,
    title: String,
    description: String,
    isDone: Boolean,
    isOptionalStatus: Boolean = false,
    actionLabel: String,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 0.8.dp,
                color = if (isDone) CallIncomingGreen.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            ),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDone) CallIncomingGreen.copy(alpha = 0.16f)
                            else EmberRedOrange.copy(alpha = 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isDone) CallIncomingGreen else EmberRedOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (isDone) "انجام شده" else "در انتظار تنظیم",
                    tint = when {
                        isDone -> CallIncomingGreen
                        isOptionalStatus -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> WarningAmber
                    },
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            if (isDone) {
                OutlinedButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(actionLabel)
                }
            } else {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = EmberRedOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(actionLabel, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
