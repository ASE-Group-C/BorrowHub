package at.borrowhub.app.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Health getHealth() {
        return new Health("OK");
    }

    public record Health(String status) {
    }
}
