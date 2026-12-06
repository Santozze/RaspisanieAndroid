package ru.sanya.raspisanie.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val APP_BRAND = "Расписание"
private val Night = Color(0xFF080B12)
private val Day = Color(0xFFF2F5FA)
private val Panel = Color(0xFF121925)
private val Raised = Color(0xFF1A2636)
private val Blue = Color(0xFF83B9FF)
private val Mint = Color(0xFF83D7C2)
private val Violet = Color(0xFFB7A0FF)
private val WhiteText = Color(0xFFF4F7FC)
private val MutedText = Color(0xFF8F9BAD)

@Composable
fun App() {
    var page by remember { mutableStateOf("home") }
    var light by remember { mutableStateOf(false) }
    var accentIndex by remember { mutableStateOf(0) }
    var className by remember { mutableStateOf("8Д") }
    var profileName by remember { mutableStateOf("Мой профиль") }
    var week by remember { mutableStateOf("A") }
    var showNext by remember { mutableStateOf(true) }
    var showTimer by remember { mutableStateOf(true) }
    var compact by remember { mutableStateOf(false) }
    var widgetSize by remember { mutableStateOf("Средний") }
    var newSubject by remember { mutableStateOf("") }
    var backup by remember { mutableStateOf("") }
    var backupStatus by remember { mutableStateOf("") }
    val subjects = remember { mutableStateListOf("Математика", "История", "Английский язык", "Физика") }
    val clipboard = LocalClipboardManager.current
    val accent = listOf(Blue, Mint, Violet)[accentIndex]
    val bg = if (light) Day else Night
    val panel = if (light) Color.White else Panel
    val raised = if (light) Color(0xFFE7EEF7) else Raised
    val fg = if (light) Color(0xFF172033) else WhiteText
    val muted = if (light) Color(0xFF667085) else MutedText
    val scheme = if (light) lightColorScheme(primary = accent, background = bg, surface = panel, onBackground = fg, onSurface = fg)
                 else darkColorScheme(primary = accent, background = bg, surface = panel, onBackground = fg, onSurface = fg)

    MaterialTheme(colorScheme = scheme) {
        Surface(Modifier.fillMaxSize(), color = bg) {
            Column(
                Modifier.fillMaxSize()
                    .background(Brush.verticalGradient(listOf(if (light) Color(0xFFE7EEF7) else Color(0xFF101A29), bg)))
                    .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
                    .padding(top = 22.dp, bottom = 28.dp)
            ) {
                TopBar(className, accent, panel, fg, muted) { page = "menu" }
                Spacer(Modifier.height(25.dp))
                when (page) {
                    "home" -> HomePage(subjects, accent, panel, raised, fg, muted, showNext, showTimer)
                    "menu" -> MenuPage(profileName, className, accent, panel, fg, muted,
                        { profileName = it }, { page = "appearance" }, { page = "schedule" },
                        { page = "widgets" }, { page = "backup" }, { page = "home" })
                    "appearance" -> AppearancePage(light, accentIndex, accent, panel, fg, muted,
                        { light = it }, { accentIndex = it }, { page = "menu" })
                    "schedule" -> SchedulePage(className, week, subjects, newSubject, accent, panel, fg, muted,
                        { className = it }, { week = it }, { newSubject = it },
                        { if (newSubject.isNotBlank()) { subjects.add(newSubject.trim()); newSubject = "" } },
                        { if (it in subjects.indices) subjects.removeAt(it) }, { page = "menu" })
                    "widgets" -> WidgetsPage(showNext, showTimer, compact, widgetSize, accent, panel, fg, muted,
                        { showNext = it }, { showTimer = it }, { compact = it }, { widgetSize = it }, { page = "menu" })
                    "backup" -> BackupPage(className, week, subjects, backup, backupStatus, accent, panel, fg, muted,
                        { backup = it },
                        {
                            val items = subjects.joinToString(",") { "\"" + it.replace("\"", "\\\"") + "\"" }
                            val json = "{\"class\":\"" + className + "\",\"week\":\"" + week + "\",\"subjects\":[" + items + "]}"
                            backup = json
                            clipboard.setText(AnnotatedString(json))
                            backupStatus = "JSON сформирован и скопирован"
                        },
                        {
                            val match = Regex("\"subjects\"\\s*:\\s*\\[([^]]*)]").find(backup)
                            if (match == null) backupStatus = "Не найден массив subjects в JSON"
                            else {
                                val imported = Regex("\"([^\"]*)\"").findAll(match.groupValues[1]).map { it.groupValues[1] }.toList()
                                if (imported.isEmpty()) backupStatus = "Список предметов пуст"
                                else {
                                    subjects.clear()
                                    subjects.addAll(imported)
                                    Regex("\"class\"\\s*:\\s*\"([^\"]+)\"").find(backup)?.let { className = it.groupValues[1] }
                                    Regex("\"week\"\\s*:\\s*\"([AB])\"").find(backup)?.let { week = it.groupValues[1] }
                                    backupStatus = "Импортировано предметов: " + imported.size
                                }
                            }
                        }, { page = "menu" })
                    else -> HomePage(subjects, accent, panel, raised, fg, muted, showNext, showTimer)
                }
                Spacer(Modifier.height(24.dp))
                Text("ПРЕДПРОСМОТР 3.0 · НАСТРОЙКИ ДЕМО", color = muted, fontSize = 9.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun TopBar(className: String, accent: Color, panel: Color, fg: Color, muted: Color, onAvatar: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Raised), contentAlignment = Alignment.Center) {
                Text("▦", color = accent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(11.dp))
            Column {
                Text(APP_BRAND, color = fg, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text("ТВОЙ УЧЕБНЫЙ РИТМ", color = muted, fontSize = 8.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold)
            }
        }
        Row(Modifier.clip(RoundedCornerShape(17.dp)).background(panel).border(1.dp, accent.copy(alpha = .35f), RoundedCornerShape(17.dp))
            .clickable(onClick = onAvatar).padding(7.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(12.dp)).background(accent), contentAlignment = Alignment.Center) {
                Text(className.take(3), color = Night, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(className, color = fg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Меню", color = muted, fontSize = 9.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text("›", color = accent, fontSize = 22.sp)
        }
    }
}

@Composable
private fun HomePage(subjects: List<String>, accent: Color, panel: Color, raised: Color, fg: Color, muted: Color, showNext: Boolean, showTimer: Boolean) {
    Column {
        Text("ТВОЙ ДЕНЬ", color = accent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        Text("Добрый день", color = fg, fontSize = 32.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 7.dp))
        Text("Вот что у тебя сегодня по расписанию", color = muted, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
        if (showNext) {
            Spacer(Modifier.height(22.dp))
            Surface(Modifier.fillMaxWidth(), color = raised, shape = RoundedCornerShape(25.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .35f))) {
                Column(Modifier.padding(21.dp)) {
                    Text("СЛЕДУЮЩИЙ УРОК", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(subjects.firstOrNull() ?: "Нет уроков", color = fg, fontSize = 27.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 16.dp))
                    Text("Кабинет 407 · 14:20 — 15:00", color = muted, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                    if (showTimer) Text("ДО НАЧАЛА · 00:24:18", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
                }
            }
        }
        Text("Расписание на сегодня", color = fg, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 25.dp, bottom = 13.dp))
        subjects.forEachIndexed { index, subject ->
            LessonRow(listOf("14:20", "15:10", "16:05", "16:55").getOrElse(index) { "17:40" }, subject,
                listOf("407", "302", "306", "204").getOrElse(index) { "—" }, index == 0, panel, raised, fg, accent)
        }
    }
}

@Composable
private fun MenuPage(name: String, className: String, accent: Color, panel: Color, fg: Color, muted: Color,
    onName: (String) -> Unit, appearance: () -> Unit, schedule: () -> Unit, widgets: () -> Unit, backup: () -> Unit, home: () -> Unit) {
    Column {
        Text("МЕНЮ ПРОФИЛЯ", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
        Text("Настройки", color = fg, fontSize = 31.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 7.dp))
        Surface(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 22.dp), color = panel, shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("ПРОФИЛЬ", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(name, onName, Modifier.fillMaxWidth().padding(top = 8.dp), label = { Text("Название профиля") }, singleLine = true)
                Text("Класс: " + className, color = muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
        Text("ОСНОВНЫЕ РАЗДЕЛЫ", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 10.dp))
        MenuEntry("Оформление", "Тема и цвет интерфейса", "◐", accent, panel, fg, appearance)
        MenuEntry("Расписание", "Класс, неделя и список предметов", "▦", accent, panel, fg, schedule)
        MenuEntry("Виджеты", "Настройка отображения и размера", "▣", accent, panel, fg, widgets)
        MenuEntry("Резервная копия", "Экспорт и импорт расписания JSON", "⇧", accent, panel, fg, backup)
        TextButton(onClick = home, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) { Text("← Вернуться к расписанию") }
    }
}

@Composable
private fun MenuEntry(title: String, subtitle: String, symbol: String, accent: Color, panel: Color, fg: Color, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(bottom = 9.dp).clip(RoundedCornerShape(17.dp)).background(panel)
        .border(1.dp, accent.copy(alpha = .18f), RoundedCornerShape(17.dp)).clickable(onClick = action).padding(15.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(39.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = .15f)), contentAlignment = Alignment.Center) {
            Text(symbol, color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = fg, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = MutedText, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
        }
        Text("›", color = accent, fontSize = 24.sp)
    }
}

@Composable
private fun Header(title: String, accent: Color, fg: Color, back: () -> Unit) {
    TextButton(onClick = back) { Text("‹ Назад в меню", color = accent) }
    Text(title, color = fg, fontSize = 29.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 6.dp, bottom = 17.dp))
}

@Composable
private fun AppearancePage(light: Boolean, selectedAccent: Int, accent: Color, panel: Color, fg: Color, muted: Color,
    onLight: (Boolean) -> Unit, onAccent: (Int) -> Unit, back: () -> Unit) {
    Column {
        Header("Оформление", accent, fg, back)
        SettingCard(panel, "Тема интерфейса", "Изменение применяется сразу", fg, muted) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (light) "Светлая тема" else "Тёмная тема", color = fg, modifier = Modifier.weight(1f))
                Switch(light, onLight)
            }
        }
        SettingCard(panel, "Акцентный цвет", "Выбери цвет элементов", fg, muted) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                listOf(Blue, Mint, Violet).forEachIndexed { index, color ->
                    Box(Modifier.size(44.dp).clip(CircleShape).background(color)
                        .border(if (index == selectedAccent) 3.dp else 0.dp, fg, CircleShape).clickable { onAccent(index) })
                }
            }
        }
    }
}

