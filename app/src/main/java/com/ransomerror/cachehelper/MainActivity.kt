package com.ransomerror.cachehelper

import android.app.Activity
import android.app.AlertDialog
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var usageAccessStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(28), dp(24), dp(28))
        }

        val title = TextView(this).apply {
            text = "Cache Helper"
            textSize = 28f
            gravity = Gravity.CENTER
        }

        val description = TextView(this).apply {
            text = "Освобождай место и управляй кешем приложений. Кеш самого Cache Helper очищается автоматически при каждом запуске.\n\nAndroid не выдаёт обычным приложениям право незаметно удалять кеш других приложений. Кнопка ниже откроет системный список приложений, где очистку можно выполнить вручную."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(20))
        }

        usageAccessStatus = TextView(this).apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        }

        root.addView(title, matchWidth())
        root.addView(description, matchWidth())
        root.addView(usageAccessStatus, matchWidth())

        addButton(root, "Разрешить просмотр статистики памяти") {
            requestUsageAccess()
        }

        addButton(root, "ОЧИСТИТЬ КЕШ ВСЕХ ПРИЛОЖЕНИЙ") {
            showClearAllExplanation()
        }

        addButton(root, "Очистить кеш Cache Helper") {
            clearThisAppCache()
            Toast.makeText(this, "Кеш Cache Helper очищен", Toast.LENGTH_SHORT).show()
        }

        addButton(root, "Открыть настройки хранилища") {
            openStorageSettings()
        }

        setContentView(root)

        // The app may always clear files in its own cache directory.
        clearThisAppCache()
        updateUsageAccessStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::usageAccessStatus.isInitialized) {
            updateUsageAccessStatus()
        }
    }

    private fun addButton(root: LinearLayout, label: String, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            setOnClickListener { action() }
        }
        val params = matchWidth().apply {
            topMargin = dp(8)
        }
        root.addView(button, params)
    }

    private fun clearThisAppCache() {
        cacheDir.listFiles()?.forEach { file ->
            runCatching { file.deleteRecursively() }
        }
        externalCacheDir?.listFiles()?.forEach { file ->
            runCatching { file.deleteRecursively() }
        }
    }

    private fun hasUsageAccess(): Boolean {
        return try {
            val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                packageName
            ) == AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    private fun updateUsageAccessStatus() {
        usageAccessStatus.text = if (hasUsageAccess()) {
            "Доступ к статистике использования: разрешён"
        } else {
            "Доступ к статистике использования: не предоставлен"
        }
    }

    private fun requestUsageAccess() {
        if (hasUsageAccess()) {
            Toast.makeText(this, "Доступ уже предоставлен", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Доступ к статистике памяти")
            .setMessage(
                "Это специальный доступ Android для просмотра статистики использования приложений. " +
                    "Он НЕ даёт права удалять кеш других приложений. Разрешение можно включить на следующем экране."
            )
            .setPositiveButton("Открыть настройки") { _, _ ->
                try {
                    startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                } catch (_: Exception) {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showClearAllExplanation() {
        AlertDialog.Builder(this)
            .setTitle("Очистка кеша приложений")
            .setMessage(
                "Android блокирует автоматическое удаление приватного кеша других приложений для обычных APK. " +
                    "Даже доступ к статистике не снимает это ограничение. Сейчас откроется системный список приложений. " +
                    "Выбери приложение, затем открой «Хранилище» и нажми «Очистить кеш». Повтори для нужных приложений."
            )
            .setPositiveButton("Открыть список приложений") { _, _ ->
                openAppManagement()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun openAppManagement() {
        val actions = listOf(
            Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS,
            Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS,
            Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
            Settings.ACTION_SETTINGS
        )

        for (action in actions) {
            try {
                startActivity(Intent(action))
                return
            } catch (_: Exception) {
                // Try the next settings screen available on this Android version.
            }
        }
    }

    private fun openStorageSettings() {
        val actions = listOf(
            Settings.ACTION_MANAGE_STORAGE,
            Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
            Settings.ACTION_SETTINGS
        )

        for (action in actions) {
            try {
                startActivity(Intent(action))
                return
            } catch (_: Exception) {
                // Try the next settings screen available on this Android version.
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
