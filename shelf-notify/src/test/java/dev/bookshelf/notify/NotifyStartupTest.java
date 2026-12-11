package dev.bookshelf.notify;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaAdmin;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestServices.class)
class NotifyStartupTest {

    @Test
    void connectsToPostgres(@Autowired DataSource dataSource) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("PostgreSQL");
        }
    }

    @Test
    void createsTheLoanEventsTopic(@Autowired KafkaAdmin admin) {
        var topic = admin.describeTopics("bookshelf.loans.v1").get("bookshelf.loans.v1");
        assertThat(topic.partitions()).hasSize(3);
    }
}
