# Архитектура Pocket PC Workshop

Приложение написано на Java. Экраны используют Fragment, View Binding и RecyclerView.

Проект разделён на три Gradle-модуля:

- `domain` — обычная Java-библиотека: неизменяемые модели, контракт CatalogRepository и сценарии чтения каталога. Не зависит от Android, data или app.
- `data` — Android-библиотека: чтение и проверка JSON из assets, неизменяемый LocalCatalogRepository. Зависит только от domain и платформы Android.
- `app` — интерфейс, ViewModel, навигация и создание зависимостей в AppContainer. Зависит от domain и data; классы экранов и ViewModel не используют реализации репозиториев.

Поток чтения данных: Fragment → ViewModel → UseCase → CatalogRepository.
Результат передаётся экрану через LiveData; подписка связана с getViewLifecycleOwner().
ViewModel получает готовые UseCase через фабрику и не хранит Activity, Context или View.
У каждого фрагмента каталога собственная ViewModel: данные сохраняются при пересоздании его представления,
а выбранные категории и детали разных экранов не перезаписывают друг друга.

Текущие сценарии domain/usecase:

- GetCatalogCategoriesUseCase — категории каталога.
- GetCategoryComponentsUseCase — детали выбранной категории.
- GetComponentUseCase — деталь по ID, либо null для отсутствующей записи.

Навигация описана в `app/src/main/res/navigation/app_navigation.xml` и выполняется через Navigation Component.
MainActivity содержит NavHostFragment. Экраны обращаются к интерфейсу Navigator,
а NavigationComponentNavigator преобразует вызовы в действия NavController.
Начальный экран, существующие переходы и поведение кнопок возврата сохранены.
Категория и ID детали передаются аргументами графа и восстанавливаются со стеком навигации.
Режим формы входа/регистрации хранится в AuthViewModel через SavedStateHandle и LiveData;
начальное значение берётся из аргумента register. Реальной авторизации пока нет.

View Binding освобождается в onDestroyView. Списки и атрибуты моделей неизменяемы.
CatalogResources содержит Android-подписи, изображения и форматирование; domain не зависит от R.

Каталог загружается один раз при запуске из `data/src/main/assets/catalog/components.json`.
Содержимое не изменено: 90 деталей, по две каждого ранга C/B/A/S/S+ в каждой из девяти категорий.
Карточки и строки характеристик строятся из данных. Для нового типа характеристики нужно добавить
AttributeType и его подпись в CatalogResources/strings.xml. Источники описаны в [catalog-data.md](catalog-data.md).

Вход, регистрация, внешнее API, база игрового прогресса и игровые операции не подключены.
Синхронные методы текущих UseCase читают уже загруженный снимок в памяти.
При подключении сети/БД потребуется фоновая работа, наблюдаемые состояния загрузки/ошибки,
отдельные DTO/Entity и преобразование в domain-модели. Отображаемые строки характеристик
не заменяют будущие числовые модели проверки совместимости.

Проверки:

- `gradlew.bat :data:testDebugUnitTest :app:testDebugUnitTest :app:lintDebug :data:lintDebug`
- `gradlew.bat :app:connectedDebugAndroidTest`

Тесты данных находятся в data и читают тот же JSON через test resources.
`org.json` подключён только для JVM-тестов data; приложение использует реализацию Android.
Тесты app проверяют состояния ViewModel, карточки всех 90 деталей, навигацию и восстановление экранов.
