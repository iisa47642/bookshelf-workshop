package dev.bookshelf.notify;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.core.KafkaAdmin;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestServices.class)
class NotifyStartupTest {

    @Test
    void connectsToPostgres(@Autowired JdbcClient db) {
        assertThat(db.sql("SELECT version()").query(String.class).single())
                .startsWith("PostgreSQL");
    }

    @Test
    void createsTheLoanEventsTopic(@Autowired KafkaAdmin admin) {
        var topic = admin.describeTopics("bookshelf.loans.v1").get("bookshelf.loans.v1");
        assertThat(topic.partitions()).hasSize(3);
    }
}
