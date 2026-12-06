package ru.sanya.raspisanie

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.os.SystemClock
import android.widget.RemoteViews
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import org.json.JSONArray
import org.json.JSONObject

class ScheduleWidget : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_REFRESH_WIDGET) {
            refresh(context)
            return
        }
        super.onReceive(context, intent)
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        updateWidgets(context, manager, ids)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        updateWidgets(context, manager, intArrayOf(appWidgetId))
    }

    companion object {
        private const val ACTION_REFRESH_WIDGET = "ru.sanya.raspisanie.action.REFRESH_WIDGET"

        private fun scheduleRefreshAt(context: Context, appWidgetId: Int, secondsUntilBoundary: Long) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, ScheduleWidget::class.java).setAction(ACTION_REFRESH_WIDGET)
            val pending = PendingIntent.getBroadcast(
                context, appWidgetId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pending)
            if (secondsUntilBoundary <= 0L) return
            val triggerAt = SystemClock.elapsedRealtime() + secondsUntilBoundary * 1000L + 1500L
            alarmManager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pending)
        }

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
            val todayLessons = ScheduleData.lessonsFor(schedule, today).map { it.forGroup(group) }
            val todayIndex = todayLessons.indexOfFirst { now < it.end }
            val isDoneForToday = todayIndex < 0
            val nextDate = if (!isDoneForToday) today else {
                (1L..31L).map { today.plusDays(it) }.firstOrNull { date ->
                    ScheduleData.lessonsFor(schedule, date).isNotEmpty()
                } ?: today
            }
            val lessons = if (nextDate == today) todayLessons
                else ScheduleData.lessonsFor(schedule, nextDate).map { it.forGroup(group) }
            val nextIndex = if (nextDate == today) todayIndex else 0
            val current = if (isDoneForToday) null else lessons.getOrNull(nextIndex)
            val active = current != null && nextDate == today && now >= current.start
            val target = current?.let { if (active) it.end else it.start }
            val secondsLeft = target?.let {
                java.time.Duration.between(java.time.LocalDateTime.now(), java.time.LocalDateTime.of(nextDate, it)).seconds.coerceAtLeast(0)
            } ?: 0L
            val nextBoundarySeconds = when {
                target != null -> secondsLeft
                isDoneForToday && lessons.isNotEmpty() -> java.time.Duration.between(
                    java.time.LocalDateTime.now(),
                    java.time.LocalDateTime.of(nextDate, lessons.first().start)
                ).seconds.coerceAtLeast(0)
                else -> 0L
            }
            val theme = prefs.getString("theme", "ios") ?: "ios"
            val custom = try { org.json.JSONObject(prefs.getString("custom_theme_json", null) ?: "") } catch (_: Exception) { null }
            fun customColor(key: String, fallback: Int): Int = try {
                val value = custom?.optString(key, "") ?: ""
                if (value.matches(Regex("#[0-9a-fA-F]{6}"))) Color.parseColor(value) else fallback
            } catch (_: Exception) { fallback }
            val customBg = customColor("bg", Color.rgb(8, 9, 13))
            val customSurface = customColor("surface", Color.rgb(23, 25, 31))
            val customSurface2 = customColor("surface2", Color.rgb(32, 36, 45))
            val customText = customColor("text", Color.WHITE)
            val customMuted = customColor("muted", Color.LTGRAY)
            val accent = if (custom != null) customColor("accent", Color.rgb(135, 190, 255)) else when (theme) {
                "pink" -> Color.rgb(255, 177, 204)
                "light" -> Color.rgb(157, 75, 111)
                "ocean" -> Color.rgb(128, 216, 232)
                else -> Color.rgb(135, 190, 255)
            }
            val accentSoft = if (custom != null) customSurface2 else when (theme) {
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
            ids.forEach { id ->
                val options = manager.getAppWidgetOptions(id)
                val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
                val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
                val (layoutId, rowCapacity) = when {
                    minWidth < 220 || minHeight < 90 -> R.layout.widget_schedule_small to 0
                    minWidth < 340 || minHeight < 165 -> R.layout.widget_schedule_medium to 3
                    else -> R.layout.widget_schedule to 7
                }
                val views = RemoteViews(context.packageName, layoutId)
                val visibleLessonCount = minOf(widgetLessonCount, rowCapacity)
                val upcoming = if (isDoneForToday) lessons.take(visibleLessonCount)
                    else lessons.drop(nextIndex + 1).take(visibleLessonCount)
                views.setTextViewText(R.id.widget_status, status)
                views.setTextViewText(R.id.widget_number, if (isDoneForToday) "На сегодня" else current?.let { "${it.number} урок" } ?: "На сегодня")
                views.setTextViewText(R.id.widget_subject, current?.name ?: "Уроков больше нет")
                views.setTextViewText(R.id.widget_room, current?.room?.let { "каб. $it" } ?: "")
                views.setViewVisibility(R.id.widget_room, if (current?.room == null) View.GONE else View.VISIBLE)
                views.setTextViewText(
                    R.id.widget_dayline,
                    current?.let { (if (active) "До конца урока" else "До урока") + " · $dayName " + (if (active) it.end else it.start) } ?: "Можно отдыхать"
                )
                val countdownId = context.resources.getIdentifier("widget_countdown", "id", context.packageName)
                if (countdownId != 0) {
                    if (target != null && secondsLeft > 0L) {
                        views.setViewVisibility(countdownId, View.VISIBLE)
                        views.setChronometer(countdownId, SystemClock.elapsedRealtime() + secondsLeft * 1000L, "%s", true)
                        views.setChronometerCountDown(countdownId, true)
                    } else {
                        views.setViewVisibility(countdownId, View.GONE)
                    }
                }
                views.setTextViewText(R.id.widget_group, "${schedule.profileName} · группа $group")
                val laterTitleId = context.resources.getIdentifier("widget_later_title", "id", context.packageName)
                if (laterTitleId != 0) views.setTextViewText(laterTitleId, "ПОТОМ")

                val rowIds = (1..rowCapacity).mapNotNull { index ->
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

                views.setInt(R.id.widget_root, "setBackgroundColor", customBg)
                val cardId = context.resources.getIdentifier("widget_card", "id", context.packageName)
                if (cardId != 0) views.setInt(cardId, "setBackgroundColor", customSurface)
                val laterPanelId = context.resources.getIdentifier("widget_later_panel", "id", context.packageName)
                if (laterPanelId != 0) views.setInt(laterPanelId, "setBackgroundColor", customBg)
                (1..7).mapNotNull { i -> context.resources.getIdentifier("widget_next_row$i", "id", context.packageName).takeIf { it != 0 } }
                    .forEach { views.setInt(it, "setBackgroundColor", customSurface2) }
                views.setTextColor(R.id.widget_status, accent)
                views.setTextColor(R.id.widget_number, customMuted)
                views.setTextColor(R.id.widget_subject, customText)
                views.setTextColor(R.id.widget_dayline, customMuted)
                views.setTextColor(R.id.widget_group, customMuted)
                views.setTextColor(R.id.widget_room, accent)
                if (laterTitleId != 0) views.setTextColor(laterTitleId, accent)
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
                scheduleRefreshAt(context, id, nextBoundarySeconds)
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

data class ScheduleException(
    val noSchool: Boolean,
    val lessons: List<LessonSlot> = emptyList()
)

data class ScheduleState(
    val activeProfileId: String,
    val profileName: String,
    val shift: String,
    val weekMode: String,
    val anchorDate: LocalDate,
    val weekA: Map<DayOfWeek, List<LessonSlot>>,
    val weekB: Map<DayOfWeek, List<LessonSlot>>,
    val exceptions: Map<LocalDate, ScheduleException>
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
        val current = raw(context)
        val errors = validateJson(current)
        if (errors.isEmpty()) return parse(current)
        val fallback = context.assets.open("schedule.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val fallbackErrors = validateJson(fallback)
        check(fallbackErrors.isEmpty()) { "Bundled schedule is invalid: ${fallbackErrors.joinToString()}" }
        return parse(fallback)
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
                if (mode == "alternate" && parseDate(profile.optString("anchorDate", "")) == null) {
                    errors += "В профиле $name укажи дату начала чередования недель."
                }
                listOf("A", "B").forEach { weekKey ->
                    val week = weeks.optJSONObject(weekKey) ?: return@forEach
                    dayNames.forEach { dayKey ->
                        validateLessonArray(name, "$dayKey (неделя $weekKey)", week.optJSONArray(dayKey) ?: JSONArray(), errors)
                    }
                }
                val exceptions = profile.optJSONArray("exceptions") ?: JSONArray()
                val exceptionDates = mutableSetOf<LocalDate>()
                for (i in 0 until exceptions.length()) {
                    val exception = exceptions.optJSONObject(i)
                    if (exception == null) {
                        errors += "$name: исключение №${i + 1} имеет неверный формат."
                        continue
                    }
                    val date = parseDate(exception.optString("date", ""))
                    if (date == null) {
                        errors += "$name: исключение №${i + 1} имеет неверную дату."
                        continue
                    }
                    if (!exceptionDates.add(date)) errors += "$name: дата $date добавлена в исключения дважды."
                    when (exception.optString("type", "")) {
                        "no-school" -> Unit
                        "override" -> validateLessonArray(name, "особое расписание $date", exception.optJSONArray("lessons") ?: JSONArray(), errors)
                        else -> errors += "$name: неизвестный тип исключения для даты $date."
                    }
                }
            }
            if (!activeFound) errors += "Активный профиль не найден."
        } catch (e: Exception) {
            errors += "Не удалось прочитать JSON расписания: ${e.message ?: "ошибка формата"}."
        }
        return errors.distinct()
    }

    private fun validateLessonArray(profileName: String, dayLabel: String, lessons: JSONArray, errors: MutableList<String>) {
        if (lessons.length() > 7) errors += "$profileName: в $dayLabel больше 7 уроков."
        var previousEnd: LocalTime? = null
        for (i in 0 until lessons.length()) {
            val lesson = lessons.optJSONObject(i)
            if (lesson == null) {
                errors += "$profileName: урок ${i + 1} в $dayLabel имеет неверный формат."
                continue
            }
            val name = lesson.optString("name", "").trim()
            if (name.isEmpty()) errors += "$profileName: пустое название урока ${i + 1} в $dayLabel."
            val start = parseTime(lesson.optString("start", ""))
            val end = parseTime(lesson.optString("end", ""))
            if (start == null || end == null) {
                errors += "$profileName: неверное время урока ${i + 1} в $dayLabel. Используй ЧЧ:ММ."
                continue
            }
            if (!start.isBefore(end)) errors += "$profileName: начало урока ${i + 1} в $dayLabel должно быть раньше окончания."
            if (previousEnd != null && start.isBefore(previousEnd)) {
                errors += "$profileName: уроки пересекаются в $dayLabel около урока ${i + 1}."
            }
            previousEnd = end
            val groups = lesson.optJSONObject("groups")
            if (groups != null) {
                for (group in 1..2) {
                    val variant = groups.optJSONObject(group.toString())
                    if (variant == null || variant.optString("name", "").trim().isEmpty()) {
                        errors += "$profileName: у урока ${i + 1} в $dayLabel не настроена подгруппа $group."
                    }
                }
            }
        }
    }

    private fun parseTime(value: String): LocalTime? =
        try { LocalTime.parse(value) } catch (_: Exception) { null }

    private fun parseDate(value: String): LocalDate? =
        try { LocalDate.parse(value) } catch (_: Exception) { null }

    private fun parseLessons(jsonLessons: JSONArray?): List<LessonSlot> {
        if (jsonLessons == null) return emptyList()
        val result = mutableListOf<LessonSlot>()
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
            result += LessonSlot(
                id = item.optString("id", "lesson-${i + 1}"),
                number = i + 1,
                name = item.optString("name"),
                room = item.optString("room").takeIf { it.isNotBlank() },
                start = LocalTime.parse(item.getString("start")),
                end = LocalTime.parse(item.getString("end")),
                subgroupNames = groups
            )
        }
        return result
    }

    private fun parseWeek(jsonWeek: JSONObject?): Map<DayOfWeek, List<LessonSlot>> {
        val result = linkedMapOf<DayOfWeek, List<LessonSlot>>()
        dayNames.forEachIndexed { index, key ->
            result[dayEnums[index]] = parseLessons(jsonWeek?.optJSONArray(key))
        }
        return result
    }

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
        val weeks = profile.getJSONObject("weeks")
        val exceptions = linkedMapOf<LocalDate, ScheduleException>()
        val exceptionArray = profile.optJSONArray("exceptions") ?: JSONArray()
        for (i in 0 until exceptionArray.length()) {
            val item = exceptionArray.getJSONObject(i)
            val date = LocalDate.parse(item.getString("date"))
            val noSchool = item.optString("type") == "no-school"
            val lessons = if (noSchool) emptyList() else parseLessons(item.optJSONArray("lessons"))
            exceptions[date] = ScheduleException(noSchool, lessons)
        }
        val anchor = parseDate(profile.optString("anchorDate", "")) ?: LocalDate.of(2026, 9, 1)
        return ScheduleState(
            activeProfileId = profile.optString("id"),
            profileName = profile.optString("name", "Расписание"),
            shift = profile.optString("shift", ""),
            weekMode = profile.optString("weekMode", "same"),
            anchorDate = anchor,
            weekA = parseWeek(weeks.optJSONObject("A")),
            weekB = parseWeek(weeks.optJSONObject("B")),
            exceptions = exceptions
        )
    }

    fun lessonsFor(schedule: ScheduleState, date: LocalDate): List<LessonSlot> {
        val exception = schedule.exceptions[date]
        if (exception != null) return if (exception.noSchool) emptyList() else exception.lessons
        if (date.dayOfWeek !in dayEnums) return emptyList()
        if (schedule.weekMode != "alternate") return schedule.weekA[date.dayOfWeek].orEmpty()
        val anchorMonday = schedule.anchorDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val dateMonday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekOffset = ChronoUnit.WEEKS.between(anchorMonday, dateMonday)
        val isWeekA = Math.floorMod(weekOffset, 2L) == 0L
        val source = if (isWeekA) schedule.weekA else schedule.weekB
        return source[date.dayOfWeek].orEmpty()
    }
}
