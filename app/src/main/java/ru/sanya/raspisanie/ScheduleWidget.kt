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
            val prefs = context.getSharedPreferences("schedule_settings", Context.MODE_PRIVATE)
            val group = if (prefs.getInt("group", 2) == 1) 1 else 2
            val widgetLessonCount = prefs.getInt("widget_lesson_count", 3).coerceIn(1, 7)
            val now = LocalTime.now()
            // Today's card must stay "ГОТОВО / На сегодня" after the final lesson.
            // The right-hand "ПОТОМ" column can then preview the next school day.
            val todayLessons = ScheduleData.week[today.dayOfWeek].orEmpty().map { it.forGroup(group) }
            val todayIndex = todayLessons.indexOfFirst { now < it.end }
            val isDoneForToday = todayIndex < 0
            val nextDate = if (!isDoneForToday) today else {
                (1L..7L).map { today.plusDays(it) }.firstOrNull { date ->
                    ScheduleData.week[date.dayOfWeek].orEmpty().isNotEmpty()
                } ?: today
            }
            val lessons = if (nextDate == today) todayLessons
                else ScheduleData.week[nextDate.dayOfWeek].orEmpty().map { it.forGroup(group) }
            val nextIndex = if (nextDate == today) todayIndex else 0
            val current = if (isDoneForToday) null else lessons.getOrNull(nextIndex)
            val active = current != null && nextDate == today && now >= current.start
            val target = current?.let { if (active) it.end else it.start }
            val secondsLeft = target?.let {
                java.time.Duration.between(java.time.LocalDateTime.now(), java.time.LocalDateTime.of(nextDate, it)).seconds.coerceAtLeast(0)
            } ?: 0L
            val countdown = "%02d:%02d:%02d".format(secondsLeft / 3600, (secondsLeft % 3600) / 60, secondsLeft % 60)
            val theme = prefs.getString("theme", "ios") ?: "ios"
            val accent = when (theme) {
                "pink" -> Color.rgb(255, 177, 204)
                "light" -> Color.rgb(157, 75, 111)
                "ocean" -> Color.rgb(128, 216, 232)
                else -> Color.rgb(135, 190, 255)
            }
            val accentSoft = when (theme) {
                "pink" -> Color.rgb(87, 56, 71)
                "light" -> Color.rgb(245, 220, 232)
                "ocean" -> Color.rgb(29, 61, 77)
                else -> Color.rgb(37, 53, 73)
            }
            val status = when {
                current == null -> "ГОТОВО"
                active -> "СЕЙЧАС"
                else -> "ДАЛЕЕ"
            }
            val dayName = nextDate.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("ru"))
                .replaceFirstChar { it.uppercase(Locale("ru")) }
            val upcoming = if (isDoneForToday) lessons.take(widgetLessonCount) else lessons.drop(nextIndex + 1).take(widgetLessonCount)

            ids.forEach { id ->
                val views = RemoteViews(context.packageName, R.layout.widget_schedule)
                views.setTextViewText(R.id.widget_status, status)
                views.setTextViewText(R.id.widget_number, if (isDoneForToday) "На сегодня" else current?.let { "${it.number} урок" } ?: "На сегодня")
                views.setTextViewText(R.id.widget_subject, current?.name ?: "Уроков больше нет")
                views.setTextViewText(R.id.widget_room, current?.room?.let { "каб. $it" } ?: "")
                views.setViewVisibility(R.id.widget_room, if (current?.room == null) View.GONE else View.VISIBLE)
                views.setTextViewText(R.id.widget_dayline, current?.let { (if (active) "До конца " else "До урока ") + countdown + " · $dayName ${it.start}" } ?: "Можно отдыхать")
                views.setTextViewText(R.id.widget_group, "Подгруппа $group")
                views.setTextViewText(R.id.widget_later_title, "ПОТОМ")

                val rowIds = (1..7).mapNotNull { index ->
                    val timeId = context.resources.getIdentifier("widget_next${index}_time", "id", context.packageName)
                    val nameId = context.resources.getIdentifier("widget_next${index}_name", "id", context.packageName)
                    val roomId = context.resources.getIdentifier("widget_next${index}_room", "id", context.packageName)
                    val containerId = context.resources.getIdentifier("widget_next_row${index}", "id", context.packageName)
                    if (timeId == 0 || nameId == 0 || roomId == 0 || containerId == 0) {
                        null
                    } else {
                        listOf(timeId, nameId, roomId, containerId)
                    }
                }
                rowIds.forEachIndexed { index, row ->
                    val lesson = upcoming.getOrNull(index)
                    val visible = lesson != null && index < widgetLessonCount
                    views.setViewVisibility(row[3], if (visible) View.VISIBLE else View.GONE)
                    if (lesson != null && visible) {
                        views.setViewVisibility(row[0], View.VISIBLE)
                        views.setViewVisibility(row[1], View.VISIBLE)
                        views.setViewVisibility(row[2], if (lesson.room == null) View.GONE else View.VISIBLE)
                        views.setTextViewText(row[0], lesson.start.toString())
                        views.setTextViewText(row[1], lesson.name)
                        if (lesson.room != null) views.setTextViewText(row[2], lesson.room)
                    }
                }

                views.setTextColor(R.id.widget_status, accent)
                views.setTextColor(R.id.widget_subject, Color.WHITE)
                views.setTextColor(R.id.widget_room, accent)
                views.setTextColor(R.id.widget_later_title, accent)
                (1..7).mapNotNull { i ->
                    context.resources.getIdentifier("widget_next${i}_time", "id", context.packageName).takeIf { it != 0 }
                }.forEach { views.setTextColor(it, accent) }
                (1..7).mapNotNull { i ->
                    context.resources.getIdentifier("widget_next${i}_room", "id", context.packageName).takeIf { it != 0 }
                }.forEach { views.setTextColor(it, accent) }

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

data class Lesson(
    val number: Int,
    val name: String,
    val room: String?,
    val start: LocalTime,
    val end: LocalTime
)

data class LessonSlot(
    val number: Int,
    val name: String,
    val room: String?,
    val start: LocalTime,
    val end: LocalTime,
    val subgroupNames: Map<Int, Pair<String, String?>> = emptyMap()
) {
    fun forGroup(group: Int): Lesson {
        val selected = subgroupNames[group]
        return Lesson(number, selected?.first ?: name, selected?.second ?: room, start, end)
    }
}

object ScheduleData {
    private fun t(value: String) = LocalTime.parse(value)
    private fun l(n: Int, name: String, room: String?, s: String, e: String) =
        LessonSlot(n, name, room, t(s), t(e))
    private fun split(n: Int, name: String, room1: String?, room2: String?, s: String, e: String) =
        LessonSlot(n, name, room2, t(s), t(e), mapOf(1 to (name to room1), 2 to (name to room2)))

    val week = mapOf(
        DayOfWeek.MONDAY to listOf(
            l(1, "Разговоры о важном", "407", "14:00", "14:30"),
            l(2, "Русский язык", "304", "14:40", "15:15"),
            l(3, "Математика", "407", "15:25", "16:00"),
            l(4, "Химия", "202", "16:10", "16:45"),
            l(5, "Труд", "301", "16:55", "17:30"),
            l(6, "Литература", "304", "17:35", "18:10"),
            l(7, "ОБЗР", "201", "18:15", "18:50")
        ),
        DayOfWeek.TUESDAY to listOf(
            l(1, "Математика", "407", "13:30", "14:10"),
            l(2, "История", "302", "14:20", "15:00"),
            l(3, "Физкультура", null, "15:10", "15:50"),
            l(4, "ПрРус", null, "16:05", "16:45"),
            split(5, "Английский язык", "306", "407", "16:55", "17:35"),
            l(6, "Русский язык", "304", "17:40", "18:15"),
            l(7, "География", null, "18:20", "18:55")
        ),
        DayOfWeek.WEDNESDAY to listOf(
            split(1, "Английский язык", "306", "407", "13:30", "14:10"),
            l(2, "Математика", "407", "14:20", "15:00"),
            split(3, "Информатика", "212", "212", "15:10", "15:50"),
            l(4, "История", "302", "16:05", "16:45"),
            l(5, "Биология", "203", "16:55", "17:35"),
            l(6, "Физика", "204", "17:40", "18:15"),
            l(7, "Физкультура", null, "18:20", "18:55")
        ),
        DayOfWeek.THURSDAY to listOf(
            l(1, "Математика", "407", "13:30", "14:10"),
            l(2, "Литература", "304", "14:20", "15:00"),
            l(3, "Математика", "407", "15:10", "15:50"),
            l(4, "Русский язык", "304", "16:05", "16:45"),
            l(5, "География", null, "16:55", "17:35"),
            l(6, "Музыка", "401", "17:40", "18:15")
        ),
        DayOfWeek.FRIDAY to listOf(
            l(1, "Математика", "407", "13:30", "14:10"),
            split(2, "Английский язык", "306", "407", "14:20", "15:00"),
            l(3, "Физика", "204", "15:10", "15:50"),
            l(4, "Физкультура", null, "16:05", "16:45"),
            l(5, "Биология", "203", "16:55", "17:35"),
            l(6, "Химия", "202", "17:40", "18:15"),
            l(7, "История", "302", "18:20", "18:55")
        )
    )
}
