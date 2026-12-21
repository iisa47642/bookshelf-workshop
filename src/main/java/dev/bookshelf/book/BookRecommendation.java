package dev.bookshelf.book;

import java.math.BigDecimal;

public record BookRecommendation(long bookId, String title, int availableCopies,
                                 BigDecimal averageRating, long reviewCount) {
}
