package at.borrowhub.app;

import at.borrowhub.app.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.time.Instant;
import java.util.Objects;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

@WebMvcTest(SystemVersionController.class)
@Import(SecurityConfig.class)
class SystemVersionControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @Autowired
    private BuildProperties buildProperties;

    @TestConfiguration
    static class CustomConfig {
        @Bean
        BuildProperties buildProperties() {
            Properties testProperties = new Properties();
            testProperties.put("name", "test-app");
            testProperties.put("version", "1.0.0");
            testProperties.put("time", Instant.now().toString());
            return new BuildProperties(testProperties);
        }
    }

    @Test
    void getSystemVersion() {
        MvcTestResult mvcTestResult = mockMvc.get()
            .uri(SystemVersionController.BASE_PATH + SystemVersionController.VERSION_PATH)
            .exchange();

        assertThat(mvcTestResult)
            .hasStatusOk()
            .bodyJson()
            .convertTo(SystemVersionController.SystemVersion.class)
            .satisfies(systemVersion -> {
                assertThat(systemVersion.name()).isEqualTo(buildProperties.getName());
                assertThat(systemVersion.version()).isEqualTo(buildProperties.getVersion());
                assertThat(systemVersion.buildTime())
                    .isEqualTo(Objects.requireNonNull(buildProperties.getTime()).toString());
            });
    }
}
