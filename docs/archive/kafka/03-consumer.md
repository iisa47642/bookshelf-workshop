# 3. Показать Ире, что книгу вернули

Книга вернулась на полку. Ира ждала её со вчерашнего дня. Олег тоже ждал, но успел отменить просьбу. Теперь во второй программе нужно показать уведомление только Ире.

## Что должно получиться

- Ира открывает свою ленту и видит одну запись о возврате.
- У Олега этой записи нет. Читатель, который ждёт другую книгу, тоже ничего не получает.
- Если сообщение пришло с опозданием, проверь, кто уже ждал книгу в момент возврата. Тот, кто подписался позже, ждёт следующего возврата.
- Одна просьба срабатывает один раз. Чтобы снова ждать книгу, Ира оформляет новую подписку.

```mermaid
flowchart TD
    K["Полка сообщила о возврате"] --> A{"Уже получали это сообщение?"}
    A -->|"да"| R["Завершить без повтора"]
    A -->|"нет"| B["Посмотреть, кто ждал именно эту книгу"]
    B --> I["Ира ждала → добавить запись"]
    B --> O["Олег отменил просьбу → пропустить"]
```

## Пример с книгами

В 10:00 Ира подписалась. В 12:00 Аня вернула книгу. В 12:01 на неё подписалась Лена. Даже если программа обработала возврат только в 12:02, уведомление положено Ире. Для Лены это уже прошлое событие.

## Где работать

Открой **Shelf Notify**. В задании 1 ты уже увидел сообщение в консоли. Теперь твой код должен решить, кому его показать.

**3.1. Запомни, что уже обработано.** В одной таблице храни полученные возвраты, в другой — уведомления читателей. Если одну книгу ждали пять человек, получится один возврат и пять уведомлений. [Новые таблицы](../../../shelf-notify/src/main/resources/db/changelog/002-notifications.sql) · [Список изменений](../../../shelf-notify/src/main/resources/db/changelog/master.yaml) · [ProcessedEvent](../../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/ProcessedEvent.java) · [Notification](../../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/Notification.java)

**3.2. Прочитай сообщение.** Преврати текст из Kafka в объект. Проверь номера книги и выдачи, время, вид события и его уникальный номер. [LoanEventDecoder.decode](../../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEventDecoder.java) · [Поля сообщения](../../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEvent.java)

**3.3. Отличи повтор.** Сохрани номер события. Если уже получал его, заверши обработку. [ProcessedEventRepository.registerIfNew](../../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/ProcessedEventRepository.java)

**3.4. Выбери читателей.** Найди действующие просьбы по этой книге, оформленные до возврата или в момент возврата. Отметь их выполненными и добавь уведомления. Отдельно научись читать записи одного человека. [NotificationRepository](../../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/NotificationRepository.java)

**3.5. Соедини эти действия.** Вызови из `onMessage` свой метод `decode`. Для возврата передай результат в `apply`. Там регистрация события и создание уведомлений должны либо пройти вместе, либо вместе отмениться. Иначе при сбое Ира останется без сообщения, а программа уже будет считать его обработанным. [LoanEventListener](../../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEventListener.java) · [ReturnNotificationService](../../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/ReturnNotificationService.java)

**3.6. Покажи результат Ире.** Добавь `GET /api/notifications?readerCode=ira`. Верни список её уведомлений по возрастанию номера. Для нового читателя ответ — `200` и `[]`. [NotificationController](../../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/NotificationController.java) · [NotificationService](../../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/NotificationService.java)

<details>
<summary>Как описать две таблицы и связать их с Java</summary>

Подключи второй SQL-файл через `include` после таблицы подписок. Добавь свой changeset. Все поля обязательны.

| Таблица | Какие поля нужны |
| --- | --- |
| `processed_events` | `event_id uuid primary key`, `loan_id bigint`, `book_id bigint`, `occurred_at timestamptz` |
| `notifications` | Автоматический `id bigint`, уникальный `subscription_id bigint` со ссылкой на `subscriptions.id`, `event_id uuid` со ссылкой на `processed_events.event_id`, `created_at timestamptz default now()` |

Обе сущности — обычные Java-классы. У `ProcessedEvent` ключ типа `UUID`, у `Notification` — `Long`. Время в Java удобно хранить в `Instant`. Сам добавь конструкторы, геттеры, привязку к таблицам и ключам. В каждом интерфейсе подключи `CrudRepository` своей сущности. [Памятка по Spring Data JDBC](spring.md)

</details>

<details>
<summary>Как получить поля из текста Kafka</summary>

В `LoanEventDecoder` передай через конструктор `tools.jackson.databind.ObjectMapper`. Его метод `readValue` принимает строку и тип `LoanEvent.class`. Проверь, что ключ совпадает с номером выдачи, оба номера больше нуля, а `eventId` и `occurredAt` заполнены. Вид `LoanReturned` означает возврат. Отдельный вид `LoanBorrowed` означает выдачу. Он не даёт повода уведомлять Иру.

Если текст невозможно прочитать или обязательные данные отсутствуют, подойдёт [InvalidLoanEventException](../../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/InvalidLoanEventException.java). Что делать с такой ошибкой, можно разобрать после основного сценария.

</details>

<details>
<summary>Как не создать второе уведомление и прочитать ленту</summary>

В `registerIfNew` вставь четыре поля возврата. Номер факта пришёл от полки. Защити повтор вставки через `ON CONFLICT (event_id) DO NOTHING`. При результате 1 строка новая. При 0 обработку можно закончить.

В `notifyWaiting` измени на `NOTIFIED` только подписки с нужным `book_id`, статусом `ACTIVE` и `created_at <= :occurredAt`. Через `RETURNING id` получи номера изменённых строк. Их можно использовать в том же SQL через `WITH matched AS (…)` и последующий `INSERT … SELECT` из `matched`. Оба изменяющих запроса возвращают число строк. Общая транзакция нужна на `apply`.

В `findForReader` соедини уведомления с подписками по `subscription_id`, а с возвратами — по `event_id`. Отбери нужный `reader_code`. Для [ответа читателю](../../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/NotificationView.java) выбери номер уведомления, `book_id`, `loan_id` и `event_id`. Для чтения результата используй `@Query`. Укажи SQL у обоих методов до перезапуска.

</details>

## Как проверить

1. Открой [историю Ани, Иры и Олега](requests/scenario.http). Выполни запросы 1–5. Книга у Ани, Ира ждёт её, Олег передумал.
2. Выполни запрос 6 «Вернуть». Дождись сообщения в окне **Shelf Notify**.
3. Открой ленты запросами 7 и 8. Смотри на номер именно этой выдачи. У Иры одна новая строка, у Олега такой строки нет.
4. Повтори 6 и 7. У Иры остаётся одна запись об этой выдаче. Старые уведомления о других выдачах в ленте сохраняются.

[Дальше — сохранить возврат, даже если связь прервалась](04-return-outbox.md)
