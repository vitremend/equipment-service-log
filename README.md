# equipment-service-log
# Журнал заявок на обслуживание оборудования (Equipment Service Log)

Мобильное Android-приложение для регистрации, поиска и отслеживания заявок на ремонт и обслуживание оборудования в учебных кабинетах.

## Стек технологий
- **Язык:** Kotlin
- **UI:** Jetpack Compose, Material 3
- **Навигация:** Navigation Compose
- **Архитектура:** MVVM (ViewModel + StateFlow)
- **Локальное хранилище:** Room, DataStore
- **Изображения:** Coil, Activity Result API

## Требования к окружению
- Android Studio (актуальная версия с предустановленным JDK 17)
- Android SDK, SDK Platform, SDK Build-Tools
- Android-эмулятор или физическое устройство с включённой отладкой по USB (Android 8.0 / API 26+)

## Порядок сборки и запуска
1. Клонируйте репозиторий:
   `git clone https://github.com`
2. Откройте папку проекта в Android Studio.
3. Дождитесь завершения синхронизации Gradle.
4. Выберите целевое устройство (эмулятор или подключённый смартфон) и нажмите **Run** (`Shift + F10`).
5. Для запуска тестов выполните `./gradlew testDebugUnitTest`, для сборки APK — `./gradlew assembleRelease`.

## Структура проекта
- `data/` — сущности Room, DAO, база данных и репозитории
- `ui/` — `RequestsViewModel`, экраны (список заявок, карточка заявки, форма создания), граф навигации (`AppNavigation`) и тема
