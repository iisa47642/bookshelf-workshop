--liquibase formatted sql
--changeset bookshelf:012-loan-reader
-- TODO CRUD-3. Свяжи выдачу с читателем. У старых выдач есть только имя.
ALTER TABLE loans ADD COLUMN reader_id BIGINT REFERENCES readers(id);
