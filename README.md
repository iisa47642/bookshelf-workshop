# Книжная полка

Библиотекарь уже может поставить книгу на полку, выдать её и принять обратно. Теперь он хочет исправлять ошибки в каталоге, различать читателей с одинаковыми именами и советовать книги по отзывам.

**[Пять заданий по CRUD](docs/specs/README.md)** · [Начать с исправления названия](docs/specs/01-catalog.md)

## Запуск в IntelliJ IDEA

Для этих заданий нужны **Bookshelf** и его база PostgreSQL. Весь код занятий лежит в корневом проекте.

1. Открой проект и обнови `main` через **Git → Pull**. Если скачиваешь впервые, выбери **Get from VCS** и укажи `https://github.com/iisa47642/bookshelf-workshop.git`.
2. Открой корневой `pom.xml` как Maven-проект, выбери JDK 21 и дождись импорта.
3. Запусти Docker Desktop. В терминале IDEA из папки с корневым `pom.xml` выполни одну команду для базы.

```sh
docker compose up -d --wait postgres
```

4. Выбери конфигурацию **Bookshelf** и нажми **Run**. Можно также запустить метод `main` в [BookshelfApplication](src/main/java/dev/bookshelf/BookshelfApplication.java). Открой `http://localhost:8080/api/books`. Если на полке ещё нет книг, увидишь `[]`.
5. Открой [первое задание](docs/specs/01-catalog.md) и его [запросы](docs/specs/requests/01-catalog.http). Задания выполняй в своей ветке. Если начинаешь новую, создай её от обновлённого `main`.

В конце занятия останови **Bookshelf** кнопкой **Stop**. Команда `docker compose stop postgres` остановит базу и сохранит книги до следующего раза.

[Как работать с запросами](docs/specs/manual.md) · [Архив занятий](docs/archive/README.md)
