package ru.sanya.raspisanie

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.LocalTime
import java.time.DayOfWeek

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val today = LocalDate.now()
        val day = today.dayOfWeek
        val lessons = ScheduleData.week[day].orEmpty()
        val now = LocalTime.now()
        val current = lessons.firstOrNull { now < it.end }
        val title: String
        val detail: String
        if (current == null) {
            title = "Уроков больше нет"
            detail = "8Д · Вторая смена"
        } else {
            val active = now >= current.start
            title = current.name
            detail = (if (active) "Сейчас · до " else "Далее · ") +
                "${current.start}–${current.end} · ${current.number}-й урок"
        }
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)
            views.setTextViewText(R.id.widget_subject, title)
            views.setTextViewText(R.id.widget_details, detail)
            val launch = Intent(context, MainActivity::class.java)
            val pending = PendingIntent.getActivity(context, id, launch, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_title, pending)
            views.setOnClickPendingIntent(R.id.widget_subject, pending)
            views.setOnClickPendingIntent(R.id.widget_details, pending)
            manager.updateAppWidget(id, views)
        }
    }
}

data class Lesson(val number: Int, val name: String, val start: LocalTime, val end: LocalTime)
object ScheduleData {
    private fun l(n: Int, name: String, s: String, e: String) =
        Lesson(n, name, LocalTime.parse(s), LocalTime.parse(e))
    val week = mapOf(
        DayOfWeek.MONDAY to listOf(
            l(1,"Русский язык","13:30","14:10"), l(2,"Математика","14:20","15:00"),
            l(3,"Химия","15:10","15:50"), l(4,"Труд","16:05","16:45"),
            l(5,"Литература","16:55","17:35"), l(6,"ОБЗР","17:40","18:15")),
        DayOfWeek.TUESDAY to listOf(
            l(1,"Математика","13:30","14:10"), l(2,"История","14:20","15:00"),
            l(3,"Физкультура","15:10","15:50"), l(4,"ПрРус","16:05","16:45"),
            l(5,"Английский язык","16:55","17:35"), l(6,"Русский язык","17:40","18:15"),
            l(7,"География","18:20","18:55")),
        DayOfWeek.WEDNESDAY to listOf(
            l(1,"Английский язык","13:30","14:10"), l(2,"Математика","14:20","15:00"),
            l(3,"ИКТ","15:10","15:50"), l(4,"История","16:05","16:45"),
            l(5,"Биология","16:55","17:35"), l(6,"Физика","17:40","18:15"),
            l(7,"Физкультура","18:20","18:55")),
        DayOfWeek.THURSDAY to listOf(
            l(1,"Математика","13:30","14:10"), l(2,"Литература","14:20","15:00"),
            l(3,"Математика","15:10","15:50"), l(4,"Русский язык","16:05","16:45"),
            l(5,"География","16:55","17:35"), l(6,"Музыка","17:40","18:15")),
        DayOfWeek.FRIDAY to listOf(
            l(1,"Математика","13:30","14:10"), l(2,"Английский язык","14:20","15:00"),
            l(3,"Физика","15:10","15:50"), l(4,"Физкультура","16:05","16:45"),
            l(5,"Биология","16:55","17:35"), l(6,"Химия","17:40","18:15"),
            l(7,"История","18:20","18:55"))
    )
}
