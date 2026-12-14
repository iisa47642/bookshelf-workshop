# Как проверить работу на своей книжной полке

Открой в IDEA файл нужного занятия. Слева от каждого запроса есть зелёная стрелка. Нажми её и дождись ответа в нижней части окна. Запросы с номерами выполняй сверху вниз. IDEA запомнит номера, которые выдали твои приложения, и подставит их в следующие запросы.

| Когда ты проверяешь | Какой файл открыть | Какие действия выполнить |
| --- | --- | --- |
| Задание 1 или 4 | [Возврат книги](../kafka-week/lab/returns.http) | Добавить книгу, выдать, вернуть, проверить остаток. |
| Задание 2 | [Подписки Иры и Олега](../kafka-week/lab/subscriptions.http) | Взять книгу с полки, оформить две просьбы, отменить одну. |
| Задания 3 и 5 | [Вся история](../kafka-week/scenario.http) | От выдачи книги до просмотра двух лент. |

## Что запустить

Оставь одновременно запущенными две программы. Для заданий 1–4 это **Bookshelf** и **Shelf Notify**. В задании 5 останови **Bookshelf** и вместо него запусти **Bookshelf Publisher**. Он открывает ту же полку и дополнительно отправляет сохранённые возвраты. [Первый запуск](../../README.md)

## Как понимать ответы

- **200** — получилось. Для списка посмотри на данные в ответе.
- **201** — добавлена новая запись. Посмотри, какой `id` она получила.
- **204** — действие выполнено. Например, Олег отменил подписку.
- **400** — проверь переданные данные. Отсутствующее имя или номер книги могут дать такой ответ.
- **404** — нет записи с таким номером или этот адрес ещё не появился в программе.
- **409** — просьба противоречит текущему состоянию. Например, Ира уже ждёт эту книгу.

Если увидишь `UnsupportedOperationException: TODO …`, в журнале уже есть номер шага. Открой соответствующий метод, замени учебное исключение своим кодом и перезапусти приложение.

## Как посмотреть, что полка запомнила

В задании 4 тебе понадобится узнать, какие книги уже приняли, а какие сообщения ещё ждут отправки. В IDEA открой **Database → + → Data Source → PostgreSQL**. Можно использовать и тот клиент, в котором вы смотрели книги на прошлой неделе. Хост для обеих баз — `localhost`.

| Где смотришь | Порт | База | Пользователь | Пароль |
| --- | --- | --- | --- | --- |
| Книги, выдачи и ожидающие возвраты | `55432` | `bookshelf` | `bookshelf` | `bookshelf` |
| Просьбы читателей и их лента | `55433` | `shelf_notify` | `notify` | `notify` |

Открой таблицу `outbox_events` в базе полки. Найди номер своей выдачи в `loan_id`. Пустое `sent_at` значит, что полка пока не отметила сообщение как отправленное. Время в этом поле появляется после ответа Kafka.

<details>
<summary>Если в IDEA нет стрелки запуска HTTP-запросов</summary>

В любом клиенте запросов из файла `.http` нужны метод, адрес и текст между фигурными скобками. Для запросов с телом добавь заголовок `Content-Type: application/json`. Полка работает на `http://localhost:8080`, подписки и лента — на `http://localhost:8081`. Возьми номер из ответа предыдущего шага и подставь его вместо значения в двойных фигурных скобках.

На macOS и Linux подойдёт `curl`. В примере ниже замени 7 на настоящий номер книги из первого ответа, а 41 — на номер выдачи из второго.

```sh
curl -i http://localhost:8080/api/books -H 'Content-Type: application/json' -d '{"title":"Хоббит","copies":1}'
curl -i http://localhost:8080/api/loans -H 'Content-Type: application/json' -d '{"bookId":7,"borrower":"Аня"}'
curl -i http://localhost:8081/api/subscriptions -H 'Content-Type: application/json' -d '{"bookId":7,"readerCode":"ira"}'
curl -i -X POST http://localhost:8080/api/loans/41/return
curl -i 'http://localhost:8081/api/notifications?readerCode=ira'
```

В PowerShell можно передавать номера между запросами через переменные. Запускай по одной строке. Строка подписки понадобится после задания 2, а чтение ленты — после задания 3.

```powershell
$book = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/books' -ContentType 'application/json; charset=utf-8' -Body (@{title='Хоббит'; copies=1} | ConvertTo-Json)
$loan = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/loans' -ContentType 'application/json; charset=utf-8' -Body (@{bookId=$book.id; borrower='Аня'} | ConvertTo-Json)
Invoke-RestMethod -Method Post -Uri 'http://localhost:8081/api/subscriptions' -ContentType 'application/json; charset=utf-8' -Body (@{bookId=$book.id; readerCode='ira'} | ConvertTo-Json)
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/loans/$($loan.id)/return"
Invoke-RestMethod -Uri 'http://localhost:8081/api/notifications?readerCode=ira'
```

</details>

[К списку заданий](README.md)
