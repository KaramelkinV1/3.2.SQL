# Домашнее задание к занятию «3.2. SQL». Задача №1 — «Скоро дедлайн»

Проект автотестов на Java 11 с использованием Selenide, JUnit 5, Apache DBUtils и MySQL 8.

## Состав проекта

- `docker-compose.yml` — запуск MySQL 8 с базой `app`, пользователем `app` и паролем `pass`.
- `schema.sql` — схема базы данных, монтируется в `/docker-entrypoint-initdb.d`.
- `artifacts/app-deadline.jar` — тестируемое приложение (SUT).
- `src/test/java/ru/netology/data/DataHelper.java` — тестовые данные.
- `src/test/java/ru/netology/data/SQLHelper.java` — работа с БД через Apache DBUtils.
- `src/test/java/ru/netology/page/*` — Page Objects (`LoginPage`, `VerificationPage`, `DashboardPage`).
- `src/test/java/ru/netology/test/LoginTest.java` — автотесты входа.
- `BUGS.md` — описание найденного бага SUT.

## Запуск

1. Запустить Docker Desktop и поднять базу данных:

   ```bash
   docker compose up -d
   ```

2. Дождаться готовности MySQL (при первом запуске выполняется `schema.sql`) и запустить SUT:

   ```bash
   java -jar artifacts/app-deadline.jar
   ```

   Параметры подключения по умолчанию совпадают с `docker-compose.yml`
   (`jdbc:mysql://localhost:3306/app`, `app` / `pass`). При необходимости их можно
   переопределить переменными окружения `DB_URL`, `DB_USER`, `DB_PASS`.

3. Запустить автотесты:

   ```bash
   ./gradlew test
   ```

   На Windows:

   ```bash
   gradlew.bat test
   ```

## Особенности

- SUT при старте вставляет демо-данных (`vasya`, `petya` и карты). При повторном
  запуске SUT на непустой базе возникают ошибки ограничений уникальности.
  Поэтому после тестов база очищается (`SQLHelper.cleanDatabase()`), чтобы SUT
  можно было перезапустить без пересоздания контейнера. Если база уже содержит
  данные и нужно начать с чистого листа, выполните:

  ```bash
  docker compose down -v
  docker compose up -d
  ```

  После выполнения тестов база также очищается, поэтому перед повторным
  прогоном тестов SUT нужно перезапустить.

- Код подтверждения читается из таблицы `auth_codes` после успешного входа
  (см. `SQLHelper.getVerificationCode(login)`).

## Известный баг SUT

`app-deadline.jar` не блокирует пользователя после трёх неверных попыток ввода
пароля: статус в таблице `users` остаётся `active`, а сообщение о блокировке
не появляется. Тест `shouldBlockUserAfterThreeInvalidPasswordAttempts` в
`LoginTest` включён в сборку и падает, пока дефект SUT не исправлен.
После исправления приложения тест должен проходить. Подробное описание
для issue — в `BUGS.md`. Репорт: [#1](https://github.com/KaramelkinV1/3.2.SQL/issues/1).
