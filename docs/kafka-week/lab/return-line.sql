-- In psql: set book_id and loan_id through -v on the command line.
-- Output is one line for Kafka's console producer: key|JSON.
SELECT :'loan_id' || '|' || json_build_object(
    'eventId', gen_random_uuid(),
    'type', 'LoanReturned',
    'loanId', :'loan_id'::bigint,
    'bookId', :'book_id'::bigint,
    'occurredAt', to_char(clock_timestamp() AT TIME ZONE 'UTC',
                          'YYYY-MM-DD"T"HH24:MI:SS.US"Z"')
)::text;
