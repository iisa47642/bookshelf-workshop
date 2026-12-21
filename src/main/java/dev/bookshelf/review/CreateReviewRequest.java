package dev.bookshelf.review;

// TODO CRUD-4. Проверь номер выдачи, оценку и текст.
public record CreateReviewRequest(Long loanId, Integer rating, String text) {
}
