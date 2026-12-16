package at.borrowhub.app;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = BorrowHubApplication.class)
class BorrowHubApplicationTest {

    @Test
    void contextLoads() {
    }

}
