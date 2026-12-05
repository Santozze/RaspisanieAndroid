<div align="center">

<img src="docs/assets/brand-banner.svg" alt="Звонок 8Д — Bell 8D" width="100%">

# 🔔 Звонок 8Д · Bell 8D

**Расписание всегда под рукой.**  
*Your timetable, always at hand.*

[![Build Android APK](https://github.com/Santozze/RaspisanieAndroid/actions/workflows/build-apk.yml/badge.svg)](https://github.com/Santozze/RaspisanieAndroid/actions/workflows/build-apk.yml)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)
![Platform](https://img.shields.io/badge/Platform-Android-172A45)

</div>

---

## 🇷🇺 Русский

**Звонок 8Д** — компактное Android-приложение с расписанием уроков для 8Д. Оно помогает быстро посмотреть ближайшие занятия и расписание на каждый учебный день.

### ✨ Возможности

- **Ближайшие уроки** — список занятий на сегодня и информация о следующем уроке.
- **Расписание по дням** — просмотр занятий с понедельника по пятницу.
- **Вторая смена** — время уроков отображается вместе с предметами.
- **Подгруппа** — переключатель подгрупп в интерфейсе.
- **Виджет Android** — быстрый просмотр ближайшего урока прямо на главном экране.
- **Тёмный интерфейс** — спокойная тёмно-синяя тема с голубыми акцентами.

### 📱 Предпросмотр

<img src="docs/assets/app-preview.svg" alt="Иллюстрация интерфейса приложения Звонок 8Д" width="720">

<sub>Иллюстрация интерфейса для страницы проекта. Это концептуальный предпросмотр, а не скриншот запущенного приложения.</sub>

### 🎨 Фирменный стиль

| Элемент | Решение |
|---|---|
| Название | **Звонок 8Д** |
| Английское название | **Bell 8D** |
| Слоган | Расписание всегда под рукой |
| Основные цвета | Ночной синий, голубой, белый |
| Символ | Колокольчик с элементами циферблата |

### 🚀 Как получить APK

1. Открой вкладку [Actions](https://github.com/Santozze/RaspisanieAndroid/actions).
2. Выбери последний успешный запуск **Build Android APK**.
3. Внизу страницы найди раздел **Artifacts**.
4. Скачай архив `raspisanie-8d-debug-apk` и распакуй его.
5. Установи APK на Android-устройство.

Если сборка ещё выполняется или завершилась ошибкой, готового APK в Artifacts пока не будет.

### 🛠 Сборка проекта локально

**Требования:**
- Android Studio;
- Android SDK 35;
- JDK 17.

Открой проект в Android Studio и запусти задачу:

```bash
gradle assembleDebug
```

Готовый APK будет создан по пути:

```
app/build/outputs/apk/debug/app-debug.apk
```

### 📂 Структура проекта

```
.
├── app/
│   └── src/main/
│       ├── assets/index.html       # Интерфейс расписания
│       ├── java/.../MainActivity.kt
│       ├── java/.../ScheduleWidget.kt
│       └── res/                    # Ресурсы и Android-виджет
├── docs/assets/                    # Логотип и иллюстрации README
└── .github/workflows/              # Автоматическая сборка APK
```

### ℹ️ Техническая информация

- Package ID: `ru.sanya.raspisanie`
- Минимальная версия: Android 8.0 (API 26)
- Compile SDK / Target SDK: 35
- Java: 17
- Kotlin: 2.0.21
- Android Gradle Plugin: 8.7.3

**Важно:** README и описание проекта доступны на русском и английском. Сам интерфейс приложения на текущем этапе — на русском языке. В проект включены Android-приложение и виджет; отдельные скрипты Scriptable и интеграция с МЭШ не входят в состав приложения.

---

## 🇬🇧 English

**Bell 8D** is a lightweight Android timetable app for class 8D. It makes it easy to check today's lessons and browse the weekly schedule.

### ✨ Features

- **Next lessons** — see the remaining lessons for today and what's coming next.
- **Weekly timetable** — browse the schedule from Monday to Friday.
- **Afternoon shift** — lesson times are displayed alongside each subject.
- **Subgroup switcher** — a subgroup selector is available in the interface.
- **Android home-screen widget** — check the upcoming lesson without opening the app.
- **Dark interface** — a calm midnight-blue theme with light-blue accents.

### 📱 Preview

The preview above is a custom concept illustration created for this repository. It is not a screenshot from a running device.

### 🚀 Download the APK

1. Open [GitHub Actions](https://github.com/Santozze/RaspisanieAndroid/actions).
2. Select the latest successful **Build Android APK** run.
3. Find the **Artifacts** section at the bottom of the run page.
4. Download and extract `raspisanie-8d-debug-apk`.
5. Install the APK on your Android device.

The artifact is available only after a successful build.

### 🛠 Build locally

**Requirements:** Android Studio, Android SDK 35 and JDK 17.

Run:

```bash
gradle assembleDebug
```

The APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

### 📄 Project details

- Application ID: `ru.sanya.raspisanie`
- Minimum Android version: 8.0 (API 26)
- Compile / Target SDK: 35
- Java: 17
- Kotlin: 2.0.21
- Android Gradle Plugin: 8.7.3

**Note:** The repository contains the Android app and its home-screen widget. Scriptable scripts and МЭШ integration are not included. The app interface is currently in Russian; this README is bilingual.

---

<div align="center">

<img src="docs/assets/logo.svg" alt="Bell 8D logo" width="84">

**Звонок 8Д · Bell 8D**  
*Made for a clearer school day.*

</div>
