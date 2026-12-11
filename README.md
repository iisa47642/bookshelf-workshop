# Книжная полка

Аня берёт последнего «Хоббита». Ира подписывается на возврат и видит уведомление, когда Аня приносит книгу обратно. В `main` уже работают каталог, выдача и возврат. На занятиях ты свяжешь полку со вторым сервисом через Kafka и напишешь фоновую публикацию через JobRunr.

**[Текущий практикум — оглавление и задания](docs/specs/README.md)**

## Как открыть проект в IntelliJ IDEA

1. Установи JDK 21 и запусти Docker с Compose. На новом ноутбуке выполни `git clone https://github.com/iisa47642/bookshelf-workshop.git`. В существующей копии на ветке `main` выполни `git pull --ff-only origin main`.
2. Открой корневой `pom.xml` как Maven-проект. Выбери **Project SDK → JDK 21**. Во вкладке **Maven** нажми **+** и добавь `shelf-notify/pom.xml`. IDEA сама распознает `src/main/java` в каждом Maven-модуле.
3. Для запуска текущего стенда из корня выполни `docker compose -f compose.yaml -f compose.kafka.yaml up -d --wait`. Готовность трёх контейнеров покажет та же команда с `ps` вместо `up -d --wait`.
4. Запусти конфигурации **Bookshelf** и **Shelf Notify**. Открой `http://localhost:8080/actuator/health` и `http://localhost:8081/actuator/health`. В обоих ответах должно быть `"status":"UP"`. В задании 5 конфигурация **Bookshelf Publisher** запускает полку с фоновым обработчиком.
5. Если хочешь начать с первого упражнения без Kafka, в задании 0 есть самостоятельный запуск только полки и PostgreSQL. [Задание по Docker](docs/specs/00-docker.md)

В терминале macOS/Linux для полки можно использовать `./mvnw spring-boot:run`, для сервиса уведомлений — `./mvnw -f shelf-notify/pom.xml spring-boot:run`. В PowerShell замени `./mvnw` на `.\mvnw.cmd`. По окончании занятий останови Java-процессы и выполни `docker compose -f compose.yaml -f compose.kafka.yaml down`. Именованные тома сохранят учебные данные.

[Архив первого курса и прежнего плана на месяц](docs/archive/README.md)
