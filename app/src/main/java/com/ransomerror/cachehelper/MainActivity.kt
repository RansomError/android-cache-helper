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
            text = "Очищает кеш, который Android разрешает удалить централизованно. При первом запуске нужно выдать специальный доступ, затем подтвердить очистку в системном окне.\n\nВажно: Android очищает внешние кеш-папки приложений. Приватный внутренний кеш некоторых приложений может остаться."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(18))
        }

        permissionStatus = TextView(this).apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        }

        root.addView(title, matchWidth())
        root.addView(description, matchWidth())
        root.addView(permissionStatus, matchWidth())

        addButton(root, "1. РАЗРЕШИТЬ ДОСТУП К ФАЙЛАМ") {
            requestAllFilesAccess()
        }

        addButton(root, "2. ОЧИСТИТЬ КЕШ ВСЕХ ПРИЛОЖЕНИЙ") {
            clearAppCaches()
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
            "Доступ к файлам: разрешён"
        } else {
            "Доступ к файлам: не предоставлен"
        }
    }

    private fun requestAllFilesAccess() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            AlertDialog.Builder(this)
                .setMessage("Централизованная очистка кеша поддерживается начиная с Android 11.")
                .setPositiveButton("ОК", null)
                .show()
            return
        }

        if (hasAllFilesAccess()) {
            Toast.makeText(this, "Доступ уже предоставлен", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Разрешить доступ к файлам")
            .setMessage(
                "Android требует специальный доступ «Управление всеми файлами» для вызова системной очистки кеша. " +
                    "На следующем экране включи переключатель для Cache Helper. Само удаление будет отдельно подтверждено Android."
            )
            .setPositiveButton("Открыть настройки") { _, _ ->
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
                        startActivity(Intent(Settings.ACTION_SETTINGS))
                    }
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun clearAppCaches() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            Toast.makeText(
                this,
                "Эта функция требует Android 11 или новее",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (!hasAllFilesAccess()) {
            AlertDialog.Builder(this)
                .setTitle("Нужно разрешение")
                .setMessage("Сначала нажми «Разрешить доступ к файлам» и включи специальный доступ для Cache Helper.")
                .setPositiveButton("Выдать доступ") { _, _ -> requestAllFilesAccess() }
                .setNegativeButton("Отмена", null)
                .show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Очистить кеш приложений?")
            .setMessage(
                "Сейчас откроется системное подтверждение Android. Если подтвердить, Android очистит доступные внешние кеш-папки приложений. " +
                    "Внутренние приватные кеши, которые система не включает в эту операцию, останутся нетронутыми."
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
