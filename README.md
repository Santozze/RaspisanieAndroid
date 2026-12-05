<div align="center">

<img src="docs/assets/brand-banner.svg" alt="Расписание — open-source Android timetable" width="100%">

# Расписание

**Открытый Android-проект, который можно настроить под свой класс, группу или личный график.**  
*An open-source Android timetable you can adapt to your own class, group, or routine.*

[![Build Android APK](https://github.com/Santozze/RaspisanieAndroid/actions/workflows/build-apk.yml/badge.svg)](https://github.com/Santozze/RaspisanieAndroid/actions/workflows/build-apk.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)

</div>

---

## 🇷🇺 Русский

**Расписание** — открытый Android-проект приложения и виджета для просмотра уроков. Исходный код можно адаптировать под свой класс, заменить предметы и время, выбрать оформление и собрать собственную версию.

В репозитории по умолчанию находится пример расписания **8Д, вторая смена**. Это только стартовый вариант — его можно полностью заменить.

### Возможности

- экран ближайших уроков в стиле iOS;
- просмотр расписания по учебным дням;
- отдельная вкладка настроек;
- темы **iOS Midnight**, **MD3 Pink**, **Светлая** и **Ocean**;
- выбор подгруппы, 12/24-часового формата и обратного отсчёта;
- Android-виджет с текущим и следующими уроками;
- цвет виджета синхронизируется с выбранной темой;
- автоматическая сборка APK и публикация в GitHub Releases.

### Скачать готовое приложение

Открой **[Последний релиз / Download APK](https://github.com/Santozze/RaspisanieAndroid/releases/latest)** и скачай файл `Raspisanie-....apk` из раздела Assets. Это обычный установочный APK — ZIP распаковывать не нужно.

### Предпросмотр

<img src="docs/assets/app-preview.svg" alt="Схематичный предпросмотр интерфейса Расписание" width="720">

<sub>Это иллюстрация для README, а не скриншот запущенного приложения.</sub>

### Настройка под себя

1. Открой [CUSTOMIZATION.md](CUSTOMIZATION.md).
2. Измени предметы и время в `app/src/main/assets/index.html`.
3. Обнови те же данные для Android-виджета в `app/src/main/java/ru/sanya/raspisanie/ScheduleWidget.kt`.
4. При необходимости поменяй название приложения, цвета и иконку.
5. Собери APK.

**Важно:** экран приложения и Android-виджет используют отдельные списки расписания. Измени оба файла, чтобы данные совпадали.

### Сборка

Требуются Android Studio, Android SDK 35 и JDK 17. Запусти:

```bash
gradle assembleDebug
```

APK появится в `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions также собирает APK и публикует его в Releases после push изменений приложения в `main`.

### Структура проекта

```
.
├── app/
│   └── src/main/
│       ├── assets/index.html       # Экран, темы, настройки и данные
│       ├── java/.../MainActivity.kt
│       ├── java/.../ScheduleWidget.kt # Данные и логика виджета
│       └── res/                    # Иконка, тема, ресурсы виджета
├── docs/assets/                    # Иллюстрации для README
├── CUSTOMIZATION.md                # Как изменить расписание
├── CONTRIBUTING.md                 # Как предложить улучшения
└── LICENSE                         # MIT
```

### Участие в проекте

Можно сделать Fork, адаптировать проект и отправить Pull Request с улучшениями. Подробности — в [CONTRIBUTING.md](CONTRIBUTING.md).

### Лицензия

Проект распространяется под лицензией **MIT**. Можно использовать, изменять и распространять код с сохранением уведомления об авторских правах и текста лицензии. Полный текст — в файле [LICENSE](LICENSE).

### Технические параметры

- Package ID: `ru.sanya.raspisanie`
- Минимальная версия: Android 8.0 (API 26)
- Compile SDK / Target SDK: 35
- Java: 17
- Kotlin: 2.0.21
- Android Gradle Plugin: 8.7.3

---

## 🇬🇧 English

**Расписание** is an open-source Android timetable app and home-screen widget. Adapt it to your class, edit subjects and lesson times, choose an appearance, and build your own version.

The repository includes a sample timetable for **class 8D, afternoon shift**. It is only a starting point and can be replaced completely.

### Features

- iOS-inspired upcoming lessons screen;
- weekday timetable;
- dedicated settings tab;
- **iOS Midnight**, **MD3 Pink**, **Light**, and **Ocean** themes;
- subgroup, 12/24-hour clock, and countdown settings;
- Android widget with the current and upcoming lessons;
- widget accent follows the selected app theme;
- automated APK builds and GitHub Releases publishing.

### Download APK

Open the **[Latest Release](https://github.com/Santozze/RaspisanieAndroid/releases/latest)** and download the `Raspisanie-....apk` file from Assets. It is a directly installable APK; no ZIP extraction is needed.

### Customize it

1. Read [CUSTOMIZATION.md](CUSTOMIZATION.md).
2. Edit subjects and times in `app/src/main/assets/index.html`.
3. Update the matching data for the Android widget in `app/src/main/java/ru/sanya/raspisanie/ScheduleWidget.kt`.
4. Optionally change the app name, colors and launcher icon.
5. Build your APK.

**Note:** the app screen and Android widget keep their timetable data in separate files. Update both to keep them in sync.

### Build locally

Requirements: Android Studio, Android SDK 35 and JDK 17. Run `gradle assembleDebug`. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions also builds and publishes APK releases after app changes are pushed to `main`.

### Contributing

Fork the project, make your changes and open a Pull Request. See [CONTRIBUTING.md](CONTRIBUTING.md).

### License

Released under the **MIT License**. You are free to use, modify and distribute the code, provided that the copyright and license notice are included. See [LICENSE](LICENSE) for the full text.

### Technical details

- Application ID: `ru.sanya.raspisanie`
- Minimum Android version: 8.0 (API 26)
- Compile / Target SDK: 35
- Java: 17
- Kotlin: 2.0.21
- Android Gradle Plugin: 8.7.3

---

<div align="center">

**Расписание · Open source Android project**

*Fork it. Adapt it. Make it yours.*

</div>