@Composable
private fun SchedulePage(className: String, week: String, subjects: List<String>, draft: String, accent: Color, panel: Color, fg: Color, muted: Color,
    onClass: (String) -> Unit, onWeek: (String) -> Unit, onDraft: (String) -> Unit, add: () -> Unit, remove: (Int) -> Unit, back: () -> Unit) {
    Column {
        Header("Расписание", accent, fg, back)
        SettingCard(panel, "Учебный класс", "Отображается рядом с аватаркой", fg, muted) {
            OutlinedTextField(className, onClass, Modifier.fillMaxWidth(), label = { Text("Класс") }, singleLine = true)
        }
        SettingCard(panel, "Учебная неделя", "Выбери активную неделю", fg, muted) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Choice("Неделя A", week == "A", accent) { onWeek("A") }
                Choice("Неделя B", week == "B", accent) { onWeek("B") }
            }
        }
        SettingCard(panel, "Предметы", "Добавляй и удаляй уроки из демо-списка", fg, muted) {
            subjects.forEachIndexed { index, subject ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text((index + 1).toString() + ". " + subject, color = fg, modifier = Modifier.weight(1f))
                    TextButton(onClick = { remove(index) }) { Text("Удалить", color = Color(0xFFE58B8B)) }
                }
            }
            OutlinedTextField(draft, onDraft, Modifier.fillMaxWidth(), label = { Text("Новый предмет") }, singleLine = true)
            Button(onClick = add, enabled = draft.isNotBlank(), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Добавить предмет") }
        }
    }
}

