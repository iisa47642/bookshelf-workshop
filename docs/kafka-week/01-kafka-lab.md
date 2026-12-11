# 1. Прочитать и объяснить сообщение Kafka

**Цель.** Увидеть ключ, партицию, offset, группу и lag до написания Java-кода. Для терминов и схемы держи открытым [пояснение к Kafka](kafka-guide.md). Команды внутри контейнера одинаковы для Windows, Linux и macOS.

## Запусти стенд

Из корня проекта выполни команды ниже. Первый Compose-файл поднимает базу полки. Второй добавляет Kafka и отдельный PostgreSQL будущего сервиса уведомлений.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml up -d --wait
docker compose -f compose.yaml -f compose.kafka.yaml ps
```

Дождись `healthy` у всех трёх сервисов. Из IDEA адрес Kafka — `localhost:9092`, из контейнера этой сети — `kafka:29092`. Клиент сначала подключается по `bootstrap-servers`, а затем получает от брокера адреса для дальнейшей работы. Поэтому в стенде объявлены оба адреса. Открой три терминала IDEA. В каждом терминале выполни две команды, чтобы попасть в каталог программ Kafka.

```sh
docker compose -f compose.yaml -f compose.kafka.yaml exec kafka bash
cd /opt/kafka/bin
```

## Терминал A · создать журнал

```sh
./kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic workshop.demo --partitions 3 --replication-factor 1
./kafka-topics.sh --bootstrap-server kafka:29092 --describe --topic workshop.demo
```

Найди строки с номерами партиций 0, 1 и 2. Для каждой есть лидер и список реплик. Следующей командой создай рабочий топик для следующих занятий.

```sh
./kafka-topics.sh --bootstrap-server kafka:29092 --create --if-not-exists --topic bookshelf.loans.v1 --partitions 3 --replication-factor 1
```

## Терминал B · записать три события

```sh
./kafka-console-producer.sh --bootstrap-server kafka:29092 --topic workshop.demo --property parse.key=true --property 'key.separator=|'
```

Программа ждёт ввод. Вставь три строки по очереди и после каждой нажми Enter. Слева от `|` ключ, справа значение. Разделитель нужен только консольной утилите.

```text
41|Аня взяла Хоббита
42|Олег взял Дюну
41|Аня вернула Хоббита
```

## Терминал C · прочитать историю

```sh
./kafka-console-consumer.sh --bootstrap-server kafka:29092 --topic workshop.demo --group lab-ira --from-beginning --property print.key=true --property print.partition=true --property print.offset=true
```

У двух строк с ключом `41` сравни партицию и offset. Партиция должна совпасть, второй offset больше первого. Для `42` допускается и та же, и другая партиция. Строки разных партиций могут показываться в неожиданном порядке.

Терминал A теперь пригодится для просмотра состояния группы.

```sh
./kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group lab-ira
```

Дождись фиксации позиции консольным потребителем. Когда всё прочитано и позиция сохранена, `LAG` равен нулю. В C нажми `Ctrl+C`. В B допиши ещё две строки с ключом `41`. В A повтори `--describe`. При неизменных данных ожидай суммарное отставание 2. Запусти в C прежнюю команду с группой `lab-ira`. Она прочитает накопившиеся строки и снова догонит журнал. `--from-beginning` используется, когда у группы ещё нет сохранённой позиции.

## Два экземпляра и две группы

1. Пока C читает как `lab-ira`, заверши producer в B через `Ctrl+C`. В B запусти такую же команду consumer с тем же `--group lab-ira`. В A вызови команду ниже. Через несколько секунд у двух членов будут разные назначения, а вместе они обслужат все три партиции. При остановке одного второй получит освободившиеся партиции.

```sh
./kafka-consumer-groups.sh --bootstrap-server kafka:29092 --describe --group lab-ira --members --verbose
```

2. Останови второй экземпляр и запусти его с новой группой `lab-oleg` и `--from-beginning`. Олег увидит сохранённую историю, хотя Ира её уже прочитала. Для повторного опыта используй новое учебное имя группы.
3. Останови консольные процессы и выйди из контейнера командой `exit`. Рабочий топик `bookshelf.loans.v1` пригодится второй службе. В нём контрактом будет JSON, а `workshop.demo` останется для текстовых опытов.

**Сдай задание** с выводом консоли. Покажи два смещения записей с одним ключом, назначение партиций для двух членов группы и значения lag до и после возобновления чтения. Объясни, почему смена имени группы позволяет ещё раз увидеть старые записи.
