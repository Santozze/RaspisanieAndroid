package ru.sanya.raspisanie

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        updateWidgets(context, manager, ids)
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ScheduleWidget::class.java))
            if (ids.isNotEmpty()) updateWidgets(context, manager, ids)
        }

        private fun updateWidgets(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val today = LocalDate.now()
            val lessons = ScheduleData.week[today.dayOfWeek].orEmpty()
            val now = LocalTime.now()
            val nextIndex = lessons.indexOfFirst { now < it.end }.let { if (it < 0) lessons.size else it }
            val current = lessons.getOrNull(nextIndex)
            val active = current != null && now >= current.start
            val prefs = context.getSharedPreferences("schedule_settings", Context.MODE_PRIVATE)
            val theme = prefs.getString("theme", "pink") ?: "pink"
            val group = prefs.getInt("group", 2)
            val accent = when (theme) {
                "ios" -> Color.rgb(135, 190, 255)
                "light" -> Color.rgb(157, 75, 111)
                "ocean" -> Color.rgb(128, 216, 232)
                else -> Color.rgb(255, 177, 204)
            }
            val accentSoft = when (theme) {
                "ios" -> Color.rgb(37, 53, 73)
                "light" -> Color.rgb(245, 220, 232)
                "ocean" -> Color.rgb(29, 61, 77)
                else -> Color.rgb(87, 56, 71)
            }
            val status = when {
                current == null -> "ГОТОВО"
                active -> "СЕЙЧАС"
                else -> "ДАЛЕЕ"
            }
            val room = current?.let { ScheduleData.rooms[it.name] ?: "212" } ?: "—"
            val dayName = today.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("ru"))
                .replaceFirstChar { it.uppercase(Locale("ru")) }
            val upcoming = if (current == null) emptyList() else lessons.drop(nextIndex + 1).take(3)

            ids.forEach { id ->
                val views = RemoteViews(context.packageName, R.layout.widget_schedule)
                views.setTextViewText(R.id.widget_status, status)
                views.setTextViewText(R.id.widget_number, current?.let { "${it.number} урок" } ?: "На сегодня")
                views.setTextViewText(R.id.widget_subject, current?.name ?: "Уроков больше нет")
                views.setTextViewText(R.id.widget_room, if (current == null) "" else "каб. $room")
                views.setTextViewText(R.id.widget_dayline, current?.let { "$dayName · ${it.start}–${it.end}" } ?: "Можно отдыхать")
                views.setTextViewText(R.id.widget_group, "Подгруппа $group")
                views.setTextViewText(R.id.widget_later_title, "ПОТОМ")

                val rowIds = listOf(
                    Triple(R.id.widget_next1_time, R.id.widget_next1_name, R.id.widget_next1_room),
                    Triple(R.id.widget_next2_time, R.id.widget_next2_name, R.id.widget_next2_room),
                    Triple(R.id.widget_next3_time, R.id.widget_next3_name, R.id.widget_next3_room)
                )
                rowIds.forEachIndexed { index, row ->
                    val lesson = upcoming.getOrNull(index)
                    if (lesson == null) {
                        views.setViewVisibility(row.first, View.GONE)
                        views.setViewVisibility(row.second, View.GONE)
                        views.setViewVisibility(row.third, View.GONE)
                    } else {
                        views.setViewVisibility(row.first, View.VISIBLE)
                        views.setViewVisibility(row.second, View.VISIBLE)
                        views.setViewVisibility(row.third, View.VISIBLE)
                        views.setTextViewText(row.first, lesson.start.toString())
                        views.setTextViewText(row.second, lesson.name)
                        views.setTextViewText(row.third, ScheduleData.rooms[lesson.name] ?: "212")
                    }
                }

                views.setTextColor(R.id.widget_status, accent)
                views.setTextColor(R.id.widget_subject, Color.WHITE)
                views.setTextColor(R.id.widget_room, accent)
                views.setTextColor(R.id.widget_later_title, accent)
                listOf(R.id.widget_next1_time, R.id.widget_next2_time, R.id.widget_next3_time).forEach {
                    views.setTextColor(it, accent)
                }
                listOf(R.id.widget_next1_room, R.id.widget_next2_room, R.id.widget_next3_room).forEach {
                    views.setTextColor(it, accent)
                    views.setInt(it, "setBackgroundColor", accentSoft)
                }

                val launch = Intent(context, MainActivity::class.java)
                val pending = PendingIntent.getActivity(
                    context, id, launch,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, pending)
                manager.updateAppWidget(id, views)
            }
        }
    }
}

data class Lesson(val number: Int, val name: String, val start: LocalTime, val end: LocalTime)

object ScheduleData {
    fun l(n: Int, name: String, s: String, e: String) =
        Lesson(n, name, LocalTime.parse(s), LocalTime.parse(e))

    val rooms = mapOf("Английский язык" to "218")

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
