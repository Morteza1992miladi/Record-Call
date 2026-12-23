package com.example.receiver

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.example.data.model.CallDirection
import com.example.service.CallRecorderService

class CallStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return

        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasMic) return

        val stateStr = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return
        @Suppress("DEPRECATION")
        val numberExtra = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER).orEmpty().trim()

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastState = prefs.getString(KEY_LAST_STATE, TelephonyManager.EXTRA_STATE_IDLE)
        val savedNumber = prefs.getString(KEY_LAST_NUMBER, "").orEmpty()
        // Never let a duplicate empty broadcast overwrite a valid captured phone number
        val effectiveNumber = numberExtra.ifBlank { savedNumber }

        when (stateStr) {
            TelephonyManager.EXTRA_STATE_RINGING -> {
                prefs.edit().apply {
                    putString(KEY_LAST_STATE, TelephonyManager.EXTRA_STATE_RINGING)
                    putBoolean(KEY_IS_INCOMING, true)
                    if (effectiveNumber.isNotBlank()) {
                        putString(KEY_LAST_NUMBER, effectiveNumber)
                    }
                    apply()
                }
            }

            TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                val isIncoming = if (lastState == TelephonyManager.EXTRA_STATE_OFFHOOK) {
                    prefs.getBoolean(KEY_IS_INCOMING, false)
                } else {
                    lastState == TelephonyManager.EXTRA_STATE_RINGING
                }
                val direction = if (isIncoming) CallDirection.INCOMING else CallDirection.OUTGOING

                if (lastState != TelephonyManager.EXTRA_STATE_OFFHOOK) {
                    CallRecorderService.startCallRecording(context, direction, effectiveNumber)
                } else if (numberExtra.isNotBlank() && numberExtra != savedNumber) {
                    // Late duplicate broadcast carried the real phone number
                    CallRecorderService.updateCallerNumber(context, numberExtra)
                }

                prefs.edit().apply {
                    putString(KEY_LAST_STATE, TelephonyManager.EXTRA_STATE_OFFHOOK)
                    putBoolean(KEY_IS_INCOMING, isIncoming)
                    if (effectiveNumber.isNotBlank()) {
                        putString(KEY_LAST_NUMBER, effectiveNumber)
                    }
                    apply()
                }
            }

            TelephonyManager.EXTRA_STATE_IDLE -> {
                if (lastState == TelephonyManager.EXTRA_STATE_OFFHOOK) {
                    CallRecorderService.stopRecording(context)
                }
                prefs.edit()
                    .putString(KEY_LAST_STATE, TelephonyManager.EXTRA_STATE_IDLE)
                    .putBoolean(KEY_IS_INCOMING, false)
                    .putString(KEY_LAST_NUMBER, "")
                    .apply()
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "call_state_tracker"
        private const val KEY_LAST_STATE = "last_state"
        private const val KEY_IS_INCOMING = "is_incoming"
        private const val KEY_LAST_NUMBER = "last_number"
    }
}
