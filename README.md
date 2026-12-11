# Книжная полка

На общей полке стоят два экземпляра «Хоббита». Аня берёт один на две недели. Олег открывает каталог и видит, что второй ещё свободен. Когда Аня вернёт книгу, на полке снова будет два экземпляра. На занятиях ты напишешь HTTP-сервис, который ведёт этот учёт.

В основной ветке `main` уже есть ваша реализация первых пяти заданий и следующий практикум. Сначала ты запустишь Docker и Kafka, затем напишешь сервис подписок и настроишь публикацию возвратов через JobRunr. [Начать практикум «Сообщи, когда вернут книгу»](docs/kafka-week/README.md)

Ветка `solution` и пять Git-меток содержат эталоны кода базового курса.

Стажёру удобно начать с [оглавления ТЗ по занятиям](docs/specs/README.md). На каждый блок есть отдельный файл с требованиями, примером и проверкой.

## Первый запуск в IntelliJ IDEA

Понадобятся JDK 21, IntelliJ IDEA, Git и запущенный Docker с Compose v2 или новее. Для первой загрузки библиотек и образа нужен интернет. Maven уже указан в Wrapper. Учётные записи для запросов к сервису создавать не нужно.

1. Склонируй проект командой `git clone https://github.com/iisa47642/bookshelf-workshop.git`. Если уже работаешь в `main`, выполни в папке проекта `git pull --ff-only origin main`. В IDEA выбери **File → Open**, открой корневой `pom.xml` и дождись окончания синхронизации Maven. Если IDEA предлагает **Load Maven Project**, нажми эту кнопку.
2. В **File → Project Structure → Project SDK** выбери **JDK 21**. Если его ещё нет, нажми **Download JDK** и выбери версию 21. В настройках Maven можно выбрать **Use Maven wrapper**. Для команд в терминале `java -version` тоже должна показывать 21.
3. Открой терминал IDEA в папке с `pom.xml` и выполни `docker compose up -d --wait`. PostgreSQL готовится несколько секунд. Команда `docker compose ps` покажет `healthy`.
4. В списке конфигураций справа сверху выбери **Bookshelf** и нажми **Run** или **Debug**. Это обычная Java Application, сохранённая в `.run/Bookshelf.run.xml`. Точка входа — метод `main` в `BookshelfApplication`. Его также можно запустить зелёной стрелкой в редакторе.
5. Открой в браузере [проверку состояния](http://localhost:8080/actuator/health). Найди в ответе поле `"status":"UP"`. Запрос `GET /api/books` возвращает каталог.

Если IDEA не распознала Maven, открой контекстное меню `pom.xml` и выбери **Add as Maven Project** или выполни **Reload All Maven Projects** в окне Maven. Конфигурация использует модуль `bookshelf`. Если при импорте IDE дала ему другое имя, выбери импортированный модуль в **Run → Edit Configurations → Bookshelf**.

## Запуск из терминала

| Действие | macOS / Linux | Windows PowerShell |
| --- | --- | --- |
| Запустить сервис после старта PostgreSQL | `./mvnw spring-boot:run` | `.\mvnw.cmd spring-boot:run` |
| Проверить окружение и связь с БД | `./mvnw test` | `.\mvnw.cmd test` |
| Проверить одно задание | `./mvnw -Dtest=FirstRequestIT test` | `.\mvnw.cmd "-Dtest=FirstRequestIT" test` |
| Собрать приложение и проверить весь курс | `./mvnw clean verify` | `.\mvnw.cmd clean verify` |

`test` запускает `BootTest` даже на пустом проекте. `verify` дополнительно запускает все учебные проверки `*IT`. В начале курса они красные, в готовом решении — зелёные. Тесты поднимают собственный временный PostgreSQL через Testcontainers. Для них достаточно работающего Docker. Данные в учебной базе сохраняются.

Останови приложение кнопкой **Stop** в IDEA или `Ctrl+C` в терминале. Команда `docker compose down` остановит учебную базу и сохранит её данные для следующего занятия.

## Первое занятие базового курса с нуля

Если хочешь самостоятельно повторить первые пять заданий, создай ветку от исходной заготовки командой `git switch -c practice 0a39e1c`. После первого задания запусти `FirstRequestIT` зелёной стрелкой рядом с именем тестового класса. Поставь точку останова в контроллере и открой каталог в браузере.

- [Подсказки к реализации базовых заданий](docs/exercises.md)
- [Запросы для ручной проверки](requests.http)
- [План на следующие четыре недели](docs/month.md)
- [Разбор для наставника](docs/mentor.md)

Чтобы открыть эталон рядом и сохранить свои правки в текущей папке, выполни `git worktree add ../bookshelf-solution solution`. В новой папке открой `pom.xml`. Чтобы запустить эталон со своей чистой базой, останови первое приложение и выполни `docker compose down` в первой папке. Затем выполни `docker compose up -d --wait` в новой. У каждой папки будет свой том с данными, а оба проекта смогут по очереди использовать одни и те же порты. Перечень меток покажет `git tag --list 'step-*'`. Например, `git diff step-01-web step-02-catalog -- src/main` покажет реализацию одного задания.

## Первый POST без HTTP-клиента IDEA

После задания 2 отправь запрос из терминала. Запомни число в поле `id` ответа и открой `/api/books/<id>` в браузере.

macOS или Linux

```sh
curl -i http://localhost:8080/api/books -H 'Content-Type: application/json' -d '{"title":"Хоббит","copies":2}'
```

Windows PowerShell

```powershell
$body = @{title='Хоббит'; copies=2} | ConvertTo-Json
$book = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/books' -ContentType 'application/json; charset=utf-8' -Body $body
Invoke-RestMethod -Uri "http://localhost:8080/api/books/$($book.id)"
```

Остальные методы, пути и тела запросов собраны в [requests.http](requests.http). В HTTP-клиенте IDEA идентификаторы подставляются из предыдущих ответов. В терминале подставь их вручную.

## Подключение к PostgreSQL

Из терминала проекта выполни `docker compose exec postgres psql -U bookshelf -d bookshelf`. В psql команда `\dt` выводит таблицы, `\q` завершает сеанс. В IDEA или другом клиенте используй хост `127.0.0.1`, порт `55432`, базу, имя пользователя и пароль `bookshelf`. HTTP-сервис и порт PostgreSQL привязаны к этому ноутбуку.

Если порт занят, задай `BOOKSHELF_DB_PORT`, например `55433`, и для Compose, и в **Environment variables** конфигурации Bookshelf. В терминале это `export BOOKSHELF_DB_PORT=55433` для macOS/Linux или `$env:BOOKSHELF_DB_PORT='55433'` для PowerShell. Затем снова выполни `docker compose up -d --wait`. Порт HTTP меняется через `BOOKSHELF_HTTP_PORT` в той же конфигурации.

Стек проекта — Java 21, Spring Boot 4.2.0, Maven 3.9.16, PostgreSQL 16, Spring MVC, Spring Data JDBC и Liquibase. Версии библиотек согласует родительский POM Spring Boot. [Требования Spring Boot](https://docs.spring.io/spring-boot/system-requirements.html) · [Maven Wrapper](https://maven.apache.org/tools/wrapper/) · [Конфигурация Java Application в IDEA](https://www.jetbrains.com/help/idea/run-debug-configuration-java-application.html)
