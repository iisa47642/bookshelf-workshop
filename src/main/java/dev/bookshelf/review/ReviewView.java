package dev.bookshelf.review;

public record ReviewView(long id, long loanId, int rating, String text) {
}
