# 3. Прочитать первое сообщение из Kafka в Java

**Что должно получиться.** Ира подписалась на книгу 7. Ты вручную отправишь возврат, увидишь вызов Java-метода и одну запись в ленте. Затем отправишь ровно тот же JSON ещё раз. В Kafka будут две записи на разных смещениях, в ленте Иры — одна.

## Где работать

| Метка | Файл и метод | Что дописать |
| --- | --- | --- |
| `3.1` | [002-notifications.sql](../../shelf-notify/src/main/resources/db/changelog/002-notifications.sql) и [master.yaml](../../shelf-notify/src/main/resources/db/changelog/master.yaml) | Таблица входящих UUID и таблица ленты. |
| `3.2` | [LoanEventListener.dispatch](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEventListener.java) | Две ветви поведения для выдачи и возврата. |
| `3.3` | [ProcessedEventRepository.registerIfNew](../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/ProcessedEventRepository.java) | Запомнить входящий UUID, определить повтор. |
| `3.4` | [NotificationRepository.notifyWaiting](../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/NotificationRepository.java) | Закрыть подходящие подписки и записать уведомления. |
| `3.5` | [ReturnNotificationService.apply](../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/ReturnNotificationService.java) | Вызвать два предыдущих метода в одной транзакции. |
| `3.6` | [NotificationFeed.forReader](../../shelf-notify/src/main/java/dev/bookshelf/notify/notification/NotificationFeed.java) | Прочитать ленту выбранного читателя. |
| `3.7` | [application.properties второго сервиса](../../shelf-notify/src/main/resources/application.properties) | Включить готовый listener и проследить живой вызов. |

## Кто вызывает listener

В контроллер Spring приводит HTTP-запрос. В listener Spring приводит одну запись Kafka. Тебе не нужно писать собственный цикл опроса брокера. Открой реальный метод `onMessage` в файле из таблицы. Аннотация над ним берёт два значения из настроек приложения.

```java
@KafkaListener(topics = "${shelf.kafka.loan-topic}", groupId = "${spring.kafka.consumer.group-id}")
```

`topics` задаёт журнал. Для обычной конфигурации это `bookshelf.loans.v1`. Имя `groupId` равно `shelf-notify-v1` и позволяет сервису после перезапуска продолжить с сохранённой позиции группы. Аргумент `ConsumerRecord<String, String> record` уже содержит **ключ** (`record.key()`), **строку JSON** (`record.value()`) и адрес (`topic, partition, offset`). Эти значения можно раскрыть в отладчике.

```mermaid
sequenceDiagram
    participant K as Kafka
    participant L as LoanEventListener
    participant S as ReturnNotificationService
    participant P as PostgreSQL уведомлений
    K->>L: Запись с ключом 41 и JSON
    L->>L: Записать адрес в лог и разобрать JSON
    L->>S: apply для LoanReturned
    S->>P: Зарегистрировать UUID и записать ленту
    P-->>S: COMMIT
    S-->>L: Метод завершился
    L-->>K: Контейнер может зафиксировать следующую позицию
```

В [декодере](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEventDecoder.java) уже реализован `json.readValue(value, LoanEvent.class)` и проверены обязательные поля, известный тип и совпадение ключа с номером выдачи. Для возврата тебе приходит готовый объект с `eventId, type, loanId, bookId, occurredAt`. Неисправимые данные направляются отдельному отправителю, который ты допишешь в задании 6.

## Увидь listener в отладчике ещё до первого TODO

Этот короткий опыт работает сразу на выданном каркасе. Он использует тот же метод `onMessage`, но [демонстрационный профиль](../../shelf-notify/src/main/resources/application-listener-demo.properties) задаёт отдельный топик `workshop.listener-demo` и группу `shelf-listener-demo`. Маршрут для примера `LoanBorrowed` в `dispatch` уже выводит номер выдачи в лог.

1. Убедись, что стенд из задания 1 показывает `healthy`. Команда из корня создаёт учебный топик.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic workshop.listener-demo --partitions 1 --replication-factor 1
```

2. На строке `log.info("Получено ...")` в `onMessage` поставь breakpoint щелчком слева от номера строки. Запусти **Shelf Notify Demo** через **Debug**. Профиль включает listener, сам сервис занимает порт 8082. Из терминала можно запустить тот же режим командой `./mvnw -f shelf-notify/pom.xml "-Dspring-boot.run.profiles=listener-demo" spring-boot:run`.
3. Следующая команда откроет producer и оставит его ждать ввод.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server kafka:29092 --topic workshop.listener-demo --property parse.key=true --property "key.separator=|"
```

4. Вставь в producer приведённую ниже строку целиком и нажми Enter.

```text
41|{"eventId":"00000000-0000-4000-8000-000000000041","type":"LoanBorrowed","loanId":41,"bookId":7,"occurredAt":"2026-03-01T10:00:00Z"}
```

5. IDEA остановится внутри метода, который вызвал Spring. В **Evaluate Expression** посмотри `record.key()` — строка `"41"`. В `record.value()` находится всё справа от `|`. Сделай шаг через декодер и раскрой `event`. Ты увидишь `loanId = 41` и `bookId = 7`. Нажми **Resume**. В консоли появится `Прочитана выдача loanId=41 bookId=7`. Останови **Shelf Notify Demo** и producer (`Ctrl+C`).

