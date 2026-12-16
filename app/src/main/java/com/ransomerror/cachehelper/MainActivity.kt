package com.ransomerror.cachehelper

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(28), dp(24), dp(28))
        }

        val title = TextView(this).apply {
            text = "Cache Helper"
            textSize = 28f
            gravity = Gravity.CENTER
        }

        val description = TextView(this).apply {
            text = "Кеш самого Cache Helper очищается при запуске.\n\nAndroid не разрешает обычным приложениям удалять приватный кеш других приложений. Сейчас откроются системные настройки хранилища — там можно проверить занятое место и доступные способы очистки."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, dp(20), 0, dp(24))
        }

        val openSettings = Button(this).apply {
            text = "Открыть настройки хранилища"
            setOnClickListener { openStorageSettings() }
        }

        root.addView(title, matchWidth())
        root.addView(description, matchWidth())
        root.addView(openSettings, matchWidth())
        setContentView(root)

        clearThisAppCache()
        root.post { openStorageSettings() }
    }

    private fun clearThisAppCache() {
        cacheDir.listFiles()?.forEach { file ->
            runCatching { file.deleteRecursively() }
        }
        externalCacheDir?.listFiles()?.forEach { file ->
            runCatching { file.deleteRecursively() }
        }
    }

    private fun openStorageSettings() {
        val intents = mutableListOf<Intent>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            intents += Intent(Settings.ACTION_MANAGE_STORAGE)
        }
        intents += Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
        intents += Intent(Settings.ACTION_SETTINGS)

        for (intent in intents) {
            try {
                if (intent.resolveActivity(packageManager) != null) {
                    startActivity(intent)
                    return
                }
            } catch (_: Exception) {
                // Try the next system settings screen.
            }
        }
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
