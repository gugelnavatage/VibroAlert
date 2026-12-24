package com.example.vibroalert

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("vibro_prefs", MODE_PRIVATE)

        val root = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val filterInput = EditText(this).apply {
            hint = "Фильтр текста (необязательно)"
            setText(prefs.getString("filter_text", ""))
        }

        val patternInput = EditText(this).apply {
            hint = "Паттерн (мс, напр. 0,120,80,120,80,400)"
            setText(prefs.getString("pattern", "0,120,80,120,80,400"))
        }

        val saveBtn = Button(this).apply {
            text = "Сохранить настройки"
            setOnClickListener {
                prefs.edit()
                    .putString("filter_text", filterInput.text.toString())
                    .putString("pattern", patternInput.text.toString().ifBlank { "0,120,80,120,80,400" })
                    .apply()
                Toast.makeText(this@MainActivity, "Сохранено", Toast.LENGTH_SHORT).show()
            }
        }

        val permBtn = Button(this).apply {
            text = "Открыть доступ к уведомлениям"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }

        root.addView(filterInput)
        root.addView(patternInput)
        root.addView(saveBtn)
        root.addView(permBtn)

        setContentView(root)
    }
}
