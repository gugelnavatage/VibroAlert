package com.example.vibroalert

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class AlertListenerService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "org.telegram.messenger") return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        val combined = "$title $text"

        val prefs = getSharedPreferences("vibro_prefs", MODE_PRIVATE)
        val filter = prefs.getString("filter_text", "")?.trim().orEmpty()
        if (filter.isNotEmpty() && !combined.contains(filter, ignoreCase = true)) return

        val patternStr = prefs.getString("pattern", "0,120,80,120,80,400")
            ?: "0,120,80,120,80,400"
        val timings = patternStr.split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .toLongArray()

        if (timings.size < 2) return
        vibratePattern(timings)
    }

    private fun vibratePattern(timings: LongArray) {
        val effect = VibrationEffect.createWaveform(timings, -1)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator?.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            @Suppress("DEPRECATION")
            vibrator?.vibrate(effect)
        }
    }
}
