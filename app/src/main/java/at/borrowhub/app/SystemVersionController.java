package at.borrowhub.app;

import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping(SystemVersionController.BASE_PATH)
public class SystemVersionController {

    public static final String API_PATH = "/api";
    public static final String BASE_PATH = API_PATH + "/system";
    public static final String VERSION_PATH = "/version";

    private final BuildProperties buildProperties;

    public SystemVersionController(final BuildProperties buildProperties) {
        this.buildProperties = buildProperties;
    }

    private String buildTime() {
        Instant buildTime = buildProperties.getTime();
        return buildTime != null ? buildTime.toString() : null;
    }

    @GetMapping(VERSION_PATH)
    public SystemVersion getSystemVersion() {
        return new SystemVersion(buildProperties.getName(), buildProperties.getVersion(), buildTime());
    }

    public record SystemVersion(String name, String version, String buildTime) {
    }
}
