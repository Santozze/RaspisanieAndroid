package ru.sanya.raspisanie

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

class MainActivity : Activity() {
    private var webView: WebView? = null
    private var fileChooserCallback: ValueCallback<Array<Uri>>? = null
    private var pendingExportJson: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val web = WebView(this)
        webView = web
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                fileChooserCallback?.onReceiveValue(null)
                fileChooserCallback = filePathCallback
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/json"
                    putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/json", "text/json", "text/plain"))
                }
                return try {
                    startActivityForResult(intent, REQUEST_IMPORT)
                    true
                } catch (_: Exception) {
                    fileChooserCallback?.onReceiveValue(null)
                    fileChooserCallback = null
                    false
                }
            }
        }
        web.addJavascriptInterface(ScheduleBridge(this), "ScheduleAndroid")
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }

    fun createScheduleBackup(json: String) {
        runOnUiThread {
            pendingExportJson = json
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "raspisanie-backup.json")
            }
            try {
                startActivityForResult(intent, REQUEST_EXPORT)
            } catch (_: Exception) {
                pendingExportJson = null
                Toast.makeText(this, "Не удалось открыть сохранение файла", Toast.LENGTH_LONG).show()
            }
        }
    }

    @Deprecated("Deprecated in Android API, kept for compatibility with the document picker")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_IMPORT) {
            val uri = if (resultCode == RESULT_OK) data?.data else null
            fileChooserCallback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
            fileChooserCallback = null
            return
        }
        if (requestCode == REQUEST_EXPORT) {
            val uri = if (resultCode == RESULT_OK) data?.data else null
            val content = pendingExportJson
            pendingExportJson = null
            if (uri == null || content == null) return
            try {
                contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(content) }
                    ?: throw IllegalStateException("Не удалось открыть файл для записи")
                Toast.makeText(this, "Резервная копия сохранена", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Ошибка сохранения: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        private const val REQUEST_IMPORT = 4101
        private const val REQUEST_EXPORT = 4102
    }
}

class ScheduleBridge(private val activity: MainActivity) {
    private val appContext = activity.applicationContext

    @JavascriptInterface
    fun getScheduleJson(): String = ScheduleData.raw(appContext)

    @JavascriptInterface
    fun saveScheduleJson(json: String): String = ScheduleData.save(appContext, json)

    @JavascriptInterface
    fun exportScheduleJson(json: String) {
        activity.createScheduleBackup(json)
    }

    @JavascriptInterface
    fun setTheme(theme: String) {
        val safeTheme = theme.takeIf { it in setOf("ios", "pink", "light", "ocean") } ?: "ios"
        appContext.getSharedPreferences("schedule_settings", Context.MODE_PRIVATE)
            .edit().putString("theme", safeTheme).apply()
        ScheduleWidget.refresh(appContext)
    }

    @JavascriptInterface
    fun setCustomTheme(json: String) {
        val prefs = appContext.getSharedPreferences("schedule_settings", Context.MODE_PRIVATE)
        if (json.isBlank()) {
            prefs.edit().remove("custom_theme_json").apply()
            ScheduleWidget.refresh(appContext)
            return
        }
        try {
            val colors = org.json.JSONObject(json)
            val keys = listOf("bg", "surface", "surface2", "text", "muted", "accent")
            val valid = keys.all { key -> colors.optString(key, "").matches(Regex("#[0-9a-fA-F]{6}")) }
            if (valid) prefs.edit().putString("custom_theme_json", colors.toString()).apply()
        } catch (_: Exception) { }
        ScheduleWidget.refresh(appContext)
    }

    @JavascriptInterface
    fun setGroup(group: Int) {
        appContext.getSharedPreferences("schedule_settings", Context.MODE_PRIVATE)
            .edit().putInt("group", if (group == 1) 1 else 2).apply()
        ScheduleWidget.refresh(appContext)
    }

    @JavascriptInterface
    fun setWidgetLessonCount(count: Int) {
        appContext.getSharedPreferences("schedule_settings", Context.MODE_PRIVATE)
            .edit().putInt("widget_lesson_count", count.coerceIn(1, 7)).apply()
        ScheduleWidget.refresh(appContext)
    }

    @JavascriptInterface
    fun refreshWidget() = ScheduleWidget.refresh(appContext)

    @JavascriptInterface
    fun openRepository() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Santozze/RaspisanieAndroid"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        appContext.startActivity(intent)
    }
}
