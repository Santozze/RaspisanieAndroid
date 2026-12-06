<div align="center">

<img src="docs/assets/brand-banner.svg" alt="Расписание — open-source Android timetable" width="100%">

# Расписание

**Текущий стабильный релиз: 2.2.0** · [Скачать APK](https://github.com/Santozze/RaspisanieAndroid/releases/latest) · [История изменений](CHANGELOG.md)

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

- полностью переработанный экран расписания в фирменном стиле с плавными переходами и анимациями;
- экран приветствия с тематической анимацией и персональным обращением;
- личный профиль с именем, фамилией, никнеймом и обозначением класса;
- настройки и редактор расписания вынесены из главного экрана в профиль;
- экран ближайших уроков в стиле iOS;
- просмотр расписания по учебным дням;
- настройки приложения доступны из профиля;
- темы **iOS Midnight**, **MD3 Pink**, **Светлая** и **Ocean**;
- редактор собственных цветовых тем с сохранением нескольких вариантов и синхронизацией с Android-виджетом;
- адаптивная иконка Android для разных форм значков и оболочек;
- редактор уроков: добавление, удаление, перестановка, изменение предметов, кабинетов и времени;
- несколько профилей для разных классов и групп;
- одинаковое расписание или чередование недель A/B с датой начала;
- календарные исключения: праздники, выходные и особое расписание на дату при заменах;
- выбор подгруппы, 12/24-часового формата, темы и числа уроков в виджете;
- импорт и экспорт всех профилей в JSON;
- три адаптивных размера Android-виджета: компактный, средний и большой;
- живой обратный отсчёт в виджете и обновление на границе урока;
- синхронизация темы, профиля и подгруппы с виджетом;
- автоматическая проверка данных, сборка APK и публикация в GitHub Releases.

### Скачать готовое приложение

Открой **[Последний релиз / Download APK](https://github.com/Santozze/RaspisanieAndroid/releases/latest)** и скачай файл `Raspisanie-....apk` из раздела Assets. Это обычный установочный APK — ZIP распаковывать не нужно.

### Предпросмотр

<img src="docs/assets/app-preview.svg" alt="Схематичный предпросмотр интерфейса Расписание" width="720">

<sub>Это иллюстрация для README, а не скриншот запущенного приложения.</sub>

### Настройка под себя

1. Открой вкладку **Редактор** в приложении, чтобы менять уроки без кода.
2. Создавай отдельные профили для классов или групп.
3. Для чередования расписания включи режим **A/B** и укажи дату начала недели A.
4. Добавляй праздники и выходные в блоке «Выходные и праздники».
5. Для переноса данных используй **Настройки → Резервная копия**.

Для ручной настройки открой [CUSTOMIZATION.md](CUSTOMIZATION.md). Единый источник данных — `app/src/main/assets/schedule.json`; он используется и приложением, и Android-виджетом.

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
├── CHANGELOG.md                    # История версий и изменений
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

**Current stable release: 2.0.0** · [Download APK](https://github.com/Santozze/RaspisanieAndroid/releases/latest) · [Changelog](CHANGELOG.md)

**Расписание** is an open-source Android timetable app and home-screen widget. Adapt it to your class, edit subjects and lesson times, choose an appearance, and build your own version.

The repository includes a sample timetable for **class 8D, afternoon shift**. It is only a starting point and can be replaced completely.

### Features

- iOS-inspired upcoming lessons screen;
- weekday timetable;
- dedicated settings tab;
- **iOS Midnight**, **MD3 Pink**, **Light**, and **Ocean** themes;
- an in-app lesson editor with add, delete, reorder, room, and time editing;
- multiple timetable profiles for different classes or groups;
- alternating A/B weeks with a configurable anchor date;
- calendar exceptions for holidays, non-school days, and date-specific replacement timetables;
- subgroup, 12/24-hour clock, theme, and widget lesson-count settings;
- JSON import and export for all profiles;
- three adaptive Android widget sizes: small, medium, and large;
- a live widget countdown with refresh at lesson boundaries;
- shared schedule, profile, subgroup, and theme data between app and widget;
- automated timetable validation, APK builds, and GitHub Releases publishing.

### Download APK

Open the **[Latest Release](https://github.com/Santozze/RaspisanieAndroid/releases/latest)** and download the `Raspisanie-....apk` file from Assets. It is a directly installable APK; no ZIP extraction is needed.

### Customize it

1. Use the **Editor** tab to change lessons without editing source code.
2. Create separate profiles for classes or groups.
3. Enable **A/B weeks** and choose the anchor date for week A when needed.
4. Add holidays and non-school days in the editor.
5. Use **Settings → Backup** to import or export all profiles as JSON.

For manual customization, read [CUSTOMIZATION.md](CUSTOMIZATION.md). The single source of timetable data is `app/src/main/assets/schedule.json`, shared by the app and widget.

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
