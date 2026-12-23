package com.example.vibroalert

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("vibro_prefs", MODE_PRIVATE)

        val patternInput = EditText(this).apply {
            hint = "Паттерн (мс): пауза,вибро,пауза,вибро..."
            setText(prefs.getString("pattern", "0,120,80,120,80,400"))
        }

        val filterInput = EditText(this).apply {
            hint = "Фильтр по тексту (например PUMP или пусто)"
            setText(prefs.getString("filter_text", ""))
        }

        val saveBtn = Button(this).apply {
            text = "Сохранить"
            setOnClickListener {
                prefs.edit()
                    .putString("pattern", patternInput.text.toString())
                    .putString("filter_text", filterInput.text.toString())
                    .apply()
                Toast.makeText(context, "Сохранено", Toast.LENGTH_SHORT).show()
            }
        }

        val testBtn = Button(this).apply {
            text = "Тест вибрации"
            setOnClickListener {
                val timings = patternInput.text.toString()
                    .split(",")
                    .mapNotNull { it.trim().toLongOrNull() }
                    .toLongArray()
                if (timings.size >= 2) {
                    AlertListenerService.vibratePattern(this@MainActivity, timings)
                }
            }
        }

        val permBtn = Button(this).apply {
            text = "Открыть доступ к уведомлениям"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 80, 40, 40)
            addView(patternInput)
            addView(filterInput)
            addView(saveBtn)
            addView(testBtn)
            addView(permBtn)
        }

        setContentView(layout)
    }
}