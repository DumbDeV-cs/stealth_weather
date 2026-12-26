package com.stealthweatherpro.app

import android.content.Intent
import android.provider.Settings
import android.view.WindowManager
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.android.FlutterActivity
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "skyline_weather/privacy")
            .setMethodCallHandler { call, result ->
                if (call.method == "setSecure") {
                    val enabled = call.argument<Boolean>("enabled") ?: false
                    if (enabled) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    result.success(null)
                } else result.notImplemented()
            }
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "skyline_weather/app_lock")
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "getInstalledApps" -> {
                        try {
                            val pm = packageManager
                            val apps = pm.getInstalledApplications(0)
                                .filter { it.packageName != packageName }
                                .map { app -> mapOf("packageName" to app.packageName, "appName" to pm.getApplicationLabel(app).toString()) }
                                .sortedBy { (it["appName"] as String).lowercase() }
                            result.success(apps)
                        } catch (e: Exception) { result.error("APP_LIST_FAILED", e.message, null) }
                    }
                    "getLockedApps" -> result.success(getSharedPreferences("skyline_app_lock", MODE_PRIVATE).getStringSet("locked_packages", emptySet())?.toList() ?: emptyList<String>())
                    "setLockedApps" -> {
                        val packages = call.argument<List<String>>("packages") ?: emptyList()
                        getSharedPreferences("skyline_app_lock", MODE_PRIVATE).edit().putStringSet("locked_packages", packages.toSet()).apply()
                        result.success(null)
                    }
                    "isAccessibilityEnabled" -> {
                        val service = "$packageName/.AppLockAccessibilityService"
                        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
                            ?.split(':')?.any { it.equals(service, ignoreCase = true) } ?: false
                        result.success(enabled)
                    }
                    "openAccessibilitySettings" -> {
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        result.success(null)
                    }
                    else -> result.notImplemented()
                }
            }
    }
}
