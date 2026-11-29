# Архитектура Pocket PC Workshop

Приложение написано на Java. Экраны используют Fragment, View Binding и RecyclerView.

Проект разделён на три Gradle-модуля:

- `domain` — обычная Java-библиотека: неизменяемые модели, контракты CatalogRepository/AuthRepository/GameRepository и сценарии каталога, авторизации и покупок. Не зависит от Android, Firebase, data или app.
- `data` — Android-библиотека: локальный каталог, Firebase-реализация AuthRepository и Room-реализация GameRepository. FirebaseUser и Room Entity преобразуются в собственные модели domain.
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
начальное значение берётся из аргумента register. Состояние запроса и ошибки также доступны через LiveData.
Пароли не сохраняются в ViewModel или SavedStateHandle. Регистрация принимает логин и email,
вход выполняется по email. Логин сохраняется в Firebase displayName.

SessionViewModel имеет область Activity и наблюдает состояние Firebase-сессии через UseCase.
После входа открывается PlayerShellFragment с отдельным player_navigation.xml и пятью вкладками. Маркетплейс и инвентарь реализованы; сборка, заказы и сохранённые сборки пока содержат только заголовки.
NavigationUI связывает нижнюю панель с дочерним NavController. Панель игрока открывает ProfileFragment.
Каталог из профиля использует те же фрагменты, что гостевой каталог. Выход очищает сессию и всю закрытую
историю переходов; отсутствие сессии также блокирует прямой переход в профиль или игровые разделы.
MainActivity обрабатывает системные отступы; BottomNavigationView повторно их не добавляет.

View Binding освобождается в onDestroyView. Списки и атрибуты моделей неизменяемы.
CatalogResources содержит Android-подписи, изображения и форматирование; domain не зависит от R.

Каталог загружается один раз при запуске из `data/src/main/assets/catalog/components.json`.
Содержимое не изменено: 90 деталей, по две каждого ранга C/B/A/S/S+ в каждой из девяти категорий.
Карточки и строки характеристик строятся из данных. Для нового типа характеристики нужно добавить
AttributeType и его подпись в CatalogResources/strings.xml. Источники описаны в [catalog-data.md](catalog-data.md).

Firebase SDK и код входа/регистрации подготовлены; Firebase-проект пользователь подключает отдельно.
Без google-services.json остаются доступны гостевые экраны, а форма сообщает о недоступности авторизации.
Инструкция и границы этапа: [firebase-preparation.md](firebase-preparation.md).
Внешнее JSON API и TensorFlow Lite не подключены. Каталог читается из уже загруженного снимка в памяти.
Игровые данные сохраняются в Room на фоновом Executor: таблицы счетов и экземпляров деталей связаны UID Firebase.
PlayerGameViewModel имеет область Activity, получает состояние через асинхронные UseCase и публикует LiveData на главном потоке.
Смена UID очищает состояние; номер поколения запроса отбрасывает ответы предыдущей сессии.
DAO выполняет списание и добавление детали одной транзакцией, а ключ (UID, offerId) предотвращает повторное списание.
У каждого UID стартовые 100 000 монет начисляются однократно при создании записи в локальной БД.
Хранилище и ограничения этапа описаны в [marketplace.md](marketplace.md). Отображаемые строки характеристик
не заменяют будущие числовые модели проверки совместимости.

Проверки:

- `gradlew.bat :domain:test :data:testDebugUnitTest :app:testDebugUnitTest :app:lintDebug :data:lintDebug`
- `gradlew.bat :app:connectedDebugAndroidTest`

Тесты данных находятся в data и читают тот же JSON через test resources.
`org.json` подключён только для JVM-тестов data; приложение использует реализацию Android.
Тесты app проверяют состояния ViewModel, карточки всех 90 деталей, навигацию и восстановление экранов.
Тестовая авторизация использует domain/testFixtures и отдельное Application/runner из androidTest.
FakeAuthRepository не попадает в обычный APK; Firebase-подключение не подменяется в приложении.

Тесты игровых сценариев дополнительно проверяют диапазон цен, отложенные ответы после смены аккаунта,
атомарность покупки, недостаток средств, повторные и конкурентные покупки, сохранение после открытия БД заново,
переключение аккаунтов в интерфейсе и открытие деталей из инвентаря. Android-тесты используют отдельную Room-базу в памяти.
