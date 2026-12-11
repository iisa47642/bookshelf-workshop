# 6. Увидеть отставание, повтор и повреждённое сообщение

**История.** Сервис получает строку `{broken` между двумя обычными возвратами. Библиотекарю нужно доставить следующие возвраты, а разработчику — увидеть исходную запись с причиной ошибки. Для неисправимых сообщений у нас отдельный топик `bookshelf.loans.dlt.v1`. DLT означает «топик проблемных записей».

## Где работать

- В [LoanEventListener.onMessage](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEventListener.java) уже есть `catch` только для `InvalidLoanEventException`. Под breakpoint видно, какие ошибки перехватываются.
- В [RejectedRecord](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/RejectedRecord.java) уже объявлены поля для сохранения исходной записи. Заполни `TODO 6.1` в [InvalidEventPublisher.publish](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/InvalidEventPublisher.java).
- При временной ошибке PostgreSQL контейнер повторяет обработку с паузой в одну секунду. Это задаёт готовый бин в [KafkaProcessingConfiguration](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/KafkaProcessingConfiguration.java).

```mermaid
flowchart TD
    R["Запись Kafka"] --> V{"JSON и ключ корректны?"}
    V -->|"да"| S["Транзакция PostgreSQL"]
    S -->|"БД временно недоступна"| P["Пауза и повтор"]
    S -->|"коммит"| C["Можно сдвинуть позицию группы"]
    V -->|"нет"| D["Отправить сырой JSON и адрес в DLT"]
    D -->|"брокер подтвердил"| C
    D -->|"нет подтверждения"| P
```

## 6.1. Дополни готового отправителя DLT

1. Команда из корня проекта создаёт топик для проблемных записей.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic bookshelf.loans.dlt.v1 --partitions 3 --replication-factor 1
```

2. В `publish(record, reason)` собери объект. Этот короткий пример показывает, как получить адрес даже тогда, когда JSON разобрать нельзя.

```java
var rejected = new RejectedRecord(record.topic(), record.partition(), record.offset(),
        record.key(), record.value(), reason);
String value = json.writeValueAsString(rejected);
```

3. Вызови `kafka.send("bookshelf.loans.dlt.v1", record.key(), value).get(10, TimeUnit.SECONDS)`. В [LoanEventSender.send](../../src/main/java/dev/bookshelf/outbox/LoanEventSender.java) есть полный рабочий образец ожидания и обработки трёх исключений. Сохрани этот порядок и здесь. Если процесс остановится после публикации в DLT и до фиксации позиции потребителя, повторную DLT-запись можно опознать по исходным `sourceTopic, sourcePartition, sourceOffset`.
4. Перезапусти **Shelf Notify** с включённым listener. В producer рабочего топика из задания 3 отправь `41|{broken` и следом корректную строку `41|{…}` из генератора. Посмотри содержимое DLT из другого терминала.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:29092 --topic bookshelf.loans.dlt.v1 --from-beginning --property print.key=true
```

Ожидай JSON с исходным `value`, причиной и координатами рабочего топика. Корректная запись после него должна дойти до `processed_events`. При наличии подходящей активной подписки появится уведомление. Останови консольный просмотр через `Ctrl+C`.

## Отличи сбой инфраструктуры от сбоя данных

Обе службы запущены. Подпиши нового читателя и временно останови БД уведомлений через `docker compose -f compose.yaml -f compose.kafka.yaml stop notify-db`. Отправь новый корректный возврат. В логе появляется ошибка подключения. После `docker compose -f compose.yaml -f compose.kafka.yaml start notify-db` та же запись обработается, в ленте будет одно новое уведомление. Отказ БД возникает **после** разбора JSON и уходит в повтор.

Измени теперь корректный JSON, добавив новое поле `"source":"desk"`. Оно уже разрешено аннотацией на [LoanEvent](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEvent.java). Дай новому факту новый UUID. Затем отправь другой пример без обязательного `bookId`. Первый факт появится в `processed_events`, второй — в DLT.

## Прочитай lag и назначения партиций

Останови единственный работающий **Shelf Notify**, оставь Kafka включённой. После того как группа догнала журнал, отправь ещё три сообщения и прочитай позиции группы следующей командой.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group shelf-notify-v1
```

`CURRENT-OFFSET` — следующая сохранённая позиция группы, `LOG-END-OFFSET` — конец журнала. В этом опыте ожидай суммарное `LAG=3`. После перезапуска — 0. Для проверки распределения сначала останови **Shelf Notify Demo**, если он занимает порт 8082. Запусти второй экземпляр обычного `NotifyApplication` на `SERVER_PORT=8082`, сохрани `groupId=shelf-notify-v1`. В IDEA можно скопировать конфигурацию **Shelf Notify** и добавить эту переменную в копию. Два экземпляра с одной группой и одной БД разделят три партиции. Посмотри назначения, затем останови второй экземпляр.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group shelf-notify-v1 --members --verbose
```

## Повтори чтение в учебной группе

Закрой консольных читателей `lab-ira` из задания 1. В терминале контейнера Kafka выполни `cd /opt/kafka/bin`. Первая команда показывает, на какие позиции сместится **учебная** группа в `workshop.demo`, вторая сохраняет эти позиции.

```sh
./kafka-consumer-groups.sh --bootstrap-server kafka:29092 --group lab-ira --topic workshop.demo --reset-offsets --to-earliest --dry-run
./kafka-consumer-groups.sh --bootstrap-server kafka:29092 --group lab-ira --topic workshop.demo --reset-offsets --to-earliest --execute
```

Запусти прежнюю консольную команду с `lab-ira`. Ты увидишь историю, которую брокер ещё хранит. На разбор принеси координаты одной проблемной записи, lag до/после запуска и вывод распределения трёх партиций. [Объяснение терминов и гарантий](../kafka-week/kafka-guide.md)
