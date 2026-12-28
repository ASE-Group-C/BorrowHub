package at.borrowhub.app;

import at.borrowhub.app.api.ApiPaths;
import at.borrowhub.app.api.HealthController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest(properties = "spring.web.resources.static-locations=classpath:/frontend-fixture/")
@AutoConfigureMockMvc
class FrontendRoutingConfigTest {

    @Autowired
    private MockMvcTester mockMvc;

    @Test
    void servesIndexForFrontendRoutes() {
        assertThat(mockMvc.get().uri("/login"))
            .hasStatusOk()
            .bodyText().contains("<app-root>");
        assertThat(mockMvc.get().uri("/some/nested/route"))
            .hasStatusOk()
            .bodyText().contains("<app-root>");
    }

    @Test
    void servesExistingStaticFiles() {
        assertThat(mockMvc.get().uri("/main.js"))
            .hasStatusOk()
            .bodyText().contains("fixture");
    }

    @Test
    void keepsApiResponses() {
        assertThat(mockMvc.get().uri(HealthController.HEALTH_PATH))
            .hasStatusOk()
            .bodyText().doesNotContain("<app-root>");
        assertThat(mockMvc.get().uri(ApiPaths.API_PATH + "/unknown").with(user("alice")))
            .hasStatus(404);
    }
}
