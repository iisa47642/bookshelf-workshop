# Спецификация · одно уведомление о возврате

На полке один экземпляр «Хоббита». Аня взяла его домой, Ира попросила сообщить о возврате. Аня может вернуть книгу, даже пока сервис уведомлений выключен. Когда он включится, Ира увидит в своей ленте ровно одно сообщение. Полученное уведомление сообщает о возврате. Сам экземпляр может взять любой читатель по обычным правилам выдачи.

```mermaid
flowchart LR
  A["Аня"] -->|"вернуть книгу"| API["Полка · 8080"]
  API --> P[("БД полки<br/>книги, выдачи, outbox")]
  P --> J["Задача JobRunr"]
  J --> K["Kafka<br/>bookshelf.loans.v1"]
  K --> L["Listener сервиса подписок"]
  L --> N[("БД уведомлений<br/>подписки, факты, лента")]
  I["Ира"] -->|"подписаться или открыть ленту"| H["Shelf Notify · 8081"]
  H --> N
```

**Что означают стрелки.** HTTP-запрос Ани заканчивается, когда PostgreSQL полки сохранил возврат. Издатель позднее перечитает сохранённый факт, отправит его в Kafka, а listener второго сервиса обновит собственную БД. Номер книги связывает две службы. Второй сервис получает его из сообщения.

## Контракт

| Действие | Запрос или данные | Результат |
| --- | --- | --- |
| Добавить и выдать книгу | `POST /api/books` с `{"title":"Хоббит","copies":1}`. Затем `POST /api/loans` с `{"bookId":7,"borrower":"Аня"}` на полке. | Два разных номера — книги и выдачи. Остаток становится 0. |
| Подписать Иру | `POST /api/subscriptions` с `{"bookId":7,"readerCode":"ira"}` на порту 8081. | 201, статус `ACTIVE`. У одного читателя одна активная подписка на книгу. |
| Отменить ожидание | `DELETE /api/subscriptions/{id}` на порту 8081. | 204 для активной или уже отменённой, 409 после уведомления, 404 для неизвестного номера. |
| Вернуть книгу | `POST /api/loans/{loanId}/return` на порту 8080. | 200 с пустым телом, остаток 1 и один `LoanReturned` в outbox. Повтор для этой выдачи сохраняет результат. |
| Посмотреть ленту | `GET /api/notifications?readerCode=ira` на порту 8081. | 200 и массив объектов с `id, bookId, loanId, eventId`. До доставки массив пуст. |

Предположим, `bookId = 7`, `loanId = 41`. Издатель использует строковый ключ `41`. Один факт возврата получает один `eventId`. При повторной публикации сохраняются и UUID, и время самого возврата. Подставляй реальные номера из своих ответов HTTP.

```json
{"eventId":"00000000-0000-4000-8000-000000000041","type":"LoanReturned","loanId":41,"bookId":7,"occurredAt":"2026-03-01T12:00:00Z"}
```

Старая дата удобна для чтения примера. Для ручной выдачи после оформления подписки в задании 3 есть готовая команда, которая подставит текущее время. Если возврат произошёл до подписки, Ира его не запрашивала.

## Кто отвечает за каждое изменение

| Ответственность | Файл или метод |
| --- | --- |
| Принять запрос Иры и преобразовать результат в HTTP | [SubscriptionController](../../shelf-notify/src/main/java/dev/bookshelf/notify/subscription/SubscriptionController.java) |
| Проверить правила отмены / сохранить подписку | [SubscriptionService](../../shelf-notify/src/main/java/dev/bookshelf/notify/subscription/SubscriptionService.java) · [SubscriptionRepository](../../shelf-notify/src/main/java/dev/bookshelf/notify/subscription/SubscriptionRepository.java) |
| Прочитать запись Kafka / разобрать JSON | [LoanEventListener](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEventListener.java) · [LoanEventDecoder](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEventDecoder.java) |
| В одной транзакции зарегистрировать UUID и положить уведомления | [ReturnNotificationService.apply](../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/ReturnNotificationService.java) |
| Записать факт в момент настоящего возврата | [LoanService.giveBack](../../src/main/java/dev/bookshelf/loan/LoanService.java) · [OutboxRepository.append](../../src/main/java/dev/bookshelf/outbox/OutboxRepository.java) |
| Запустить по расписанию / передать партии издателю / дождаться Kafka | [OutboxPublishJob](../../src/main/java/dev/bookshelf/jobs/OutboxPublishJob.java) · [OutboxPublisher](../../src/main/java/dev/bookshelf/outbox/OutboxPublisher.java) · [LoanEventSender](../../src/main/java/dev/bookshelf/outbox/LoanEventSender.java) |

Так работает SRP на этом проекте. Смена расписания затрагивает задачу JobRunr. Изменение SQL идёт в репозиторий. Изменение формата входящего JSON разбирается у входа второго сервиса. [К списку заданий](README.md)
