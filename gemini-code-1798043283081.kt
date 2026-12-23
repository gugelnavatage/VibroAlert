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
        val text = (extras.getCharSequence("android.text")?.toString() ?: "") + " " +
            (extras.getCharSequence("android.title")?.toString() ?: "")

        val prefs = getSharedPreferences("vibro_prefs", MODE_PRIVATE)
        val filter = prefs.getString("filter_text", "")?.trim().orEmpty()
        if (filter.isNotEmpty() && !text.contains(filter, ignoreCase = true)) return

        val patternStr = prefs.getString("pattern", "0,120,80,120,80,400") ?: "0,120,80,120,80,400"
        val timings = patternStr.split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .toLongArray()

        if (timings.size >= 2) {
            vibratePattern(this, timings)
        }
    }

    companion object {
        fun vibratePattern(context: Context, timings: LongArray) {
            val effect = VibrationEffect.createWaveform(timings, -1)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(VibratorManager::class.java)
                manager?.defaultVibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(VIBRATOR_SERVICE) as Vibrator
                vibrator.vibrate(effect)
            }
        }
    }
}