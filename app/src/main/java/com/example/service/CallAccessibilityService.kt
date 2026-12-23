package com.example.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Optional lightweight AccessibilityService for Xiaomi MIUI/HyperOS stability.
 * Does NOT read screen text or window content (canRetrieveWindowContent="false").
 */
class CallAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally lightweight: keeps process priority high during calls on MIUI/HyperOS
    }

    override fun onInterrupt() {
        // No-op
    }
}
