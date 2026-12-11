# 5. Публиковать события по расписанию JobRunr

**Задача.** После возврата у полки есть строка `LoanReturned` с пустым `sent_at`. Раз в минуту отдельный поток должен взять такую строку и доставить её в Kafka. Пользователь, вернувший книгу, уже получил свой HTTP-ответ.

**JobRunr** — библиотека фоновых заданий. Она запоминает расписание в PostgreSQL и по нему ставит в очередь конкретные выполнения. В панели видно, как выполнение переходит из `ENQUEUED` («ждёт») в `PROCESSING` («в работе»), затем в `SUCCEEDED` («успешно»). Исключение попадает в историю попыток. Таблица нашей полки `outbox_events` хранит сами факты, а служебные таблицы JobRunr — расписание и результаты выполнения методов.

## Где работать

| Что готово / метка | Файл и метод | Что он делает |
| --- | --- | --- |
| Готово | [OutboxPublishJob.publishPending](../../src/main/java/dev/bookshelf/jobs/OutboxPublishJob.java) | Публичный вход JobRunr. Стабильный `id` расписания и `PT1M` задают запуск раз в минуту. |
| `TODO 5.1` | [OutboxRepository.findPending и markSent](../../src/main/java/dev/bookshelf/outbox/OutboxRepository.java) | Прочитай партию строк. Отметь отправленной одну подтверждённую запись. |
| Готово | [LoanEventSender.send](../../src/main/java/dev/bookshelf/outbox/LoanEventSender.java) | Формирует строковый ключ, превращает Java-record в JSON и ждёт подтверждения от Kafka. |
| `TODO 5.2` | [OutboxPublisher.publishBatch](../../src/main/java/dev/bookshelf/outbox/OutboxPublisher.java) | Свяжи остальные методы в правильном порядке. |
| Готово | [Профиль publisher](../../src/main/resources/application-publisher.properties) и [конфигурация Bookshelf Publisher](<../../.run/Bookshelf Publisher.run.xml>) | Включают фоновый поток и панель на порту 8000. |

```mermaid
sequenceDiagram
    participant J as JobRunr
    participant P as OutboxPublisher
    participant DB as БД полки
    participant K as Kafka
    J->>P: publishBatch()
    P->>DB: Найти до 20 ожидающих фактов
    P->>K: Отправить ключ и JSON
    alt Брокер подтвердил
        K-->>P: Партиция и offset
        P->>DB: Поставить sent_at
    else Ошибка или истёк тайм-аут
        P-->>J: Исключение
        Note over DB: sent_at остаётся NULL
    end
```

## 5.1. Прочитай из PostgreSQL то, что вернул сервис

В `findPending(int limit)` поставь следующую выборку.

```sql
SELECT event_id, type, loan_id, book_id, occurred_at
FROM outbox_events WHERE sent_at IS NULL
ORDER BY occurred_at, event_id LIMIT :limit
```

Передай `limit` как параметр. Построй `LoanEvent` из **значений строки**. Вот образец преобразования результата JDBC, который можно поставить после `.param("limit", limit)`. Импортируй `UUID` и `java.time.OffsetDateTime`.

```java
.query((row, rowNumber) -> new LoanEvent(
        row.getObject("event_id", UUID.class), row.getString("type"),
        row.getLong("loan_id"), row.getLong("book_id"),
        row.getObject("occurred_at", OffsetDateTime.class).toInstant()))
.list()
```

В `markSent(UUID eventId)` выполни `UPDATE outbox_events SET sent_at = now() WHERE event_id = :id AND sent_at IS NULL`. Здесь особенно важно условие по одному UUID.

## 5.2. Вызови отправителя и дождись ответа

Открой `LoanEventSender.send`, поставь breakpoint на `kafka.send(...)`. Метод получает топик `bookshelf.loans.v1`, ключ `Long.toString(event.loanId())` и JSON `json.writeValueAsString(event)`. Метод `send` библиотеки сначала возвращает объект ожидания (`future`). Вызов `get(10, TimeUnit.SECONDS)` получает фактическое подтверждение либо исключение. В логе успешной попытки есть `eventId`, `partition` и `offset`.

Теперь заполни `publishBatch`. В цикле `for (LoanEvent event : outbox.findPending(20))` сначала вызови `sender.send(event)`, затем `outbox.markSent(event.eventId())`. Если `send` выбросил ошибку, она должна выйти из `publishBatch`, а строка — попасть в следующую выборку. Транзакции нужны внутри коротких изменений в PostgreSQL. Сам цикл должен дождаться ответа сети вне транзакции БД. Для занятия достаточно одного процесса издателя.

**Почему возможен дубль.** Kafka могла принять сообщение, а приложение — остановиться перед `markSent`. После перезапуска оно отправит ту же строку с тем же `eventId`. Получатель из задания 3 уже умеет безопасно принять её второй раз.

## Запусти именно эту задачу

Зависимости Spring Kafka и JobRunr уже добавлены в корневой `pom.xml`. Останови обычный **Bookshelf** и вместо него запусти **Bookshelf Publisher**. Оба используют порт 8080. Второй включает Spring-профиль `publisher`, при котором регистрируется `OutboxPublishJob`. Из терминала можно выполнить `./mvnw "-Dspring-boot.run.profiles=publisher" spring-boot:run`. **Shelf Notify** с включённым listener работает рядом на 8081.

Открой `http://localhost:8000`. В **Recurring Jobs** найди `publish-loan-events`, посмотри очередное выполнение или запусти его из панели. Для паузы между проходами останови полку с профилем. Для работы по расписанию оставь её запущенной хотя бы на один интервал.

## Проверь весь путь руками

Выполни [сценарий в IDEA](../kafka-week/scenario.http). Возьми UUID из outbox. В кластере и ленте должен встретиться тот же UUID.

| Опыт | Действия | Что ожидаем |
| --- | --- | --- |
| Обычный возврат | Создай книгу, выдай Ане, подпиши Иру, верни книгу, дождись задания. | Остаток 1, `sent_at` заполнено, Ира видит одну запись для этой выдачи. |
| Брокер выключен | Перед возвратом новой книги выполни `docker compose -f compose.yaml -f compose.kafka.yaml stop kafka`. Верни книгу. Затем выполни ту же команду с `start kafka`. | Возврат проходит. Во время сбоя `sent_at` пусто. После восстановления отметка и уведомление появляются. |
| Получатель выключен | После создания подписки останови **Shelf Notify**. Верни книгу, дождись отправки, затем запусти **Shelf Notify**. | Полка уже заполнила `sent_at`. После старта группа догоняет журнал и Ира видит одну запись. |
| Повтор издателя | В учебной БД для одного своего отправленного события выполни `UPDATE outbox_events SET sent_at = NULL WHERE event_id = 'ТВОЙ_UUID';` и дождись задачи. | Offset у копии новый, UUID прежний. Одна строка в `processed_events` и одно уведомление для Иры. |
| Рестарт JobRunr | Останови и верни **Bookshelf Publisher** на той же БД. | В панели одно расписание. Ожидающий факт будет отправлен. |

Если в панели зелёное выполнение, а лента пуста, проверь у нужной строки `sent_at`, затем посмотри позицию группы и время оформления подписки. [Разбор с командами Kafka](06-recovery.md)
