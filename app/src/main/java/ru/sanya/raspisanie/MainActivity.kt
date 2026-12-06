package ru.sanya.raspisanie

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(ScheduleBridge(this), "ScheduleAndroid")
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }
}

class ScheduleBridge(context: Context) {
    private val appContext = context.applicationContext

    @JavascriptInterface
    fun getScheduleJson(): String = ScheduleData.raw(appContext)

    @JavascriptInterface
    fun saveScheduleJson(json: String): String = ScheduleData.save(appContext, json)

    @JavascriptInterface
    fun setTheme(theme: String) {
        val safeTheme = theme.takeIf { it in setOf("ios", "pink", "light", "ocean") } ?: "ios"
        appContext.getSharedPreferences("schedule_settings", Context.MODE_PRIVATE)
            .edit().putString("theme", safeTheme).apply()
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
