CREATE TABLE loans(
    id BIGSERIAL PRIMARY KEY,
    book_id BIGINT REFERENCES books(id) ON DELETE CASCADE,
    borrower_name TEXT,
    borrowed_on DATE,
    due_on DATE,
    returned_on DATE
)
