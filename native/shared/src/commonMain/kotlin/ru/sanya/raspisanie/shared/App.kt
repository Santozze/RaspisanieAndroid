package ru.sanya.raspisanie.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val APP_BRAND = "Расписание"

private val Night = Color(0xFF080B12)
private val Panel = Color(0xFF121925)
private val PanelRaised = Color(0xFF1A2636)
private val Accent = Color(0xFF83B9FF)
private val TextMain = Color(0xFFF4F7FC)
private val TextMuted = Color(0xFF8F9BAD)

@Composable
fun App() {
    var selectedTab by remember { mutableStateOf(false) }
    val colors = darkColorScheme(
        primary = Accent,
        onPrimary = Color(0xFF07111F),
        secondary = Color(0xFF92D6CB),
        background = Night,
        surface = Panel,
        onBackground = TextMain,
        onSurface = TextMain
    )

    MaterialTheme(colorScheme = colors) {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF101A29), Night, Color(0xFF080A10))
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 22.dp, bottom = 28.dp)
            ) {
                TopBar(onProfileClick = { selectedTab = true })
                Spacer(Modifier.height(30.dp))

                if (selectedTab) {
                    ProfilePreview(onBack = { selectedTab = false })
                } else {
                    HomePreview()
                }

                Spacer(Modifier.height(28.dp))
                BottomNavigation(
                    profileSelected = selectedTab,
                    onHome = { selectedTab = false },
                    onProfile = { selectedTab = true }
                )
                Spacer(Modifier.height(15.dp))
                Text(
                    "ПРЕДПРОСМОТР 3.0 · ДАННЫЕ ДЕМО",
                    color = TextMuted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun TopBar(onProfileClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PanelRaised)
                    .border(1.dp, Color(0xFF31445C), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("▦", color = Accent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(11.dp))
            Column {
                Text(APP_BRAND, color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.Black)
                Text(
                    "ТВОЙ УЧЕБНЫЙ РИТМ",
                    color = TextMuted,
                    fontSize = 8.sp,
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(17.dp))
                .background(Panel)
                .border(1.dp, Color(0xFF2A3A50), RoundedCornerShape(17.dp))
                .clickable(onClick = onProfileClick)
                .padding(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Accent),
                contentAlignment = Alignment.Center
            ) {
                Text("8Д", color = Night, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text("8Д", color = TextMain, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Профиль", color = TextMuted, fontSize = 9.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text("›", color = Accent, fontSize = 22.sp)
        }
    }
}

@Composable
private fun HomePreview() {
    Column {
        Text(
            "ТВОЙ ДЕНЬ",
            color = Accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp
        )
        Text(
            "Добрый день",
            color = TextMain,
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-1).sp,
            modifier = Modifier.padding(top = 7.dp)
        )
        Text(
            "Вот что у тебя сегодня по расписанию",
            color = TextMuted,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 5.dp)
        )
        Spacer(Modifier.height(22.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF263D59), Color(0xFF172435), Color(0xFF111A28))
                    )
                )
                .border(1.dp, Color(0xFF405B7B), RoundedCornerShape(28.dp))
                .padding(22.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LabelPill("СЛЕДУЮЩИЙ УРОК")
                    Text("2-Й УРОК ИЗ 6", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "Математика",
                    color = TextMain,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.8).sp,
                    modifier = Modifier.padding(top = 24.dp)
                )
                Text("Кабинет 407", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text("ДО НАЧАЛА", color = TextMuted, fontSize = 9.sp, letterSpacing = 1.3.sp)
                        Text(
                            "00:24:18",
                            color = TextMain,
                            fontSize = 31.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1.2).sp
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text("14:20 — 15:00", color = TextMuted, fontSize = 11.sp)
                }
                Text(
                    "Демо-таймер · пример расписания",
                    color = Color(0xFF91A9C6),
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 7.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 25.dp, bottom = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Дальше по плану", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text("СЕГОДНЯ", color = Accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        LessonRow("14:20", "Математика", "407", true)
        LessonRow("15:10", "История", "302")
        LessonRow("16:05", "Английский язык", "306")
        LessonRow("16:55", "Физика", "204")
        Text(
            "В тестовой сборке расписание демонстрационное. Подключение пользовательских данных будет отдельным этапом.",
            color = TextMuted,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            modifier = Modifier.padding(top = 16.dp, start = 3.dp, end = 3.dp)
        )
    }
}

@Composable
private fun ProfilePreview(onBack: () -> Unit) {
    Column {
        Text("ЛИЧНОЕ ПРОСТРАНСТВО", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
        Text("Мой профиль", color = TextMain, fontSize = 31.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 7.dp))
        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            color = Panel,
            shape = RoundedCornerShape(25.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2A3A50))
        ) {
            Row(modifier = Modifier.padding(19.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(58.dp).clip(RoundedCornerShape(19.dp)).background(Accent),
                    contentAlignment = Alignment.Center
                ) {
                    Text("8Д", color = Night, fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(13.dp))
                Column {
                    Text("Тестовый профиль", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Класс 8Д · Подгруппа 2", color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
        Text("Настройки", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 26.dp, bottom = 12.dp))
        ProfileSetting("Оформление", "Темы и акцентные цвета")
        ProfileSetting("Расписание", "Профили, уроки и недели A/B")
        ProfileSetting("Виджеты", "Настройка главного экрана")
        ProfileSetting("Резервная копия", "Импорт и экспорт данных")
        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp).clickable(onClick = onBack),
            color = PanelRaised,
            shape = RoundedCornerShape(15.dp)
        ) {
            Text("Вернуться к расписанию", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(15.dp))
        }
        Text("Разделы показаны как визуальный макет и пока не подключены к данным.", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun ProfileSetting(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Panel)
            .border(1.dp, Color(0xFF25364A), RoundedCornerShape(16.dp))
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }
        Text("›", color = Accent, fontSize = 23.sp)
    }
}

@Composable
private fun LessonRow(time: String, subject: String, room: String, highlighted: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(if (highlighted) PanelRaised else Panel)
            .border(1.dp, if (highlighted) Color(0xFF405B7B) else Color(0xFF202C3B), RoundedCornerShape(17.dp))
            .padding(horizontal = 14.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(time, color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(14.dp))
        Text(subject, color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        LabelPill(room)
    }
}

@Composable
private fun LabelPill(text: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0xFF23374F))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text, color = Accent, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.4.sp)
    }
}

@Composable
private fun BottomNavigation(
    profileSelected: Boolean,
    onHome: () -> Unit,
    onProfile: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Panel)
            .border(1.dp, Color(0xFF28394E), RoundedCornerShape(20.dp))
            .padding(5.dp)
    ) {
        BottomNavigationItem("▦", "Расписание", !profileSelected, onHome, Modifier.weight(1f))
        BottomNavigationItem("◉", "Профиль", profileSelected, onProfile, Modifier.weight(1f))
    }
}

@Composable
private fun BottomNavigationItem(
    icon: String,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(if (selected) PanelRaised else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, color = if (selected) Accent else TextMuted, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(title, color = if (selected) TextMain else TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 3.dp))
    }
}
