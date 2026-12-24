--liquibase formatted sql
--changeset bookshelf:011-readers
-- TODO CRUD-2. Создай таблицу readers. Один номер билета принадлежит одному читателю
CREATE TABLE readers(
    id BIGSERIAL PRIMARY KEY,
    card_number TEXT UNIQUE,
    name TEXT
)