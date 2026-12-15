package at.borrowhub.app;

import at.borrowhub.domain.Item;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class BorrowHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(BorrowHubApplication.class, args);
    }

}
