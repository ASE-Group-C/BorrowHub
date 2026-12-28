package at.borrowhub.app.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    public static final String HEALTH_PATH = ApiPaths.API_PATH + "/health";

    @GetMapping(HEALTH_PATH)
    public Health getHealth() {
        return new Health("OK");
    }

    public record Health(String status) {
    }
}