@Composable
private fun WidgetsPage(next: Boolean, timer: Boolean, compact: Boolean, size: String, accent: Color, panel: Color, fg: Color, muted: Color,
    onNext: (Boolean) -> Unit, onTimer: (Boolean) -> Unit, onCompact: (Boolean) -> Unit, onSize: (String) -> Unit, back: () -> Unit) {
    Column {
        Header("Виджеты", accent, fg, back)
        SettingCard(panel, "Содержимое", "Выбери, что показывать в виджете", fg, muted) {
            SwitchLine("Следующий урок", next, onNext, fg)
            SwitchLine("Обратный отсчёт", timer, onTimer, fg)
            SwitchLine("Компактный вид", compact, onCompact, fg)
        }
        SettingCard(panel, "Размер", "Предпросмотр конфигурации", fg, muted) {
            listOf("Маленький", "Средний", "Большой").forEach { Choice(it, size == it, accent) { onSize(it) } }
            Text("ВИДЖЕТ · " + size, color = accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
            if (next) Text("Следующий урок: Математика", color = fg, modifier = Modifier.padding(top = 7.dp))
            if (timer) Text("До начала: 00:24:18", color = muted, fontSize = 11.sp)
            if (compact) Text("Компактный режим", color = muted, fontSize = 10.sp)
        }
        Text("Пока параметры управляют предпросмотром. Подключение к системному Android-виджету будет отдельным этапом.", color = muted, fontSize = 11.sp)
    }
}

@Composable
private fun BackupPage(className: String, week: String, subjects: List<String>, backup: String, status: String, accent: Color, panel: Color, fg: Color, muted: Color,
    onText: (String) -> Unit, export: () -> Unit, import: () -> Unit, back: () -> Unit) {
    Column {
        Header("Резервная копия", accent, fg, back)
        SettingCard(panel, "Экспорт", "Сформировать JSON и скопировать в буфер обмена", fg, muted) {
            Button(onClick = export, modifier = Modifier.fillMaxWidth()) { Text("Сформировать и скопировать JSON") }
        }
        SettingCard(panel, "Импорт", "Вставь JSON и восстанови список предметов, класс и неделю", fg, muted) {
            OutlinedTextField(backup, onText, Modifier.fillMaxWidth().height(170.dp), label = { Text("JSON резервной копии") })
            Button(onClick = import, enabled = backup.isNotBlank(), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Импортировать") }
        }
        if (status.isNotBlank()) Text(status, color = accent, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
        Text("Сейчас в копии: класс " + className + ", неделя " + week + ", предметов " + subjects.size + ".", color = muted, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
private fun SettingCard(panel: Color, title: String, subtitle: String, fg: Color, muted: Color, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(19.dp)).background(panel).padding(16.dp)) {
        Text(title, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = muted, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
        content()
    }
}

@Composable
private fun SwitchLine(title: String, checked: Boolean, onChange: (Boolean) -> Unit, fg: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = fg, modifier = Modifier.weight(1f))
        Switch(checked, onChange)
    }
}

@Composable
private fun Choice(title: String, selected: Boolean, accent: Color, action: () -> Unit) {
    Button(onClick = action, colors = ButtonDefaults.buttonColors(
        containerColor = if (selected) accent else accent.copy(alpha = .16f),
        contentColor = if (selected) Night else accent
    ), modifier = Modifier.padding(end = 4.dp)) { Text(title, fontSize = 11.sp) }
}

@Composable
private fun LessonRow(time: String, subject: String, room: String, active: Boolean, panel: Color, raised: Color, fg: Color, accent: Color) {
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(17.dp))
        .background(if (active) raised else panel)
        .border(1.dp, accent.copy(alpha = if (active) .35f else .12f), RoundedCornerShape(17.dp))
        .padding(horizontal = 14.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(time, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(14.dp))
        Text(subject, color = fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(room, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}
