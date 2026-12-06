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
import org.json.JSONArray
import org.json.JSONObject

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
            val schedule = ScheduleData.load(context)
            val todayLessons = schedule.week[today.dayOfWeek].orEmpty().map { it.forGroup(group) }
            val todayIndex = todayLessons.indexOfFirst { now < it.end }
            val isDoneForToday = todayIndex < 0
            val nextDate = if (!isDoneForToday) today else {
                (1L..7L).map { today.plusDays(it) }.firstOrNull { date ->
                    schedule.week[date.dayOfWeek].orEmpty().isNotEmpty()
                } ?: today
            }
            val lessons = if (nextDate == today) todayLessons
                else schedule.week[nextDate.dayOfWeek].orEmpty().map { it.forGroup(group) }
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
                views.setTextViewText(R.id.widget_group, "${schedule.profileName} · группа $group")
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
    val id: String,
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

data class ScheduleState(
    val activeProfileId: String,
    val profileName: String,
    val shift: String,
    val week: Map<DayOfWeek, List<LessonSlot>>
)

object ScheduleData {
    private val dayNames = listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY")
    private val dayEnums = listOf(
        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
    )

    fun raw(context: Context): String {
        val saved = context.getSharedPreferences("schedule_settings", Context.MODE_PRIVATE)
            .getString("schedule_json", null)
        if (!saved.isNullOrBlank()) return saved
        return context.assets.open("schedule.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    fun save(context: Context, json: String): String {
        val errors = validateJson(json)
        if (errors.isNotEmpty()) return errors.joinToString("\n")
        context.getSharedPreferences("schedule_settings", Context.MODE_PRIVATE)
            .edit().putString("schedule_json", json).apply()
        ScheduleWidget.refresh(context)
        return ""
    }

    fun load(context: Context): ScheduleState {
        val raw = raw(context)
        val errors = validateJson(raw)
        if (errors.isNotEmpty()) {
            val fallback = context.assets.open("schedule.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val fallbackErrors = validateJson(fallback)
            check(fallbackErrors.isEmpty()) { "Bundled schedule is invalid: ${fallbackErrors.joinToString()}" }
            return parse(fallback)
        }
        return parse(raw)
    }

    fun validateJson(json: String): List<String> {
        val errors = mutableListOf<String>()
        try {
            val root = JSONObject(json)
            if (root.optInt("schemaVersion", -1) != 1) errors += "Неподдерживаемая версия формата расписания."
            val profiles = root.optJSONArray("profiles")
            if (profiles == null || profiles.length() == 0) {
                errors += "Добавь хотя бы один профиль расписания."
                return errors
            }
            val ids = mutableSetOf<String>()
            var activeFound = false
            val activeId = root.optString("activeProfileId", "")
            for (p in 0 until profiles.length()) {
                val profile = profiles.optJSONObject(p)
                if (profile == null) {
                    errors += "Профиль №${p + 1} имеет неверный формат."
                    continue
                }
                val id = profile.optString("id", "").trim()
                val name = profile.optString("name", "").trim()
                if (id.isEmpty()) errors += "У профиля №${p + 1} отсутствует ID."
                if (!ids.add(id)) errors += "Повторяется ID профиля: $id."
                if (name.isEmpty()) errors += "У профиля №${p + 1} не указано название."
                if (id == activeId) activeFound = true
                val weeks = profile.optJSONObject("weeks")
                if (weeks == null || weeks.optJSONObject("A") == null) {
                    errors += "В профиле $name отсутствует расписание недели A."
                    continue
                }
                val mode = profile.optString("weekMode", "same")
                if (mode !in setOf("same", "alternate")) errors += "В профиле $name неизвестный режим недель."
                if (mode == "alternate" && weeks.optJSONObject("B") == null) {
                    errors += "В профиле $name включены чередующиеся недели, но неделя B не заполнена."
                }
                listOf("A", "B").forEach { weekKey ->
                    val week = weeks.optJSONObject(weekKey) ?: return@forEach
                    dayNames.forEachIndexed { dayIndex, dayKey ->
                        val lessons = week.optJSONArray(dayKey) ?: JSONArray()
                        if (lessons.length() > 7) errors += "$name: в $dayKey больше 7 уроков (неделя $weekKey)."
                        var previousEnd: LocalTime? = null
                        for (i in 0 until lessons.length()) {
                            val lesson = lessons.optJSONObject(i)
                            if (lesson == null) {
                                errors += "$name: урок ${i + 1} в $dayKey имеет неверный формат."
                                continue
                            }
                            val lessonName = lesson.optString("name", "").trim()
                            if (lessonName.isEmpty()) errors += "$name: пустое название урока ${i + 1} в $dayKey."
                            val start = parseTime(lesson.optString("start", ""))
                            val end = parseTime(lesson.optString("end", ""))
                            if (start == null || end == null) {
                                errors += "$name: неверное время урока ${i + 1} в $dayKey. Используй ЧЧ:ММ."
                                continue
                            }
                            if (!start.isBefore(end)) errors += "$name: начало урока ${i + 1} должно быть раньше окончания."
                            if (previousEnd != null && start.isBefore(previousEnd)) {
                                errors += "$name: уроки пересекаются в $dayKey около урока ${i + 1}."
                            }
                            previousEnd = end
                            val groups = lesson.optJSONObject("groups")
                            if (groups != null) {
                                for (group in 1..2) {
                                    val variant = groups.optJSONObject(group.toString())
                                    if (variant == null || variant.optString("name", "").trim().isEmpty()) {
                                        errors += "$name: у урока ${i + 1} в $dayKey не настроена подгруппа $group."
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (!activeFound) errors += "Активный профиль не найден."
        } catch (e: Exception) {
            errors += "Не удалось прочитать JSON расписания: ${e.message ?: "ошибка формата"}."
        }
        return errors.distinct()
    }

    private fun parseTime(value: String): LocalTime? =
        try { LocalTime.parse(value) } catch (_: Exception) { null }

    private fun parse(json: String): ScheduleState {
        val root = JSONObject(json)
        val profiles = root.getJSONArray("profiles")
        val activeId = root.optString("activeProfileId")
        var profile = profiles.getJSONObject(0)
        for (i in 0 until profiles.length()) {
            val candidate = profiles.getJSONObject(i)
            if (candidate.optString("id") == activeId) {
                profile = candidate
                break
            }
        }
        val weekA = profile.getJSONObject("weeks").getJSONObject("A")
        val result = linkedMapOf<DayOfWeek, List<LessonSlot>>()
        dayNames.forEachIndexed { dayIndex, dayName ->
            val jsonLessons = weekA.optJSONArray(dayName) ?: JSONArray()
            val dayLessons = mutableListOf<LessonSlot>()
            for (i in 0 until jsonLessons.length()) {
                val item = jsonLessons.getJSONObject(i)
                val groupObject = item.optJSONObject("groups")
                val groups = mutableMapOf<Int, Pair<String, String?>>()
                if (groupObject != null) {
                    for (group in 1..2) {
                        val variant = groupObject.optJSONObject(group.toString())
                        if (variant != null) {
                            groups[group] = variant.optString("name") to variant.optString("room").takeIf { it.isNotBlank() }
                        }
                    }
                }
                dayLessons += LessonSlot(
                    id = item.optString("id", "${dayName.lowercase()}-${i + 1}"),
                    number = i + 1,
                    name = item.optString("name"),
                    room = item.optString("room").takeIf { it.isNotBlank() },
                    start = LocalTime.parse(item.getString("start")),
                    end = LocalTime.parse(item.getString("end")),
                    subgroupNames = groups
                )
            }
            result[dayEnums[dayIndex]] = dayLessons
        }
        return ScheduleState(
            activeProfileId = profile.optString("id"),
            profileName = profile.optString("name", "Расписание"),
            shift = profile.optString("shift", ""),
            week = result
        )
    }
}
