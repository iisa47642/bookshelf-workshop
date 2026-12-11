# Как вручную проверить результат

**Сначала выбери способ отправить HTTP-запрос.** В IDEA открой файл `.http` и нажми зелёную стрелку слева от нужного запроса. В нижней панели будут код ответа и JSON. Строки `> {% … %}` в учебном файле запоминают сгенерированный номер для следующего запроса. Если HTTP Client в твоей редакции IDEA недоступен, можно использовать терминал.

**Пример для подписки** после выполнения задания 2. Приложение `Shelf Notify` запущено на порту 8081. При первом обращении для новой пары жди `201`. Скопируй число из поля `id`.

В терминале macOS или Linux выполни две команды.

```sh
curl -i http://localhost:8081/api/subscriptions -H 'Content-Type: application/json' -d '{"readerCode":"ira","bookId":7}'
curl -i 'http://localhost:8081/api/notifications?readerCode=ira'
```

В PowerShell для тех же действий выполни следующие команды.

```powershell
$body = @{readerCode='ira'; bookId=7} | ConvertTo-Json
$sub = Invoke-RestMethod -Method Post -Uri 'http://localhost:8081/api/subscriptions' -ContentType 'application/json; charset=utf-8' -Body $body
$sub
Invoke-RestMethod -Uri 'http://localhost:8081/api/notifications?readerCode=ira'
```

Лента появится на шаге 3.6. Если `/actuator/health` отвечает `UP`, а запрос к нужному адресу даёт `404`, проверь регистрацию контроллера и путь. Если в журнале встретилось `UnsupportedOperationException: TODO …`, открой указанный Java-метод. Вызов уже дошёл до заготовки. [Как найти причину по симптому](spring.md)

## Выдать и вернуть книгу из терминала

Сначала создай книгу и выпиши её `id`. В следующем запросе подставь этот номер вместо 7. Из ответа на выдачу возьми отдельный номер `id` и подставь его вместо 41 в путь возврата. Команды для macOS/Linux показаны ниже.

```sh
curl -i http://localhost:8080/api/books -H 'Content-Type: application/json' -d '{"title":"Хоббит","copies":1}'
curl -i http://localhost:8080/api/loans -H 'Content-Type: application/json' -d '{"bookId":7,"borrower":"Аня"}'
curl -i -X POST http://localhost:8080/api/loans/41/return
curl -i http://localhost:8080/api/books/7
```

В PowerShell можно передавать номера из самих ответов. На шаге 5 перед `/return` успей оформить подписку на `$book.id` и дождись ответа `201`.

```powershell
$book = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/books' -ContentType 'application/json; charset=utf-8' -Body (@{title='Хоббит'; copies=1} | ConvertTo-Json)
$loan = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/loans' -ContentType 'application/json; charset=utf-8' -Body (@{bookId=$book.id; borrower='Аня'} | ConvertTo-Json)
Invoke-WebRequest -Method Post -Uri "http://localhost:8080/api/loans/$($loan.id)/return"
Invoke-RestMethod -Uri "http://localhost:8080/api/books/$($book.id)"
```

**Как открыть PostgreSQL.** Выполняй команды из корня Git-проекта. Первая открывает базу полки на сервисе `postgres`. Вторая открывает базу уведомлений на `notify-db`. Оказавшись в psql, вставь SQL из задания и заверши его точкой с запятой. Команда `\q` возвращает в обычный терминал.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec postgres psql -U bookshelf -d bookshelf
docker compose -f compose.yaml -f compose.kafka.yaml exec notify-db psql -U notify -d shelf_notify
```

**Что показать на разборе.** Для подписки — HTTP-ответ и строку в `subscriptions`. Для возврата — номер выдачи, остаток книги и строку `outbox_events`. Для доставки — одинаковый `eventId` в outbox, сообщении Kafka и ленте. Для повтора — две записи Kafka и одно уведомление. [Запросы подписки](../kafka-week/lab/subscriptions.http) · [Сквозной сценарий](../kafka-week/scenario.http) · [Оглавление](README.md)
