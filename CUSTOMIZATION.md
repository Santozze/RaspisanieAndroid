# Настройка расписания / Customize the timetable

## Русский

Проект можно адаптировать под любой класс, группу или личное расписание. Сейчас в репозитории лежит пример расписания 8Д (вторая смена).

### 1. Измени расписание в приложении

Открой файл:

`app/src/main/assets/index.html`

Найди массив `times` — это время начала и окончания уроков:

```js
const times = [
  ['13:30', '14:10'],
  ['14:20', '15:00']
];
```

Затем измени массив `week`. Каждая строка — один учебный день с названиями предметов в нужном порядке:

```js
const week = [
  ['Математика', 'История'], // Понедельник
  ['Русский язык', 'Физика'], // Вторник
  // Среда, четверг, пятница
];
```

Порядок дней: понедельник, вторник, среда, четверг, пятница. Для каждого дня укажи столько предметов, сколько уроков будет в этот день. Количество пар в `times` должно быть не меньше максимального числа уроков за день.

### 2. Измени данные виджета Android

Виджет использует отдельный список, потому что он написан на Kotlin. Открой:

`app/src/main/java/ru/sanya/raspisanie/ScheduleWidget.kt`

В объекте `ScheduleData` найди `week` и поменяй предметы и время. Например:

```kotlin
DayOfWeek.MONDAY to listOf(
    l(1, "Математика", "13:30", "14:10"),
    l(2, "История", "14:20", "15:00")
)
```

Используй `DayOfWeek.MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`. Время указывается в формате 24 часа `HH:mm`.

**Важно:** после редактирования обнови данные и в `index.html`, и в `ScheduleWidget.kt`, чтобы приложение и виджет показывали одно и то же расписание.

### 3. Измени название приложения

Открой `app/src/main/AndroidManifest.xml` и поменяй значение `android:label` у элемента `application`.

### 4. Измени цвета интерфейса

В начале `index.html` находятся CSS-правила с цветами фона, карточек, текста и акцентов. Измени значения цветов в формате HEX.

### 5. Собери APK

В Android Studio открой папку проекта и запусти:

```bash
gradle assembleDebug
```

APK появится в `app/build/outputs/apk/debug/app-debug.apk`.

Также GitHub Actions может собирать APK автоматически после push в ветку `main`.

## English

You can adapt the project to any class, group, or personal timetable. The repository currently includes a sample schedule for class 8D (afternoon shift).

### 1. Edit the in-app timetable

Open `app/src/main/assets/index.html`.

- Edit the `times` array to change lesson start and end times.
- Edit the `week` array to change subjects for Monday through Friday.
- Keep the number of time slots large enough for the busiest school day.

### 2. Edit the Android widget timetable

Open `app/src/main/java/ru/sanya/raspisanie/ScheduleWidget.kt` and update `ScheduleData.week`. Use `DayOfWeek.MONDAY` through `FRIDAY`; lesson times use the 24-hour `HH:mm` format.

**Important:** update both the HTML timetable and the Kotlin widget data so that the app and widget stay in sync.

### 3. Change the app name and colors

- App name: edit `android:label` in `app/src/main/AndroidManifest.xml`.
- UI colors: edit the CSS color values in `index.html`.

### 4. Build

Open the project in Android Studio and run `gradle assembleDebug`. The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
