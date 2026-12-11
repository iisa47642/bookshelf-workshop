-- Номера книги и выдачи задаются через параметры -v программы psql.
-- Результат — одна строка для консольного отправителя Kafka в формате ключ|JSON.
SELECT :'loan_id' || '|' || json_build_object(
    'eventId', gen_random_uuid(),
    'type', 'LoanReturned',
    'loanId', :'loan_id'::bigint,
    'bookId', :'book_id'::bigint,
    'occurredAt', to_char(clock_timestamp() AT TIME ZONE 'UTC',
                          'YYYY-MM-DD"T"HH24:MI:SS.US"Z"')
)::text;
