# Настройка расписания / Customize the timetable

## Русский

Проект можно адаптировать под любой класс, группу или личное расписание. По умолчанию в нём находится пример расписания 8Д (вторая смена) с кабинетами из исходной таблицы. В понедельник первый урок начинается в 14:00; со вторника по пятницу — в 13:30.

### 1. Редактирование прямо в приложении

Открой вкладку **Редактор**. Выбери профиль, день недели и урок. Здесь можно менять предмет, кабинет, время начала и окончания, добавлять и удалять занятия, а также переставлять их вверх и вниз. Для уроков с разделением на группы доступны отдельные поля обеих подгрупп.

При сохранении выполняется проверка пустых названий, времени, пересечений и максимума 7 уроков в день.

### 2. Профили, недели и праздники

- Создавай отдельные профили для разных классов и групп.
- Для одинакового расписания оставь режим **Одинаковая**.
- Для чередования включи **A/B**, укажи понедельник начала недели A и заполни обе недели.
- В разделе «Выходные и праздники» добавляй даты без занятий или особое расписание на дату (замену).
- Активный профиль используется одновременно приложением и виджетом.

### 3. Единый JSON-файл

Основной файл данных — `app/src/main/assets/schedule.json`. Приложение и Android-виджет читают один и тот же формат, поэтому нет необходимости дублировать расписание в Kotlin.

Структура файла:
- `profiles` — список профилей;
- `activeProfileId` — выбранный профиль;
- `weeks.A` и `weeks.B` — расписание недель;
- `weekMode` — `same` или `alternate`;
- `anchorDate` — дата начала отсчёта недель A/B;
- `exceptions` — исключения календаря.

День недели задаётся ключами `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`. Урок имеет ID, название, кабинет, начало и окончание в формате 24 часа `HH:mm`. Для разделённых занятий можно задать объект `groups` с вариантами `1` и `2`.

Пример исключения без занятий:
```json
{
  "date": "2026-12-31",
  "type": "no-school",
  "note": "Новогодние каникулы"
}
```

Пример особого расписания на дату можно задать с `type: "override"` и массивом `lessons`.

### 4. Резервная копия и перенос

В приложении открой **Настройки → Резервная копия**:
- **Экспортировать JSON** — сохраняет все профили и расписания в файл;
- **Импортировать JSON** — загружает резервную копию после проверки структуры и звонков.

### 5. Оформление и виджет

В **Настройки → Оформление** доступны iOS Midnight, MD3 Pink, Светлая и Ocean. Здесь же можно выбрать подгруппу, 12/24-часовой формат, обратный отсчёт и от 1 до 7 ближайших уроков в правом столбце виджета.

Android-виджет имеет три адаптивных XML-макета:
- `widget_schedule_small.xml` — компактный;
- `widget_schedule_medium.xml` — средний, до 3 следующих уроков;
- `widget_schedule.xml` — большой, до 7 уроков.

Внешнее оформление находится в `app/src/main/res/drawable/widget_*.xml`.

### 6. Название и цвета

- Название приложения: поменяй `android:label` в `app/src/main/AndroidManifest.xml`.
- Цвета приложения: CSS-переменные в начале `index.html`.
- Иконка: ресурсы в `app/src/main/res/drawable` и `mipmap`.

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

You can adapt the project to any class, group, or personal timetable. The repository includes a sample schedule for class 8D (afternoon shift). Monday starts at 14:00; Tuesday through Friday start at 13:30.

### 1. Edit lessons in the app

Open the **Editor** tab. Select a profile, weekday, and lesson. You can edit the subject, room, start and end time, add or delete lessons, reorder them, and set different values for subgroups 1 and 2. Saving validates names, times, overlaps, and the seven-lesson daily limit.

### 2. Profiles, A/B weeks, and holidays

- Create separate profiles for different classes or groups.
- Keep **Same** mode for a repeating weekly schedule.
- Choose **A/B** mode to alternate weeks, set the Monday anchor date for week A, and edit both weeks.
- Add non-school days and holidays in the editor.
- The active profile is shared by the app and widget.

### 3. Shared JSON timetable

The single source of timetable data is `app/src/main/assets/schedule.json`. Both the app and Android widget read this file format; there is no duplicated lesson list in Kotlin.

The JSON contains:
- `profiles` — timetable profiles;
- `activeProfileId` — the active profile;
- `weeks.A` and `weeks.B` — weekly lesson lists;
- `weekMode` — `same` or `alternate`;
- `anchorDate` — the date used to calculate A/B weeks;
- `exceptions` — calendar exceptions.

Weekdays use `MONDAY` through `FRIDAY`. Lessons have an ID, subject, room, and 24-hour `HH:mm` start/end times. Split lessons can use a `groups` object with variants `1` and `2`.

A non-school date uses `type: "no-school"`. A one-off replacement timetable uses `type: "override"` and a `lessons` array; it can also be created and edited in the app's date-exception editor.

### 4. Import and export backups

Open **Settings → Backup**:
- **Export JSON** saves all profiles and their schedules into a backup file.
- **Import JSON** loads a backup only after the app validates its structure and lesson times.

### 5. Themes and Android widget

**Settings → Appearance** offers iOS Midnight, MD3 Pink, Light, and Ocean. Other settings include subgroup, 12/24-hour time, countdown visibility, and 1–7 upcoming lessons in the widget.

The adaptive Android widget uses three XML layouts:
- `widget_schedule_small.xml` — compact;
- `widget_schedule_medium.xml` — medium, up to 3 upcoming lessons;
- `widget_schedule.xml` — large, up to 7 lessons.

Widget shapes and colors are in `app/src/main/res/drawable/widget_*.xml`.

### 6. Change the app name, colors, and icon

- App name: edit `android:label` in `app/src/main/AndroidManifest.xml`.
- App colors: edit the CSS variables near the top of `index.html`.
- Launcher icon: resources in `app/src/main/res/drawable` and `mipmap`.

### 3. Choose an appearance

Open **Settings → Appearance** in the app. Available themes are iOS Midnight, MD3 Pink, Light, and Ocean. The selected theme is saved on the device and its accent color is applied to the Android widget. The subgroup selector switches between group 1 and group 2; this changes the English lesson room (306 for group 1, 407 for group 2) on Tuesday, Wednesday, and Friday, and the selected group is also shown in the widget. The Wednesday ICT lesson is also subgroup-aware and uses room 212. Room numbers for PE, Geography, and the Russian language practical lesson were not present in the supplied timetable, so the app leaves them blank rather than guessing. You can also switch between 12/24-hour time and hide the countdown.

### 4. Change the app name and colors

- App name: edit `android:label` in `app/src/main/AndroidManifest.xml`.
- App colors: edit the CSS variables near the top of `index.html`.
- Widget appearance: edit `widget_schedule.xml` and the `widget_*.xml` drawables.

### 5. Build

Requirements: Android Studio, Android SDK 35 and JDK 17. Run `gradle assembleDebug`. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions also builds and publishes releases after app changes are pushed to `main`.
