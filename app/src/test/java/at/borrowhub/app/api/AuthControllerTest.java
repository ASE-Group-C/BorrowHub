package at.borrowhub.app.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    private static final String PASSWORD = "correct-horse";

    @Autowired
    private MockMvcTester mockMvc;

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void deleteUsers() {
        jdbcClient.sql("delete from app_user").update();
    }

    @Test
    void storesBorrowerWithHashedPassword() {
        assertThat(register("alice", "alice@example.com", PASSWORD))
            .hasStatus(201)
            .bodyJson()
            .doesNotHavePath("$.password")
            .doesNotHavePath("$.passwordHash")
            .extractingPath("$.role").isEqualTo("BORROWER");

        Map<String, Object> user = storedUser("alice");
        assertThat(user).containsEntry("email", "alice@example.com").containsEntry("role", "BORROWER");
        assertThat(passwordEncoder.matches(PASSWORD, (String) user.get("password_hash"))).isTrue();
    }

    @Test
    void ignoresRoleSentByClient() {
        assertThat(post("""
            {"username": "mallory", "email": "mallory@example.com", "password": "correct-horse",
             "role": "LIBRARY_MANAGER"}
            """)).hasStatus(201);

        assertThat(storedUser("mallory")).containsEntry("role", "BORROWER");
    }

    @Test
    void reportsTakenUsernameAndEmailAsConflict() {
        register("alice", "alice@example.com", PASSWORD);

        assertThat(register("alice", "other@example.com", PASSWORD))
            .hasStatus(409)
            .bodyJson().extractingPath("$.errors.username").isEqualTo("Username is already taken");
        assertThat(register("other", "alice@example.com", PASSWORD))
            .hasStatus(409)
            .bodyJson().extractingPath("$.errors.email").isEqualTo("Email is already registered");
    }

    @Test
    void reportsAllInvalidFieldsAsBadRequest() {
        assertThat(register("a b c", "not-an-email", "short"))
            .hasStatus(400)
            .bodyJson().extractingPath("$.errors").isEqualTo(Map.of(
                "username", "Username may only contain letters, digits, dots, underscores and hyphens",
                "email", "Enter a valid email address",
                "password", "Password must be 8 to 128 characters long"));
    }

    @Test
    void reportsMissingFieldsAsBadRequest() {
        assertThat(post("{}"))
            .hasStatus(400)
            .bodyJson().extractingPath("$.errors").isEqualTo(Map.of(
                "username", "Username is required",
                "email", "Email is required",
                "password", "Password is required"));
    }

    @Test
    void acceptsLongPasswordWithMultiByteCharacters() {
        assertThat(register("alice", "alice@example.com", "ä".repeat(128))).hasStatus(201);
    }

    @Test
    void requiresAuthenticationForOtherApiPaths() {
        assertThat(mockMvc.get().uri("/api/test")).hasStatus(401);
    }

    @Test
    void rejectsRequestWithoutCsrfToken() {
        assertThat(mockMvc.post().uri("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON).content("{}")).hasStatus(403);
    }

    private MvcTestResult register(final String username, final String email, final String password) {
        return post("""
            {"username": "%s", "email": "%s", "password": "%s"}
            """.formatted(username, email, password));
    }

    private MvcTestResult post(final String body) {
        return mockMvc.post().uri("/api/auth/register").with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }

    private Map<String, Object> storedUser(final String username) {
        return jdbcClient.sql("select * from app_user where username = ?").param(username).query().singleRow();
    }
}
