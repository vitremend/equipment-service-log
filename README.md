# TechLog — журнал заявок

Android-приложение на Kotlin и Jetpack Compose для регистрации, поиска и отслеживания заявок на ремонт оборудования в учебных кабинетах.

## Стек технологий
- Kotlin, Jetpack Compose, Material 3
- Navigation Compose
- ViewModel + StateFlow (управление состоянием и фильтрация)
- Room (локальное хранение заявок) + Jetpack DataStore (сохранение выбранного фильтра)
- Coil + Activity Result API (выбор и локальное копирование фотографий)
- JUnit + Compose UI Tests

## Сборка и запуск
1. Открыть проект в Android Studio (или настроить `JAVA_HOME` на JDK 17/21 с `jlink`).
2. Запустить unit-тесты: `./gradlew testDebugUnitTest`
3. Собрать debug APK: `./gradlew assembleDebug` (файл появится в `app/build/outputs/apk/debug/app-debug.apk`).

## Архитектура
`MainActivity` → `AppNavigation` → `RequestsViewModel (StateFlow)` → `RequestRepository` → `RequestDao` → `AppDatabase (Room)`

## Оформление
Название TechLog и значок журнала с галочкой отображаются в списке приложений Android и в шапке главного экрана. Интерфейс использует светлую и тёмную темы, бирюзовый акцент и отдельные карточки для заявок и полей формы.

Идентификатор приложения, база данных, правила обработки заявок, фильтрация и прикрепление фото сохранены. Демонстрационные данные находятся только в Compose Preview и не добавляются в установленное приложение.
