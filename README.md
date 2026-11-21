# BusinessTripSystem — КР3

REST backend управления командировками. Базовый пакет: `ru.mirea.businesstripsystem.businesstripsystem`.
Spring Boot 4.1.2, Java 21, PostgreSQL 17, Spring Data JPA, Flyway, Jakarta Validation, OpenAPI. Порт 8081. Авторизация и JWT не используются.

## Запуск двух контейнеров

В PowerShell из корня проекта:

```powershell
Copy-Item .env.example .env
# Откройте .env и задайте свой DB_PASSWORD.
docker compose up -d --build
docker compose ps
```

Откройте [документацию API](http://localhost:8081/docs) в браузере. Swagger UI показывает операции по разделам, примеры запросов и коды ответов. Чтобы выполнить запрос, раскройте операцию и нажмите **Try it out → Execute**.

Исходная спецификация OpenAPI доступна для импорта в [JSON](http://localhost:8081/v3/api-docs) и [YAML](http://localhost:8081/v3/api-docs.yaml). Для последовательной демонстрации также есть коллекция Postman.

Health: http://localhost:8081/actuator/health

Compose содержит ровно два сервиса: `db` и `app`. Приложение ждёт успешного `pg_isready` базы. Healthcheck приложения проверяет Actuator, включая доступность БД. Именованный том `postgres_data` сохраняет данные при перезапуске и `docker compose down`. Команда `docker compose down -v` удаляет базу — не используйте её для обычной остановки.

При первом старте Flyway применяет `src/main/resources/db/migration/V1__business_trips.sql`, затем Hibernate проверяет схему через `ddl-auto=validate`. Для уже существующей БД со старой схемой сначала сделайте резервную копию и согласуйте миграцию; автоматическое принятие старой схемы отключено.

## IntelliJ IDEA Ultimate

Если сборка внутри Docker долго скачивает зависимости, можно использовать локальный Maven-кэш и уже имеющийся образ `businesstripsystem-app`:

```powershell
$env:JAVA_HOME = 'C:\Users\user\.jdks\openjdk-21.0.2'
.\mvnw.cmd -o -DskipTests package
docker compose -f compose.yaml -f compose.local.yaml build app
docker compose up -d --no-build
```

Этот быстрый вариант требует ранее собранного образа `businesstripsystem-app` и заполненного локального Maven-кэша. `Dockerfile.local` добавляет актуальный JAR в существующий образ. Для первой сборки на новом компьютере используйте обычный `Dockerfile`.

1. Откройте `pom.xml` как Maven-проект и выполните Reload All Maven Projects.
2. Project SDK можно оставить JDK 27, Language level установите 21. Сборка и тесты проверены на JDK 21 и JDK 27; целевая версия компилятора — Java 21. В Docker используется Java 21.
3. Запустите только базу: `docker compose up -d db`.
4. В конфигурации `BusinessTripSystemApplication` задайте `DB_PASSWORD` из `.env` и `DB_URL=jdbc:postgresql://localhost:15432/business_trips` для контейнерной БД. `.env` автоматически читает Docker Compose; IDEA и Maven его не читают. Для отдельно установленного PostgreSQL приложение по умолчанию использует `jdbc:postgresql://localhost:5432/business_trips`. `DB_USER` по умолчанию `business_trips`.
5. Запустите `BusinessTripSystemApplication`. Не запускайте одновременно контейнер `app` и локальный сервер на 8081.

Для окна Database в IDEA создайте PostgreSQL Data Source: localhost, порт 15432 для контейнера, база и пользователь из `.env`. Это отдельное подключение от Spring Boot. Если меняете `DB_PORT`, укажите соответствующий порт в `DB_URL` локального приложения. Внутри сети Compose PostgreSQL всегда слушает 5432; внешний 15432 позволяет одновременно использовать установленный локально PostgreSQL на 5432.

## API

### Демонстрация в Postman

1. Запустите актуальную сборку backend на порту 8081.
2. В Postman нажмите **Import → Files** и выберите `postman/BusinessTripSystem.postman_collection.json`.
3. В коллекции на вкладке **Variables** проверьте `baseUrl = http://localhost:8081`. Отдельное окружение и токен не требуются.
4. Выполняйте папки от 1 до 7 по порядку или нажмите **Run collection** с одной итерацией.
5. В Tests / Test Results проверяется только ожидаемый код ответа. Ответы 400, 404 и 409 в запросах с ошибками намеренные.

Упрощённая коллекция содержит 47 запросов: создание, чтение, изменение и удаление пяти сущностей, фильтрацию, сортировку, лимит, смену статусов, статистику и основные ошибки. Данные обычные: Иван Иванов, отдел ИТ, Казань. Случайные метки не добавляются. После POST автоматически сохраняется только ID записи.

Для первого запуска во Variables заданы `email = ivan.ivanov@example.com` и `ticketNumber = AA123456`. Перед повторным полным запуском задайте новые значения, например `ivan2@example.com` и `AA123457`, потому что email и номер билета должны быть уникальными. Остальные поля заполнять не нужно: ID берутся из ответов сервера.

После полного сценария остаются сотрудник и завершённая командировка. Билет, проживание, расход и вспомогательные записи удаляются в последней папке для демонстрации DELETE. Завершённую командировку нельзя удалить по бизнес-правилу. Данные предыдущих демонстраций коллекция не изменяет.

Чтобы показать постоянное хранение, перезапустите приложение и БД и повторите последний GET из папки 7. Статистика считается по всей базе.

### Маршруты

| Ресурс | Базовый маршрут | Фильтры GET |
|---|---|---|
| Employee | `/employees` | `department`, `limit` |
| BusinessTrip | `/business-trips` | `status`, `destination`, `employee`, `from`, `to`, `sort`, `limit` |
| TransportTicket | `/transport-tickets` | `tripId`, `limit` |
| Accommodation | `/accommodations` | `tripId`, `limit` |
| TripExpense | `/trip-expenses` | `tripId`, `limit` |

Для каждого ресурса доступны POST, GET списка, GET `/{id}`, PUT `/{id}`, DELETE `/{id}`. POST возвращает 201 с `Location`, DELETE — 204. DTO ответов содержат `employeeId`/`tripId`, без Hibernate-прокси и рекурсивных связей. ID, начальный статус и время создания назначает сервер. `limit=0` возвращает пустой список; отрицательный лимит и неположительный ID возвращают 400. У дочерних ресурсов положительный отсутствующий `tripId` возвращает 404. Enum передаются именами констант, например `TRAIN`, `MEALS`, `APPROVED`.

Поиск назначения и ФИО выполняется по подстроке без учёта регистра. Даты `from` и `to` передаются вместе и выбирают поездки, пересекающие диапазон. Сортировка: `id` (по умолчанию), `startDate`, `-startDate`, `plannedCost`, `-plannedCost`.

Дополнительные операции:

```http
PATCH /business-trips/{id}/status
Content-Type: application/json

{"status":"COMPLETED","actualCost":12500.50}
```

`GET /business-trips/statistics` возвращает количество поездок по состояниям, суммы плановой и фактической стоимости и среднюю длительность включительно по дням.

Ошибки: 400 — формат JSON, enum, ограничения DTO и параметров; 404 — запись или связанный объект не найден; 409 — бизнес-правило, дубликат или ограничение связей. Формат `application/problem+json`; для ошибок валидации есть массив `errors` с `field` и `message`.

## Сохранённые правила предметной области

Исходник: https://github.com/Pyyho/Business_trip_system/tree/java.fx — сервисы и SQL адаптированы из JavaFX-проекта.

- Employee → BusinessTrip: один ко многим. Удаление сотрудника с поездками запрещено. Email уникален без учёта регистра, сохраняется в нижнем регистре.
- BusinessTrip → TransportTicket/Accommodation/TripExpense: один ко многим. При разрешённом удалении поездки PostgreSQL каскадно удаляет дочерние строки.
- Новая поездка имеет статус PLANNED. Переходы: PLANNED → APPROVED/CANCELLED; APPROVED → IN_PROGRESS/CANCELLED; IN_PROGRESS → COMPLETED. Терминальные статусы не меняются. Повтор того же статуса запрещён.
- Детали поездки меняются только в PLANNED. Дата окончания не раньше начала; плановая стоимость неотрицательная. Новый период не может исключать уже оформленные билеты или проживание.
- Для COMPLETED обязательно задаётся неотрицательная actualCost. В других переходах actualCost запрещена. Эта сумма вводится явно, как в старом проекте, и не вычисляется суммированием дочерних записей.
- Начатую или завершённую поездку удалить нельзя.
- Билеты и проживание создаются/редактируются только для PLANNED/APPROVED. Периоды должны входить в поездку; прибытие/выезд не раньше отправления/заселения. Номер билета уникален без учёта регистра. Нулевая стоимость допустима.
- Расходы создаются/редактируются для APPROVED/IN_PROGRESS/COMPLETED. Дата входит в период поездки, сумма строго положительна. Удаление отдельных дочерних записей допускается, как в исходном проекте.
- Денежные значения имеют максимум 12 цифр до точки и 2 после; используются BigDecimal и NUMERIC(14,2).

## Проверка

```powershell
$env:JAVA_HOME = 'C:\Users\user\.jdks\openjdk-21.0.2'
.\mvnw.cmd clean verify
```

Автотесты используют изолированную H2 в режиме PostgreSQL и откатывают изменения. Проверяются REST CRUD, ошибки параметров и DTO, отсутствующие связи, уникальность email и билета, переходы статусов, правила дочерних записей, OpenAPI, health и JPA-валидация.

Перепроверено 20.11.2026: `clean verify` на JDK 21 и JDK 27 — 27 тестов успешно; те же 27 тестов на PostgreSQL 17.12 с Flyway и `ddl-auto=validate` — успешно. В том числе проверены ограничения переноса связанных записей, имена полей в ответах валидации и откат неудачного изменения дат в БД. Ранее также проверены healthcheck обоих контейнеров, каскадное удаление и сохранность данных при перезапуске. Повторная Docker-сборка после рефакторинга остановлена из-за затянувшегося скачивания пакетов; новый образ нужно собрать обычной командой запуска. Рабочие контейнеры пользователя при повторной проверке не изменялись.

Проверка этих же тестов на отдельной PostgreSQL-базе (только на тестовой БД: `create-drop` здесь не используется):

```powershell
$env:DB_PASSWORD = '<пароль тестовой БД>'
.\mvnw.cmd test '-Dspring.datasource.url=jdbc:postgresql://localhost:15432/business_trips' '-Dspring.datasource.username=business_trips' "-Dspring.datasource.password=$env:DB_PASSWORD" '-Dspring.jpa.hibernate.ddl-auto=validate' '-Dspring.flyway.enabled=true'
```

В `requests.http` подготовлен последовательный сценарий для HTTP Client IntelliJ: создаёт все пять сущностей, сохраняет ID в переменные, показывает ошибки и смену статусов. Запросы выполняются сверху вниз. Для проверки постоянства создайте запись, выполните `docker compose restart`, дождитесь healthy и повторите GET с тем же ID. Для защиты работы приложите реальные скриншоты HTTP Client и Database, ссылку на свой репозиторий и сведения об участниках.

## Соответствие практикам

ПР9: controller → service → repository, DI через конструкторы, CRUD, limit, ошибки и HTTP-запросы. Промежуточное хранение в памяти заменено JPA.

ПР10: пять JPA-сущностей и репозиториев, SQL-схема, PostgreSQL, обязательные связи LAZY, фильтрация, DTO и транзакции.

ПР11: отдельные DTO запросов/ответов/смены статуса, Bean Validation в HTTP и JPA, ProblemDetail с errors, бизнес-конфликт 409. Сущности сопоставлены со схемой исходного проекта вручную; JPA Buddy не требуется для запуска.
