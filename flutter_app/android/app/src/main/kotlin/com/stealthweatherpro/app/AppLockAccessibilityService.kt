package com.stealthweatherpro.app

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class AppLockAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val target = event.packageName?.toString() ?: return
        if (target == packageName || target == "com.android.systemui") return
        val prefs = getSharedPreferences("skyline_app_lock", MODE_PRIVATE)
        val locked = prefs.getStringSet("locked_packages", emptySet()) ?: emptySet()
        if (locked.contains(target)) performGlobalAction(GLOBAL_ACTION_HOME)
    }
    override fun onInterrupt() {}
}
