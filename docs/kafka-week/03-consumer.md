# 3. Превратить возврат в одно уведомление

**Цель.** Получить JSON из Kafka и показать Ире результат через `GET /api/notifications?readerCode=ira`. На этом занятии факт возврата ты отправишь из терминала. Так можно разработать второй сервис независимо от первого.

## Договор о событии

Топик — `bookshelf.loans.v1`, ключ — строковое представление `loanId`. Для уведомлений нужен тип `LoanReturned`. `eventId` — UUID совершившегося возврата, `occurredAt` — момент факта в UTC, `bookId` — книга. Имя читателя из БД полки для уведомления не требуется. Один ключ может появляться в разных записях, а повтор одного факта сохраняет его UUID. Используй этот JSON в тесте с фиксированным временем.

```json
{"eventId":"00000000-0000-4000-8000-000000000041","type":"LoanReturned","loanId":41,"bookId":7,"occurredAt":"2026-03-01T12:00:00Z"}
```

## 1. Проведи сообщение от Kafka до сервиса

Создай record `LoanEvent(UUID eventId, String type, long loanId, long bookId, Instant occurredAt)`. Он описывает передачу данных. `LoanEventListener` отвечает за получение и разбор сообщения, а `ReturnNotificationService` — за создание уведомлений в транзакции. В Spring Boot 4 импорты JSON начинаются с `tools.jackson.databind`. Внедри `ObjectMapper` и сервис через конструктор listener. Начни с обработчика корректного сообщения.

```java
@KafkaListener(topics = "bookshelf.loans.v1", groupId = "shelf-notify-v1")
public void onMessage(ConsumerRecord<String, String> record) {
    LoanEvent event = mapper.readValue(record.value(), LoanEvent.class);
    if ("LoanReturned".equals(event.type())) {
        notifications.apply(event);
    }
}
```

Импорты для аргумента и аннотации — `org.apache.kafka.clients.consumer.ConsumerRecord` и `org.springframework.kafka.annotation.KafkaListener`. Значение пока строковое, поэтому JSON разбирается один раз на входе. Пример показывает обработку корректной записи. Проверь обязательные поля, положительные номера и совпадение ключа с `loanId`. Известный тип `LoanBorrowed` можно пропустить. Повреждённую запись должно быть видно по адресу `topic/partition/offset` и ошибке в журнале.

## 2. Запиши результат атомарно

Добавь вторую миграцию в `shelf-notify` и включи её после первой. Таблица `processed_events` хранит `event_id uuid primary key`, `loan_id bigint`, `book_id bigint` и `occurred_at timestamptz` для обработанного возврата. Таблица `notifications` хранит собственный сгенерированный `id`, обязательные `subscription_id`, `event_id` и `created_at timestamptz default now()`. Сделай внешние ключи к двум локальным таблицам и уникальность `subscription_id`. На одну одноразовую подписку приходится одно уведомление.

В публичном `@Transactional`-методе `apply` свяжи три операции в одну транзакцию.

1. Вставь `processed_events` через `INSERT … ON CONFLICT (event_id) DO NOTHING`. `JdbcClient.update()` возвращает число изменённых строк. Ноль означает, что UUID уже обработан. Заверши вызов успешно.
2. Для нового события выбери только `ACTIVE`-подписки той же книги, созданные **не позднее фактического возврата**. Отменённой на момент обработки подписке ничего не отправляй. Одним условным `UPDATE … RETURNING id` переведи подходящие строки в `NOTIFIED`. Это также защищает от двух разных возвратов, одновременно претендующих на одну подписку.
3. Создай уведомления для полученных номеров. Попробуй выразить шаги 2 и 3 через `WITH matched AS (UPDATE … RETURNING id) INSERT INTO notifications … SELECT … FROM matched`. При ошибке любой записи транзакция должна откатить также регистрацию UUID. Для связывания PostgreSQL `timestamptz` через JDBC удобно передать `event.occurredAt().atOffset(ZoneOffset.UTC)`.

Запись входящего UUID вынеси в `ProcessedEventRepository`. SQL сопоставления и вставки уведомлений можно держать в `NotificationRepository` как одну операцию над БД. `NotificationController` отвечает за HTTP-чтение ленты, репозиторий делает `JOIN notifications → subscriptions → processed_events`. Для `GET /api/notifications?readerCode=ira` верни `200` и массив объектов с `id, bookId, loanId, eventId` в порядке `id`. Когда совпадений нет — `[]`.

## 3. Пойми границу подтверждения и ошибок

В готовых настройках `enable-auto-commit=false` и `listener.ack-mode=record`. После успешного возврата из listener контейнер Spring может зафиксировать следующую позицию группы. Поэтому вызывай отдельный транзакционный бин синхронно и пропускай исключения БД наверх. Если приложение упало уже после коммита БД, уникальный `event_id` защищает повторный вызов.

Для опыта с длительной недоступностью БД задай явную политику повторов. В отдельной конфигурации зарегистрируй `DefaultErrorHandler` с `new FixedBackOff(1_000L, FixedBackOff.UNLIMITED_ATTEMPTS)` (классы в `org.springframework.kafka.listener` и `org.springframework.util.backoff`). Для временного отказа БД обработчик будет делать новые попытки с паузой. Такой режим годится для опыта с корректными сообщениями. Разбор неисправимого сообщения и его воспроизведение вынесены в [практику эксплуатации](operations.md).

Spring может получить обработчик из отдельного класса `KafkaProcessingConfiguration`.

```java
@Configuration(proxyBeanMethods = false)
class KafkaProcessingConfiguration {
    @Bean
    DefaultErrorHandler kafkaErrorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(1_000L, FixedBackOff.UNLIMITED_ATTEMPTS));
    }
}
```

## Как проверить без первого сервиса

1. Запусти `Shelf Notify` и создай активную подписку Иры на книгу 7. **После подписки** получи ключ и JSON с текущим временем командой ниже из корня. Вывод — готовая строка `41|{…}`. Сохрани её для повтора.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec -T notify-db psql -U notify -d shelf_notify -At -v book_id=7 -v loan_id=41 -f /workshop/return-line.sql
```

2. Запусти producer для рабочего топика, вставь строку, нажми Enter. Дождись одного уведомления в ленте Иры. Вставь **ту же строку** ещё раз. Выпуск новой строки генератором создаёт уже другой UUID.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server kafka:29092 --topic bookshelf.loans.v1 --property parse.key=true --property "key.separator=|"
```

3. Добавь тесты с PostgreSQL. Отменённая подписка, подписка на другую книгу и подписка, созданная после `occurredAt`, дают ноль уведомлений. Два подходящих читателя дают две строки с одним `event_id`. Повтор этого UUID сохраняет оба результата. Если принудительно сорвать вставку уведомления, после ошибки UUID должен отсутствовать в `processed_events`.
