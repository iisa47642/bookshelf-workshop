-- Сверка после собственной попытки. В свежей сессии psql выполни:
-- \i /workshop/sql-practice.sql
-- \i /workshop/sql-answers.sql

-- 1. Время может совпасть. Второй ключ задаёт устойчивый порядок.
SELECT id, reader_code
FROM lab_subscriptions
WHERE book_id = 7 AND status = 'ACTIVE'
ORDER BY created_at, id;

-- 2. Сначала отбираем строки, затем считаем по книге.
SELECT book_id, count(*) AS waiting
FROM lab_subscriptions
WHERE status = 'ACTIVE'
GROUP BY book_id
ORDER BY book_id;

SELECT book_id, count(*) AS waiting
FROM lab_subscriptions
WHERE status = 'ACTIVE'
GROUP BY book_id
HAVING count(*) >= 2;

-- 3. Слева от LEFT JOIN ставим все возвраты, включая возврат B.
SELECT s.reader_code
FROM lab_notifications n
JOIN lab_subscriptions s ON s.id = n.subscription_id
WHERE n.event_id = 'A'
ORDER BY s.reader_code;

SELECT r.event_id, count(n.subscription_id) AS recipients
FROM lab_returns r
LEFT JOIN lab_notifications n ON n.event_id = r.event_id
GROUP BY r.event_id
ORDER BY r.event_id;

-- 4. Для второй выборки важно, когда факт произошёл.
SELECT s.reader_code
FROM lab_subscriptions s
WHERE s.status = 'ACTIVE'
  AND NOT EXISTS (SELECT 1 FROM lab_returns r WHERE r.book_id = s.book_id);

SELECT s.reader_code
FROM lab_subscriptions s
WHERE s.status = 'ACTIVE'
  AND NOT EXISTS (
      SELECT 1 FROM lab_returns r
      WHERE r.book_id = s.book_id AND r.occurred_at >= s.created_at
  )
ORDER BY s.reader_code;

-- 5. Окно нумерует строки отдельно для каждой книги.
WITH ranked AS (
    SELECT book_id, reader_code,
           row_number() OVER (PARTITION BY book_id ORDER BY created_at, id) AS position
    FROM lab_subscriptions
    WHERE status = 'ACTIVE'
)
SELECT book_id, reader_code, position
FROM ranked
WHERE position = 1
ORDER BY book_id;

-- 6. Чтобы увидеть безопасный повтор, повтори этот блок целиком.
BEGIN;
WITH new_event AS (
    INSERT INTO lab_returns (event_id, loan_id, book_id, occurred_at)
    VALUES ('C', 43, 7, '2026-03-01 14:00Z')
    ON CONFLICT (event_id) DO NOTHING
    RETURNING event_id, book_id, occurred_at
), matched AS (
    UPDATE lab_subscriptions s SET status = 'NOTIFIED'
    FROM new_event e
    WHERE s.book_id = e.book_id AND s.status = 'ACTIVE'
      AND s.created_at <= e.occurred_at
    RETURNING s.id AS subscription_id, e.event_id
)
INSERT INTO lab_notifications (subscription_id, event_id, created_at)
SELECT subscription_id, event_id, now() FROM matched;
COMMIT;
SELECT count(*) AS total_notifications FROM lab_notifications;

-- 7. В новой сессии на исходной фикстуре сначала выполни подготовку
-- и первый EXPLAIN из sql.md. Затем сравни его с этим планом.
-- CREATE INDEX lab_active_idx ON lab_subscriptions (book_id, created_at, id)
-- WHERE status = 'ACTIVE';
-- ANALYZE lab_subscriptions;
-- EXPLAIN (ANALYZE, BUFFERS) SELECT id FROM lab_subscriptions
-- WHERE status = 'ACTIVE' AND book_id = 7 ORDER BY created_at, id;
