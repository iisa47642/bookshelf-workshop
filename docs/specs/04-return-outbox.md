# 4. Сохранить возврат и событие одной транзакцией

Аня вернула книгу. Полка должна сразу показать свободный экземпляр и запомнить, что потребуется сообщить Ире. Даже пока Kafka выключена, эта операция может завершиться успешно. Здесь ты работаешь в корневом приложении **Bookshelf**.

## Где работать

| Метка | Открой файл | Задача |
| --- | --- | --- |
| `4.1` | [003-outbox.sql](../../src/main/resources/db/changelog/scripts/003-outbox.sql), [master.yaml полки](../../src/main/resources/db/changelog/master.yaml) | Создать таблицу `outbox_events` в базе `bookshelf`. |
| `4.2` | [OutboxRepository.append](../../src/main/java/dev/bookshelf/outbox/OutboxRepository.java) | Сохранить один сформированный объект `LoanEvent`. |
| `4.3` | [LoanRepository.giveBack](../../src/main/java/dev/bookshelf/loan/LoanRepository.java) | Закрыть только открытую выдачу. Вернуть число изменённых строк. |
| `4.4` | [LoanService.giveBack](../../src/main/java/dev/bookshelf/loan/LoanService.java) | Соединить закрытие выдачи, пополнение остатка и запись outbox в одну операцию. |

```mermaid
flowchart TD
    A["POST /api/loans/41/return"] --> B{"Выдача существует?"}
    B -->|"нет"| M["404"]
    B -->|"да"| C["UPDATE только открытой выдачи"]
    C -->|"0 строк"| D["Уже возвращена · 200"]
    C -->|"1 строка"| E["Увеличить остаток"]
    E --> F["INSERT LoanReturned в outbox"]
    F --> G["COMMIT · 200"]
```

Сейчас `giveBack` обновляет дату по одному `id` и затем прибавляет экземпляр. Повторный клик может повторно прибавить книгу. Число строк от условного `UPDATE` поможет отличить первый клик от второго. При ошибке любой записи транзакция должна откатить все её изменения.

## 4.1–4.2. Запиши исходящее событие

В подготовленном файле после заголовка добавь `--changeset workshop:003-outbox` и опиши `outbox_events`. В конце подключи `scripts/003-outbox.sql` третьим `include` в master полки. Первые две миграции уже применены.

| Столбец | Что хранится |
| --- | --- |
| `event_id uuid primary key` | Один UUID на один совершившийся возврат. |
| `type text not null` | `LoanReturned`. |
| `loan_id bigint not null`, `book_id bigint not null` | Номера выдачи и книги на момент операции. |
| `occurred_at timestamptz not null` | Когда Аня вернула книгу. |
| `sent_at timestamptz` | Сначала `NULL`, после подтверждения Kafka здесь будет время отправки. |

Уникальность `(type, loan_id)` запрещает два события возврата для одной выдачи. Индекс `(occurred_at, event_id) WHERE sent_at IS NULL` пригодится JobRunr, когда он будет искать первые ожидающие строки.

В `append` передай в `jdbc.sql(...)` запрос `INSERT INTO outbox_events (event_id,type,loan_id,book_id,occurred_at) VALUES (:id,:type,:loan,:book,:at)`. Возьми значения из [LoanEvent](../../src/main/java/dev/bookshelf/outbox/LoanEvent.java). Для `:at` привяжи `event.occurredAt().atOffset(ZoneOffset.UTC)`. В конце вызови `.update()`. При ошибке БД позволь исключению выйти в вызывающий сервис.

## 4.3–4.4. Измени существующий метод возврата

1. В `LoanRepository.giveBack` поправь SQL и тип результата с `void` на `int`. Spring Data JDBC сам вернёт число изменённых строк для метода с `@Modifying`.

```sql
UPDATE loans SET returned_on = :currentTime
WHERE id = :loanId AND returned_on IS NULL
```

2. На публичный `LoanService.giveBack` поставь `@Transactional` из `org.springframework.transaction.annotation`. В начале найди выдачу через `loanRepository.findById(loanId)`. Для пустого результата верни `404`, например через `ResponseStatusException(HttpStatus.NOT_FOUND, "Выдача не найдена")`.
3. Вызови изменённый метод репозитория один раз. Если он вернул 0, заверши `giveBack` обычным `return`. Для повторного возврата наше API отвечает `200` с пустым телом.
4. При одной изменённой строке вызови `bookService.increaseCopies(loan.getBookId())`, затем `outbox.append(LoanEvent.returned(loanId, loan.getBookId()))`. Зависимость `outbox` уже передана в конструктор, фабрика `returned` сама проставит UUID и текущее время. После выхода из метода Spring зафиксирует транзакцию.

## Проверь вручную

Запусти **Bookshelf**, последовательно выполни [запросы возврата](../kafka-week/lab/returns.http). Запиши номера книги и выдачи отдельно. Первый и повторный возврат дают `200`, книжная карточка в обоих случаях показывает `availableCopies: 1`. Для номера `-1` получишь `404`.

Зайди в psql базы **bookshelf**. Подставь номер своей выдачи вместо 41.

```sql
SELECT l.id, l.returned_on, b.available_copies
FROM loans l JOIN books b ON b.id = l.book_id WHERE l.id = 41;
SELECT event_id, type, loan_id, book_id, occurred_at, sent_at
FROM outbox_events WHERE loan_id = 41;
```

Ожидай заполненную дату, одну строку `LoanReturned` и пустое `sent_at`. Издатель начнёт работать в задании 5. Если после повтора осталось два экземпляра, посмотри, используется ли результат `UPDATE` перед вызовом `increaseCopies`.

**Опыт с откатом на учебной БД.** Выдай другой экземпляр и запомни новый `loanId`. Для одной этой ещё открытой выдачи введи временное ограничение командой `ALTER TABLE outbox_events ADD CONSTRAINT demo_block_return CHECK (loan_id <> 42) NOT VALID;`. Подставь свой номер вместо 42. Верни книгу через HTTP. Пока ограничение действует, запрос завершится ошибкой, `returned_on` останется `NULL`, остаток — прежним. Удали учебное ограничение через `ALTER TABLE outbox_events DROP CONSTRAINT demo_block_return;` и повтори возврат. Теперь он должен пройти.
