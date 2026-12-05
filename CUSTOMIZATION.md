# Настройка расписания / Customize the timetable

## Русский

Проект можно адаптировать под любой класс, группу или личное расписание. В приложении используется расписание 8Д (вторая смена) с кабинетами из таблицы пользователя. В понедельник первый урок начинается в 14:00; со вторника по пятницу — в 13:30.

### 1. Измени расписание в приложении

Открой `app/src/main/assets/index.html`.

- Массив `times` содержит время начала и окончания уроков.
- Массив `week` содержит названия предметов с понедельника по пятницу.
- Количество интервалов в `times` должно быть не меньше максимального числа уроков за день.

### 2. Измени данные виджета Android

Открой `app/src/main/java/ru/sanya/raspisanie/ScheduleWidget.kt` и обнови `ScheduleData.week`. Используй `DayOfWeek.MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`. Время указывается в формате 24 часа `HH:mm`.

**Важно:** после редактирования обнови расписание в `index.html` и `ScheduleWidget.kt`, чтобы приложение и виджет показывали одинаковые данные.

### 3. Измени оформление

В приложении открой вкладку **Настройки → Оформление**. Там доступны темы:

- **iOS Midnight** — тёмный интерфейс с голубым акцентом;
- **MD3 Pink** — тёмная тема с розовым Material 3-подобным акцентом;
- **Светлая** — светлая цветовая схема;
- **Ocean** — тёмная тема с бирюзовым акцентом.

Выбранная тема сохраняется на устройстве. Акцентный цвет Android-виджета синхронизируется с темой приложения. В настройках можно одним нажатием выбрать **1 группу** или **2 группу**. Выбор меняет кабинет английского языка (306 для 1 группы, 407 для 2 группы) во вторник, среду и пятницу; этот выбор также отображается в виджете. В среду для информатики выбор группы сохранён, кабинет — 212. Можно также переключить формат времени и скрыть обратный отсчёт. Для физкультуры, географии и практикума по русскому кабинеты в исходной таблице не указаны, поэтому приложение не подставляет выдуманные номера.

### 4. Название и цвета

- Название приложения: поменяй `android:label` в `app/src/main/AndroidManifest.xml`.
- Цвета приложения: CSS-переменные в начале `index.html`.
- Оформление виджета: XML-файлы в `app/src/main/res/layout/widget_schedule.xml` и `app/src/main/res/drawable/widget_*.xml`.

### 5. Собери APK

Требуются Android Studio, Android SDK 35 и JDK 17. Запусти:

```bash
gradle assembleDebug
```

APK появится в `app/build/outputs/apk/debug/app-debug.apk`. После push изменений приложения в `main` GitHub Actions автоматически соберёт APK и создаст GitHub Release.

## English

You can adapt the project to any class, group, or personal timetable. The app uses the class 8D (afternoon shift) timetable and the room numbers supplied with it. Monday starts at 14:00; Tuesday through Friday start at 13:30.

### 1. Edit the in-app timetable

Open `app/src/main/assets/index.html`. The `times` array contains lesson start and end times. The `week` array contains subjects from Monday through Friday. Keep enough time slots for the busiest school day.

### 2. Edit the Android widget timetable

Open `app/src/main/java/ru/sanya/raspisanie/ScheduleWidget.kt` and update `ScheduleData.week`. Use `DayOfWeek.MONDAY` through `FRIDAY`; lesson times use the 24-hour `HH:mm` format.

**Important:** update both the HTML timetable and Kotlin widget data so the app and widget stay in sync.

### 3. Choose an appearance

Open **Settings → Appearance** in the app. Available themes are iOS Midnight, MD3 Pink, Light, and Ocean. The selected theme is saved on the device and its accent color is applied to the Android widget. The subgroup selector switches between group 1 and group 2; this changes the English lesson room (306 for group 1, 407 for group 2) on Tuesday, Wednesday, and Friday, and the selected group is also shown in the widget. The Wednesday ICT lesson is also subgroup-aware and uses room 212. Room numbers for PE, Geography, and the Russian language practical lesson were not present in the supplied timetable, so the app leaves them blank rather than guessing. You can also switch between 12/24-hour time and hide the countdown.

### 4. Change the app name and colors

- App name: edit `android:label` in `app/src/main/AndroidManifest.xml`.
- App colors: edit the CSS variables near the top of `index.html`.
- Widget appearance: edit `widget_schedule.xml` and the `widget_*.xml` drawables.

### 5. Build

Requirements: Android Studio, Android SDK 35 and JDK 17. Run `gradle assembleDebug`. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions also builds and publishes releases after app changes are pushed to `main`.
