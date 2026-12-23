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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SettingsVoice
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.AudioFormatPreset
import com.example.data.model.AudioSourceOption
import com.example.data.model.AutoDeletePolicy
import com.example.data.model.AutoRecordRule
import com.example.data.preferences.AppSettings
import com.example.ui.theme.EmberGlowAmber
import com.example.ui.theme.EmberRedOrange
import com.example.ui.theme.WarningAmber
import com.example.util.DeviceHealthStatus
import com.example.util.Formatters

@Composable
fun SettingsScreen(
    settings: AppSettings,
    deviceHealth: DeviceHealthStatus,
    onToggleAutoRecord: (Boolean) -> Unit,
    onSelectAutoRecordRule: (AutoRecordRule) -> Unit,
    onSelectFormatPreset: (AudioFormatPreset) -> Unit,
    onSelectAudioSource: (AudioSourceOption) -> Unit,
    onToggleAutoSpeakerphone: (Boolean) -> Unit,
    onChangeStartDelay: (Int) -> Unit,
    onChangeMinDuration: (Int) -> Unit,
    onSelectAutoDeletePolicy: (AutoDeletePolicy) -> Unit,
    onRenameDefaultFolder: (String) -> Unit,
    onPickCustomFolder: () -> Unit,
    onResetDefaultFolder: () -> Unit,
    onOpenFolder: () -> Unit,
    onTogglePostCallNotification: (Boolean) -> Unit,
    onToggleIncludeContactName: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onTogglePersianDigits: (Boolean) -> Unit,
    onEnablePin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onOpenXiaomiGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showRuleDialog by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var showSourceDialog by remember { mutableStateOf(false) }
    var showAutoDeleteDialog by remember { mutableStateOf(false) }
    var showFolderNameDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = 110.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "settings_title") {
                Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        text = "تنظیمات حرفه‌ای",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "شخصی‌سازی ضبط خودکار، کیفیت و حجم فایل، پوشه ذخیره و امنیت",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Xiaomi 11T Pro Setup Highlight Card
            item(key = "xiaomi_banner") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, EmberGlowAmber.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .testTag("settings_xiaomi_guide_card")
                        .clickable(onClick = onOpenXiaomiGuide),
                    shape = RoundedCornerShape(20.dp),
                    color = EmberGlowAmber.copy(alpha = 0.10f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(EmberGlowAmber.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.PhoneAndroid,
                                contentDescription = null,
                                tint = EmberGlowAmber,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "راهنمای اختصاصی شیائومی 11T Pro",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (deviceHealth.isBatteryUnrestricted && deviceHealth.hasCorePermissions) {
                                    "تنظیمات اصلی گوشی تکمیل است"
                                } else {
                                    "برای قطع نشدن ضبط در پس‌زمینه، ۲ تنظیم را فعال کنید"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (deviceHealth.isBatteryUnrestricted && deviceHealth.hasCorePermissions) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else WarningAmber
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = EmberGlowAmber
                        )
                    }
                }
            }

            // Section 1: Auto Record
            item(key = "section_auto") {
                SettingsSectionCard(title = "ضبط خودکار تماس") {
                    SettingsSwitchRow(
                        icon = Icons.Filled.GraphicEq,
                        title = "ضبط خودکار پیش‌فرض",
                        subtitle = if (settings.autoRecordEnabled) {
                            "هر تماسی شروع شود خودکار ضبط می‌شود"
                        } else {
                            "غیرفعال — فقط به‌صورت دستی ضبط می‌شود"
                        },
                        checked = settings.autoRecordEnabled,
                        onCheckedChange = onToggleAutoRecord,
                        testTag = "settings_auto_record_switch"
                    )
                    SettingsDivider()
                    SettingsClickRow(
                        icon = Icons.Filled.Call,
                        title = "قانون ضبط تماس",
                        value = settings.autoRecordRule.titleFa,
                        onClick = { showRuleDialog = true },
                        testTag = "settings_rule_row"
                    )
                    SettingsDivider()
                    SettingsSliderRow(
                        icon = Icons.Filled.Timer,
                        title = "تأخیر در شروع ضبط",
                        valueLabel = if (settings.startDelaySeconds == 0) {
                            "فوری (۰ ثانیه)"
                        } else {
                            "${Formatters.toDigits(settings.startDelaySeconds.toString(), settings.usePersianDigits)} ثانیه"
                        },
                        value = settings.startDelaySeconds.toFloat(),
                        valueRange = 0f..5f,
                        steps = 4,
                        onValueChange = { onChangeStartDelay(it.toInt()) }
                    )
                    SettingsDivider()
                    SettingsSliderRow(
                        icon = Icons.Filled.Timer,
                        title = "نادیده گرفتن تماس‌های کوتاه‌تر از",
                        valueLabel = if (settings.minDurationSeconds == 0) {
                            "ذخیره همه"
                        } else {
                            "${Formatters.toDigits(settings.minDurationSeconds.toString(), settings.usePersianDigits)} ثانیه"
                        },
                        value = settings.minDurationSeconds.toFloat(),
                        valueRange = 0f..30f,
                        steps = 5,
                        onValueChange = { onChangeMinDuration(it.toInt()) }
                    )
                }
            }

            // Section 2: Audio Quality & Size
            item(key = "section_audio") {
                SettingsSectionCard(title = "کیفیت صدا و حجم فایل") {
                    SettingsClickRow(
                        icon = Icons.Filled.HighQuality,
                        title = "فرمت و کیفیت ضبط",
                        value = "${settings.formatPreset.titleFa}\n${settings.formatPreset.approxSizePerMinLabel}",
                        onClick = { showQualityDialog = true },
                        testTag = "settings_quality_row"
                    )
                    SettingsDivider()
                    SettingsClickRow(
                        icon = Icons.Filled.SettingsVoice,
                        title = "منبع صدای ضبط (Audio Source)",
                        value = settings.audioSource.titleFa,
                        onClick = { showSourceDialog = true },
                        testTag = "settings_source_row"
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Filled.Call,
                        title = "بلندگوی خودکار هنگام ضبط تماس",
                        subtitle = "در شیائومی 11T Pro بدون روت، برای ضبط واضح صدای هر دو طرف اسپیکر را موقتاً روشن می‌کند",
                        checked = settings.autoSpeakerphoneHint,
                        onCheckedChange = onToggleAutoSpeakerphone,
                        testTag = "settings_auto_speaker_switch"
                    )
                }
            }

            // Section 3: File Manager Folder & Storage
            item(key = "section_storage") {
                SettingsSectionCard(title = "پوشه فایل منیجر و ذخیره‌سازی") {
                    SettingsClickRow(
                        icon = Icons.Filled.FolderOpen,
                        title = "مسیر ذخیره خودکار فایل‌ها",
                        value = settings.activeFolderDisplayPath,
                        onClick = { showFolderNameDialog = true },
                        testTag = "settings_folder_path_row"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenFolder,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("باز کردن پوشه", maxLines = 1)
                        }
                        Button(
                            onClick = onPickCustomFolder,
                            colors = ButtonDefaults.buttonColors(containerColor = EmberRedOrange),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("تغییر پوشه", color = Color.White, maxLines = 1)
                        }
                    }
                    if (!settings.customFolderTreeUri.isNullOrBlank()) {
                        TextButton(
                            onClick = onResetDefaultFolder,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Text("بازگشت به پوشه پیش‌فرض Recordings/${settings.folderName}", color = EmberGlowAmber)
                        }
                    }
                    SettingsDivider()
                    SettingsClickRow(
                        icon = Icons.Filled.AutoDelete,
                        title = "پاکسازی خودکار فایل‌های قدیمی",
                        value = settings.autoDeletePolicy.titleFa,
                        onClick = { showAutoDeleteDialog = true }
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Filled.Call,
                        title = "درج نام مخاطب در نام فایل",
                        subtitle = "مثال: 2026-12-22_IN_Ali.m4a",
                        checked = settings.includeContactInFileName,
                        onCheckedChange = onToggleIncludeContactName
                    )
                }
            }

            // Section 4: Notifications, Appearance & Privacy
            item(key = "section_app") {
                SettingsSectionCard(title = "ظاهر، اعلان‌ها و امنیت") {
                    SettingsSwitchRow(
                        icon = Icons.Filled.Notifications,
                        title = "اعلان پس از پایان تماس",
                        subtitle = "نمایش دکمه‌های سریع پخش و حذف در نوار اعلان",
                        checked = settings.showPostCallNotification,
                        onCheckedChange = onTogglePostCallNotification
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Filled.DarkMode,
                        title = "حالت تیره استودیویی",
                        subtitle = if (settings.darkThemeEnabled) "پوسته تیره با هاله قرمز و نارنجی" else "پوسته روشن گرم",
                        checked = settings.darkThemeEnabled,
                        onCheckedChange = onToggleDarkTheme,
                        testTag = "settings_dark_theme_switch"
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Filled.Timer,
                        title = "نمایش اعداد فارسی",
                        subtitle = "تبدیل تاریخ، مدت و حجم به ارقام فارسی",
                        checked = settings.usePersianDigits,
                        onCheckedChange = onTogglePersianDigits
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        icon = Icons.Filled.Lock,
                        title = "قفل رمز عبور برنامه (PIN)",
                        subtitle = if (settings.appLockEnabled) "قفل ۴ رقمی فعال است" else "برای حفظ حریم خصوصی تماس‌ها",
                        checked = settings.appLockEnabled,
                        onCheckedChange = { shouldEnable ->
                            if (shouldEnable) showPinDialog = true else onDisablePin()
                        },
                        testTag = "settings_pin_lock_switch"
                    )
                }
            }
        }
    }

    // Rule Picker Dialog
    if (showRuleDialog) {
        OptionPickerDialog(
            title = "قانون ضبط خودکار تماس",
            options = AutoRecordRule.entries.map { Triple(it, it.titleFa, it.subtitleFa) },
            selected = settings.autoRecordRule,
            onSelect = {
                onSelectAutoRecordRule(it)
                showRuleDialog = false
            },
            onDismiss = { showRuleDialog = false }
        )
    }

    // Quality Preset Dialog
    if (showQualityDialog) {
        OptionPickerDialog(
            title = "فرمت و کیفیت ضبط",
            options = AudioFormatPreset.entries.map {
                Triple(it, it.titleFa, "${it.subtitleFa} · ${it.approxSizePerMinLabel}")
            },
            selected = settings.formatPreset,
            onSelect = {
                onSelectFormatPreset(it)
                showQualityDialog = false
            },
            onDismiss = { showQualityDialog = false }
        )
    }

    // Audio Source Dialog
    if (showSourceDialog) {
        OptionPickerDialog(
            title = "منبع صدای ضبط",
            options = AudioSourceOption.entries.map { Triple(it, it.titleFa, it.subtitleFa) },
            selected = settings.audioSource,
            onSelect = {
                onSelectAudioSource(it)
                showSourceDialog = false
            },
            onDismiss = { showSourceDialog = false }
        )
    }

    // Auto-Delete Dialog
    if (showAutoDeleteDialog) {
        OptionPickerDialog(
            title = "پاکسازی خودکار تماس‌های قدیمی",
            options = AutoDeletePolicy.entries.map {
                Triple(it, it.titleFa, "فایل‌های نشان‌دار (مهم) هرگز حذف نمی‌شوند")
            },
            selected = settings.autoDeletePolicy,
            onSelect = {
                onSelectAutoDeletePolicy(it)
                showAutoDeleteDialog = false
            },
            onDismiss = { showAutoDeleteDialog = false }
        )
    }

    // Folder Rename Dialog
    if (showFolderNameDialog) {
        var name by remember { mutableStateOf(settings.folderName) }
        AlertDialog(
            onDismissRequest = { showFolderNameDialog = false },
            title = { Text("نام پوشه در فایل منیجر") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "پوشه به‌طور خودکار داخل مسیر Recordings ایجاد می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        label = { Text("نام پوشه (انگلیسی)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameDefaultFolder(name)
                        showFolderNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberRedOrange)
                ) {
                    Text("ذخیره")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFolderNameDialog = false }) { Text("انصراف") }
            }
        )
    }

    // Set 4-digit PIN Dialog
    if (showPinDialog) {
        var pin by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("تنظیم رمز عبور ۴ رقمی") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = {
                            if (it.length <= 4 && it.all(Char::isDigit)) {
                                pin = it
                                pinError = null
                            }
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text("رمز ۴ رقمی") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError != null) {
                        Text(pinError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pin.length == 4) {
                            onEnablePin(pin)
                            showPinDialog = false
                        } else {
                            pinError = "لطفاً دقیقاً ۴ رقم وارد کنید"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberRedOrange)
                ) {
                    Text("فعال‌سازی")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = EmberRedOrange,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(0.7.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = EmberGlowAmber, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EmberRedOrange
            )
        )
    }
}

@Composable
private fun SettingsClickRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit,
    testTag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = EmberGlowAmber, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsSliderRow(
    icon: ImageVector,
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = EmberGlowAmber, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = EmberRedOrange
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = EmberRedOrange,
                activeTrackColor = EmberRedOrange
            )
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.6.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
private fun <T> OptionPickerDialog(
    title: String,
    options: List<Triple<T, String, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                options.forEach { (option, label, sub) ->
                    val isSelected = option == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) EmberRedOrange.copy(alpha = 0.12f) else Color.Transparent)
                            .clickable { onSelect(option) }
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelect(option) },
                            colors = RadioButtonDefaults.colors(selectedColor = EmberRedOrange)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) EmberRedOrange else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("بستن") }
        }
    )
}
