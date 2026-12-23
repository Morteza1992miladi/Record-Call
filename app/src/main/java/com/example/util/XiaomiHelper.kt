package com.example.util

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.DocumentsContract
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.core.content.ContextCompat
import com.example.service.CallAccessibilityService

data class DeviceHealthStatus(
    val hasMicPermission: Boolean,
    val hasPhoneStatePermission: Boolean,
    val hasCallLogPermission: Boolean,
    val hasContactsPermission: Boolean,
    val hasNotificationPermission: Boolean,
    val isBatteryUnrestricted: Boolean,
    val isAccessibilityEnabled: Boolean,
    val isXiaomiDevice: Boolean,
    val deviceModelLabel: String
) {
    val hasCorePermissions: Boolean
        get() = hasMicPermission && hasPhoneStatePermission
}

object XiaomiHelper {

    fun isXiaomiOrRedmi(): Boolean {
        val manufacturer = Build.MANUFACTURER.orEmpty().lowercase()
        val brand = Build.BRAND.orEmpty().lowercase()
        return manufacturer.contains("xiaomi") || brand.contains("xiaomi") ||
            brand.contains("redmi") || brand.contains("poco")
    }

    fun getDeviceLabel(): String {
        val manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty()
        return "$manufacturer $model".trim()
    }

    fun getRequiredRuntimePermissions(): Array<String> {
        val list = mutableListOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.READ_CONTACTS
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        return list.toTypedArray()
    }

    fun checkHealth(context: Context): DeviceHealthStatus {
        fun granted(perm: String) =
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isUnrestricted = powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false

        return DeviceHealthStatus(
            hasMicPermission = granted(Manifest.permission.RECORD_AUDIO),
            hasPhoneStatePermission = granted(Manifest.permission.READ_PHONE_STATE),
            hasCallLogPermission = granted(Manifest.permission.READ_CALL_LOG),
            hasContactsPermission = granted(Manifest.permission.READ_CONTACTS),
            hasNotificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                granted(Manifest.permission.POST_NOTIFICATIONS)
            } else true,
            isBatteryUnrestricted = isUnrestricted,
            isAccessibilityEnabled = isAccessibilityServiceEnabled(context),
            isXiaomiDevice = isXiaomiOrRedmi(),
            deviceModelLabel = getDeviceLabel()
        )
    }

    private fun isAccessibilityServiceEnabled(context: Context): Boolean {
        return runCatching {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
                ?: return false
            val enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            val targetPackage = context.packageName
            val targetClass = CallAccessibilityService::class.java.name
            enabledServices.any {
                it.resolveInfo?.serviceInfo?.packageName == targetPackage &&
                    it.resolveInfo?.serviceInfo?.name == targetClass
            }
        }.getOrDefault(false)
    }

    fun openAppSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        safeStart(context, intent)
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (!safeStart(context, intent)) {
            openAppSettings(context)
        }
    }

    fun openXiaomiAutostartSettings(context: Context) {
        val candidates = listOf(
            Intent().setComponent(
                ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                )
            ),
            Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                setClassName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.permissions.PermissionsEditorActivity"
                )
                putExtra("extra_pkgname", context.packageName)
            },
            Intent("miui.intent.action.OP_AUTO_START").addCategory(Intent.CATEGORY_DEFAULT)
        )
        for (candidate in candidates) {
            candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (safeStart(context, candidate)) return
        }
        openAppSettings(context)
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        safeStart(context, intent)
    }

    fun openRecordingsFolder(context: Context, folderName: String, customTreeUri: String?) {
        // If user chose a custom folder via SAF, open it directly
        if (!customTreeUri.isNullOrBlank()) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(customTreeUri), DocumentsContract.Document.MIME_TYPE_DIR)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (safeStart(context, intent)) return
        }

        // Try Xiaomi File Manager or Android Files directly to Recordings/<folderName>
        val baseDir = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "Recordings" else "Music"
        val docUri = Uri.parse("content://com.android.externalstorage.documents/document/primary%3A$baseDir%2F$folderName")
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(docUri, "vnd.android.document/directory")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (safeStart(context, viewIntent)) return

        val fallbackFiles = Intent(Intent.ACTION_VIEW).apply {
            type = "audio/*"
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (safeStart(context, fallbackFiles)) return

        val docsIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "audio/*"
            addCategory(Intent.CATEGORY_OPENABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        safeStart(context, docsIntent)
    }

    private fun safeStart(context: Context, intent: Intent): Boolean {
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
