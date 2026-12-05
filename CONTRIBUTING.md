# Участие в проекте / Contributing

## Русский

Любые улучшения приветствуются: исправления ошибок, новые функции, поддержка разных расписаний и улучшения интерфейса.

1. Сделайте Fork репозитория.
2. Создайте отдельную ветку для изменения.
3. Проверьте проект локальной сборкой `gradle assembleDebug`.
4. Откройте Pull Request с описанием изменений и того, как их проверить.

При изменении расписания обновляйте одновременно данные в `app/src/main/assets/index.html` и `ScheduleData.week` в `ScheduleWidget.kt`.

Не добавляйте пароли, токены, персональные данные учеников или другие секреты в исходный код.

## English

Contributions are welcome: bug fixes, new features, support for different timetables, and UI improvements.

1. Fork the repository.
2. Create a dedicated branch for your change.
3. Verify the project with `gradle assembleDebug`.
4. Open a Pull Request describing the changes and how to test them.

When changing lesson data, update both `app/src/main/assets/index.html` and `ScheduleData.week` in `ScheduleWidget.kt`.

Do not commit passwords, tokens, student personal data, or other secrets.
