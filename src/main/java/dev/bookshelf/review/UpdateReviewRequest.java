package dev.bookshelf.review;

// TODO CRUD-4. При редактировании меняются только оценка и текст.
public record UpdateReviewRequest(Integer rating, String text) {
}
