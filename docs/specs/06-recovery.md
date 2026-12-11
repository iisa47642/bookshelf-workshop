# 6. Обработать ошибку и догнать журнал

Два возврата пришли в одну партицию. У первого сломан JSON, второй оформлен правильно. Библиотекарю нужно доставить Ире уведомление по второй записи, а разработчику — найти и разобрать первую. Отдельно проверим, что произойдёт при временной остановке PostgreSQL.

## Что реализовать

1. Для сообщения с ошибкой формата запиши исходные данные и координаты в отдельный топик `bookshelf.loans.dlt.v1`. DLT — журнал записей, которые приложение не смогло разобрать.
2. Если PostgreSQL временно недоступен, повтори обработку с паузой. Убедись, что корректное сообщение доходит до БД после восстановления.
3. Проверь совместимость формата, добавив новое необязательное поле в JSON. Разберись, откуда продолжится чтение после остановки приложения.

## Пример с книгами

Приходит `41|{broken`, а затем полноценный возврат книги 7 с тем же ключом `41`. В DLT ожидаем исходную строку `{broken`, номер партиции, смещение и причину ошибки. В ленте Иры после обработки второй записи должно появиться одно уведомление.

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

## Где работать

### 6.1. Подготовь отправку в DLT

Создай топик из корня проекта.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic bookshelf.loans.dlt.v1 --partitions 3 --replication-factor 1
```

В [InvalidEventPublisher.publish](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/InvalidEventPublisher.java) сам подключи необходимые зависимости. Вспомни, как ты передавал JSON в Kafka в [задании 5](05-jobrunr.md). Здесь вместо бизнес-события нужен [DTO RejectedRecord](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/RejectedRecord.java).

| Поле | Что передать |
| --- | --- |
| `sourceTopic`, `sourcePartition`, `sourceOffset` | Значения `topic()`, `partition()` и `offset()` исходной записи. Вместе они однозначно задают её адрес в журнале. |
| `key`, `value` | Исходный ключ и строка, которую не получилось разобрать. |
| `reason` | Короткая причина, полученная от декодера. |

Сериализуй DTO и отправь его в DLT с прежним ключом. Дождись подтверждения брокера. Если отправка не удалась, дай исключению выйти из listener. Если остановить процесс после публикации, но до сохранения позиции группы, в DLT может прийти копия. Её узнают по трём исходным координатам.

### 6.2. Разбери две разные причины сбоя

В [LoanEventListener.onMessage](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEventListener.java) добавь зависимость для DLT. Перехвати `InvalidLoanEventException` только вокруг вызова декодера. После подтверждённой отправки в DLT заверши обработку этой записи. Если упала транзакция БД, оставь ошибку для механизма повторов. Временный сбой подключения может исчезнуть, а сломанная строка JSON при каждом повторе будет той же самой.

В [KafkaProcessingConfiguration.kafkaErrorHandler](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/KafkaProcessingConfiguration.java) настрой на учебном стенде повтор с паузой в одну секунду для временных сбоев. Объяви конфигурацию и зарегистрируй возвращаемый обработчик в контексте Spring. При длительном сбое такая политика задерживает продвижение читателя. Это будет видно в опыте с lag.

<details>
<summary>Зачем нужны @Configuration, @Bean и FixedBackOff</summary>

`DefaultErrorHandler` поставляется Spring Kafka. Когда нужно самому выбрать аргументы конструктора чужого класса, можно зарегистрировать бин через фабричный метод. Для этого пометь сам класс как `@Configuration`, а метод, создающий объект, как `@Bean`. Обе аннотации находятся в `org.springframework.context.annotation`. Boot свяжет бин обработчика с фабрикой контейнеров listener.

В конструктор `DefaultErrorHandler` передай стратегию `FixedBackOff` из `org.springframework.util.backoff`. Первый аргумент стратегии — пауза в миллисекундах, второй — число повторов. Для упражнения используй `1000` и `FixedBackOff.UNLIMITED_ATTEMPTS`. Для ошибок данных у тебя есть отдельный путь через DLT. Для решения о длительности повторов в рабочей системе пришлось бы учесть время восстановления, рост отставания и допустимую задержку уведомлений.

</details>

### 6.3. Прими дополнительное поле

Открой [LoanEvent](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEvent.java). Договорись о поведении для неизвестных необязательных полей. Например, `@JsonIgnoreProperties` из `com.fasterxml.jackson.annotation` с параметром `ignoreUnknown = true` явно задаёт это правило для DTO. В зависимости от настроек Jackson такой вход уже может приниматься. Обязательные поля и ключ по-прежнему проверяй в своём [декодере](../../shelf-notify/src/main/java/dev/bookshelf/notify/messaging/LoanEventDecoder.java).

## Как проверить

**Повреждённая и следующая за ней корректная запись.** Оформи свежую подписку, сгенерируй возврат после оформления. В producer из [задания 3](03-consumer.md) отправь `41|{broken` и следом корректную строку `41|{…}`. Открой DLT в другом терминале.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server kafka:29092 --topic bookshelf.loans.dlt.v1 --from-beginning --property print.key=true
```

Сверь координаты ошибки с логом входной записи. Найди корректное уведомление в ленте. Затем в новой строке с новым UUID добавь `"source":"desk"`. Проверь новый UUID в `processed_events`. В ещё одной строке удали обязательный `bookId`. Она должна попасть в DLT. Останови консольный просмотр через `Ctrl+C`.

**Временный отказ БД.** Сначала оформи другую активную подписку и подготовь корректную строку генератором, который использует контейнер БД. После этого останови базу командой `docker compose -f compose.yaml -f compose.kafka.yaml stop notify-db` и отправь сохранённую строку. Дождись ошибки соединения. Выполни ту же команду с `start notify-db`. После восстановления должна появиться одна запись для UUID и одно уведомление для подписки.

**Отставание группы.** Когда обработка закончится, останови **Shelf Notify** и отправь ещё три сообщения с уже использованным ключом. Прочитай позиции следующей командой.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group shelf-notify-v1
```

На партиции с этими записями при исходном нуле ожидай `LAG=3`. После запуска и успешной обработки `CURRENT-OFFSET` догонит `LOG-END-OFFSET`. Пустая позиция у партиции, где группа ещё ничего не зафиксировала, возможна.

<details>
<summary>Дополнительный опыт с двумя процессами и повторным чтением</summary>

Скопируй конфигурацию обычного **Shelf Notify**, добавь `SERVER_PORT=8082` и запусти второй процесс с той же группой и БД. Если порт занят демонстрационным профилем, останови его. После перераспределения посмотри, как три партиции разделены между двумя читателями. Останови второй процесс и дождись, когда первый получит все назначения.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group shelf-notify-v1 --members --verbose
```

Закрой консольных читателей `lab-ira` из задания 1. В терминале контейнера Kafka выполни `cd /opt/kafka/bin`. В учебной группе `lab-ira` первая команда покажет план, вторая сохранит новые позиции для учебного топика `workshop.demo`.

```sh
./kafka-consumer-groups.sh --bootstrap-server kafka:29092 --group lab-ira --topic workshop.demo --reset-offsets --to-earliest --dry-run
./kafka-consumer-groups.sh --bootstrap-server kafka:29092 --group lab-ira --topic workshop.demo --reset-offsets --to-earliest --execute
```

Запусти прежнюю консольную команду с `lab-ira`. Ты увидишь историю, которую брокер ещё хранит. [Словарь и объяснение гарантий доставки](../kafka-week/kafka-guide.md)

</details>
