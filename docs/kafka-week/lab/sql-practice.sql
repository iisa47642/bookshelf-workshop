-- Run in one interactive psql session. Objects are temporary and belong to this session.
CREATE TEMP TABLE lab_subscriptions (
    id bigint PRIMARY KEY,
    reader_code text NOT NULL,
    book_id bigint NOT NULL,
    created_at timestamptz NOT NULL,
    status text NOT NULL CHECK (status IN ('ACTIVE', 'NOTIFIED', 'CANCELLED'))
);

CREATE TEMP TABLE lab_returns (
    event_id text PRIMARY KEY,
    loan_id bigint NOT NULL,
    book_id bigint NOT NULL,
    occurred_at timestamptz NOT NULL
);

CREATE TEMP TABLE lab_notifications (
    subscription_id bigint PRIMARY KEY REFERENCES lab_subscriptions(id),
    event_id text NOT NULL REFERENCES lab_returns(event_id),
    created_at timestamptz NOT NULL
);

INSERT INTO lab_subscriptions VALUES
  (1, 'ira',   7, '2026-03-01 09:00Z', 'NOTIFIED'),
  (2, 'oleg',  7, '2026-03-01 10:00Z', 'NOTIFIED'),
  (3, 'anya',  7, '2026-03-01 13:00Z', 'ACTIVE'),
  (4, 'lena',  8, '2026-03-01 09:00Z', 'ACTIVE'),
  (5, 'rita',  8, '2026-03-01 09:30Z', 'CANCELLED'),
  (6, 'max',   9, '2026-03-01 08:00Z', 'ACTIVE'),
  (7, 'sasha', 7, '2026-03-01 13:00Z', 'ACTIVE');

INSERT INTO lab_returns VALUES
  ('A', 41, 7, '2026-03-01 12:00Z'),
  ('B', 42, 8, '2026-03-01 08:00Z');

INSERT INTO lab_notifications VALUES
  (1, 'A', '2026-03-01 12:01Z'),
  (2, 'A', '2026-03-01 12:01Z');
