package dev.bookshelf;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ConcurrencyIT extends ShelfTestSupport {

    @Test
    void twoReadersCompeteForTheLastCopy() throws Exception {
        long bookId = insertBook("Один экземпляр", 1);
        var statuses = sendTwice(() -> borrow(bookId).andReturn().getResponse().getStatus());

        assertThat(statuses).containsExactlyInAnyOrder(201, 409);
        assertThat(availableCopies(bookId)).isZero();
        assertThat(loanCount(bookId)).isEqualTo(1);
    }

    @Test
    void simultaneousReturnsPutOnlyOneCopyBack() throws Exception {
        long bookId = insertBook("Один возврат", 1);
        long loanId = responseId(borrow(bookId).andExpect(status().isCreated()).andReturn());
        var statuses = sendTwice(() -> giveBack(loanId).andReturn().getResponse().getStatus());

        assertThat(statuses).containsExactlyInAnyOrder(204, 409);
        assertThat(availableCopies(bookId)).isEqualTo(1);
    }

    private List<Integer> sendTwice(Callable<Integer> request) throws Exception {
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        Callable<Integer> atTheSameTime = () -> {
            ready.countDown();
            if (!start.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Запросы не дождались старта");
            }
            return request.call();
        };
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(atTheSameTime);
            var second = pool.submit(atTheSameTime);
            try {
                assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            } finally {
                start.countDown();
            }
            return List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS));
        }
    }
}
