# 0. Запустить книжную полку на своём ноутбуке

К первому занятию тебе нужен работающий сервер и PostgreSQL. Первый запрос проверит, что они доступны. Каталог для книг появится в следующем задании.

## Что сделать

1. Для этого базового занятия создай ветку от заготовки командой `git switch -c practice 0a39e1c`. Открой `pom.xml` как Maven-проект в IntelliJ IDEA, выбери JDK 21 и дождись импорта.
2. Из папки с `pom.xml` подними учебную базу командой `docker compose up -d --wait`. Запусти конфигурацию **Bookshelf**. Подробные шаги и команды для Windows есть в [инструкции по запуску](../../README.md).
3. Найди вызов `SpringApplication.run` и настройку `spring.datasource.url`. Проследи, к какой базе подключится сервер, когда позже придёт запрос на добавление «Хоббита».

## Пример с книгами

Аня впервые открывает полку. `GET /actuator/health` уже отвечает `200`, в JSON есть поле `"status":"UP"`. На этой стадии `GET /api/books` отвечает `404`. По этой разнице можно увидеть, что сервер запущен, а маршрут каталога ещё предстоит написать.

## Как проверить

- Выполни `docker compose ps`. У сервиса `postgres` должен быть статус `healthy`.
- Открой `http://localhost:8080/actuator/health` в браузере. Затем зайди в базу командой `docker compose exec postgres psql -U bookshelf -d bookshelf` и выполни `SELECT current_database();`. Ожидаемое имя — `bookshelf`. Команда `\q` закрывает psql.
- Запусти `./mvnw test` или тест из IDEA. Он проверит HTTP-ответ и выполнит `SELECT version()` в отдельном тестовом PostgreSQL. [BootTest](../../src/test/java/dev/bookshelf/BootTest.java)
