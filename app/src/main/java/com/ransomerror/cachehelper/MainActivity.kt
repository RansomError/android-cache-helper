package com.ransomerror.cachehelper

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.storage.StorageManager
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var permissionStatus: TextView
    private var waitingForAccess = false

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
            text = "Одна кнопка для очистки доступного кеша приложений. При первом запуске Android попросит один раз выдать специальный доступ. После возвращения откроется системное подтверждение очистки.\n\nAndroid очищает внешние кеш-папки приложений. Приватный внутренний кеш отдельных приложений может остаться."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(18))
        }

        permissionStatus = TextView(this).apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(16))
        }

        root.addView(title, matchWidth())
        root.addView(description, matchWidth())
        root.addView(permissionStatus, matchWidth())

        addButton(root, "ОЧИСТИТЬ КЕШ ВСЕХ ПРИЛОЖЕНИЙ") {
            startCleanupFlow()
        }

        addButton(root, "Очистить кеш Cache Helper") {
            clearThisAppCache()
            Toast.makeText(this, "Кеш Cache Helper очищен", Toast.LENGTH_SHORT).show()
        }

        setContentView(root)
        clearThisAppCache()
        updatePermissionStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::permissionStatus.isInitialized) {
            updatePermissionStatus()
        }

        // After the user enables the special access in Android Settings,
        // continue automatically to the system cache-cleanup confirmation.
        if (waitingForAccess) {
            waitingForAccess = false
            if (hasAllFilesAccess()) {
                showSystemClearConfirmation()
            }
        }
    }

    @Deprecated("Deprecated in Android, retained for the system cache-clear result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CLEAR_CACHE) {
            when (resultCode) {
                RESULT_OK -> Toast.makeText(
                    this,
                    "Системная очистка кеша завершена",
                    Toast.LENGTH_LONG
                ).show()
                else -> Toast.makeText(
                    this,
                    "Очистка отменена или не завершилась",
                    Toast.LENGTH_LONG
                ).show()
            }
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

    private fun hasAllFilesAccess(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            Environment.isExternalStorageManager()
    }

    private fun updatePermissionStatus() {
        permissionStatus.text = if (hasAllFilesAccess()) {
            "Специальный доступ: разрешён"
        } else {
            "Специальный доступ: требуется настройка"
        }
    }

    private fun startCleanupFlow() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            AlertDialog.Builder(this)
                .setMessage("Автоматизированный системный запуск очистки поддерживается начиная с Android 11.")
                .setPositiveButton("ОК", null)
                .show()
            return
        }

        if (hasAllFilesAccess()) {
            showSystemClearConfirmation()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Нужно один раз выдать доступ")
            .setMessage(
                "Android требует специальный доступ «Управление всеми файлами». " +
                    "Нажми «Открыть настройки» и включи переключатель для Cache Helper. " +
                    "После возвращения сюда системное подтверждение очистки откроется автоматически."
            )
            .setPositiveButton("Открыть настройки") { _, _ ->
                waitingForAccess = true
                try {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } catch (_: Exception) {
                    try {
                        startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                    } catch (_: Exception) {
                        waitingForAccess = false
                        Toast.makeText(
                            this,
                            "Не удалось открыть настройки доступа",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun showSystemClearConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Очистить кеш приложений?")
            .setMessage(
                "Android сейчас покажет системное подтверждение. После согласия система удалит доступные внешние кеш-папки приложений. " +
                    "Приватные внутренние кеши, которые не входят в системную операцию, останутся нетронутыми."
            )
            .setPositiveButton("Продолжить") { _, _ ->
                try {
                    startActivityForResult(
                        Intent(StorageManager.ACTION_CLEAR_APP_CACHE),
                        REQUEST_CLEAR_CACHE
                    )
                } catch (_: Exception) {
                    Toast.makeText(
                        this,
                        "Не удалось открыть системную очистку кеша на этом устройстве",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun clearThisAppCache() {
        cacheDir.listFiles()?.forEach { file ->
            runCatching { file.deleteRecursively() }
        }
        externalCacheDir?.listFiles()?.forEach { file ->
            runCatching { file.deleteRecursively() }
        }
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val REQUEST_CLEAR_CACHE = 4102
    }
}