Теперь ты видел входную запись, Java-объект и место, где принимается решение. Дальше сюда добавится действие для `LoanReturned`.

## 3.1. Подготовь две таблицы

Оформи в подготовленном SQL-файле changeset `workshop:002-notifications`. Сначала создай `processed_events(event_id uuid primary key, loan_id bigint not null, book_id bigint not null, occurred_at timestamptz not null)`. Затем создай `notifications`. У неё `id bigint generated by default as identity primary key`, обязательные `subscription_id bigint unique references subscriptions(id)`, `event_id uuid references processed_events(event_id)` и `created_at timestamptz default now()`. Сделай последние три поля `NOT NULL`. Уникальность `subscription_id` выражает правило «одна одноразовая подписка даёт одно уведомление». Один `event_id` может встретиться в ленте разных читателей.

Когда обе таблицы описаны, в существующем `databaseChangeLog` допиши ещё один `include` по примеру задания 2 с именем `002-notifications.sql`. Перезапусти приложение, выполни `\dt` в psql базы `shelf_notify`.

## 3.2. Пропусти событие через готовый вход

Открой `dispatch`, в котором только что сработала ветка `LoanBorrowed`. Декодер пропускает два известных типа. Если ветка выдачи не сработала, здесь уже проверенный возврат. Вместо учебного `throw` у `TODO 3.2` поставь вызов сервиса уведомлений.

```java
notifications.apply(event);
```

Ветка `LoanBorrowed` по-прежнему завершает метод до этого вызова. В `onMessage` обработка исключения ограничена разбором входа. Ошибке PostgreSQL из `apply` нужно дать выйти из listener, иначе Kafka-контейнер может посчитать сообщение обработанным.

## 3.3–3.5. Преврати повторяемое сообщение в одну запись

1. В `registerIfNew` вставь четыре поля в `processed_events`. В конце SQL добавь `ON CONFLICT (event_id) DO NOTHING`. Для времени привяжи `event.occurredAt().atOffset(ZoneOffset.UTC)`. Верни `jdbc.sql(...).param(...).update() == 1`. Для первого сообщения будет `true`, для того же UUID — `false`.
2. В `notifyWaiting` передай `bookId`, `eventId` и `occurredAt` из того же объекта. Ниже показан весь SQL этого шага. `RETURNING id` отдаёт только подписки, состояние которых действительно поменялось. `matched` — имя промежуточного результата внутри одного SQL.

```sql
WITH matched AS (
    UPDATE subscriptions
       SET status = 'NOTIFIED'
     WHERE book_id = :bookId AND status = 'ACTIVE'
       AND created_at <= :occurredAt
    RETURNING id
)
INSERT INTO notifications (subscription_id, event_id)
SELECT id, :eventId FROM matched
```

3. В `apply` сначала вызови `events.registerIfNew(event)`. При `true` вызови `notifications.notifyWaiting(event)`, при `false` заверши работу. `@Transactional` уже стоит на публичном методе. Если вставка ленты упадёт, регистрация UUID тоже откатится. После повтора останется возможность обработать событие.

## 3.6. Покажи результат через HTTP

Контроллер для `GET /api/notifications?readerCode=ira` уже вызывает `feed.forReader`. В этом методе начни `SELECT n.id, e.book_id, e.loan_id, e.event_id FROM notifications n`. Присоедини `subscriptions s ON s.id = n.subscription_id` и `processed_events e ON e.event_id = n.event_id`. Отбери `s.reader_code = :readerCode` и упорядочи по `n.id`. Свяжи имя и заверши вызовом `.query(NotificationView.class).list()`. Для читателя без уведомлений получится `[]`.

## 3.7. Проверь один живой вызов без первого сервиса

1. Убедись, что рабочий топик создан в задании 1. В `shelf-notify/.../application.properties` установи `spring.kafka.listener.auto-startup=true`. Останови и заново запусти **Shelf Notify** в режиме **Debug**. Поставь breakpoint в `onMessage`. После подключения подписчика создай свежую активную подписку на книгу 7.
2. **После оформления подписки** получи ключ и JSON с текущим временем. Выполни команду в обычном терминале из корня проекта.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec -T notify-db psql -U notify -d shelf_notify -At -v book_id=7 -v loan_id=41 -f /workshop/return-line.sql
```

3. Сохрани выведенную строку `41|{…}`. Открой producer в терминале, вставь её одним сообщением и нажми Enter.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server kafka:29092 --topic bookshelf.loans.v1 --property parse.key=true --property "key.separator=|"
```

4. В отладчике раскрой `record`, перейди в `dispatch` и `apply`, затем нажми **Resume**. В логе увидишь `key=41`, партицию и offset. Открой ленту своего читателя. В JSON будет `bookId: 7`, `loanId: 41` и UUID из генератора.
5. Вставь в producer **ту же сохранённую строку**, продолжи выполнение. Новый offset больше первого. Запрос `SELECT count(*) FROM processed_events WHERE event_id = 'ТВОЙ_UUID';` даёт **1**. Количество уведомлений для этого читателя и события тоже **1**. Если лента пуста, сравни `book_id`, `status` и `created_at` подписки с `occurredAt` события. Одинаковая книга и подписка, созданная раньше возврата, должны совпасть.
