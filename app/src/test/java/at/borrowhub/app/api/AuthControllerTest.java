package at.borrowhub.app.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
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
        assertThat(mockMvc.get().uri(ApiPaths.API_PATH + "/unknown")).hasStatus(401);
    }

    @Test
    void logsInAfterRegistration() {
        MvcTestResult registration = register("alice", "alice@example.com", PASSWORD);

        assertThat(currentUser(sessionOf(registration)))
            .hasStatus(200).bodyJson().extractingPath("$.username").isEqualTo("alice");
    }

    @Test
    void logsInWithCorrectPassword() {
        register("alice", "alice@example.com", PASSWORD);

        MvcTestResult login = logIn("alice", PASSWORD);

        assertThat(login).hasStatus(200).bodyJson().extractingPath("$.username").isEqualTo("alice");
        assertThat(currentUser(sessionOf(login)))
            .hasStatus(200).bodyJson().extractingPath("$.username").isEqualTo("alice");
    }

    @Test
    void changesSessionIdOnLogin() {
        register("alice", "alice@example.com", PASSWORD);
        MockHttpSession session = new MockHttpSession();
        String idBeforeLogin = session.getId();

        logIn("alice", PASSWORD, session);

        assertThat(session.getId()).isNotEqualTo(idBeforeLogin);
    }

    @Test
    void rejectsWrongPasswordAndUnknownUsernameAlike() {
        register("alice", "alice@example.com", PASSWORD);

        assertThat(logIn("alice", "wrong-password"))
            .hasStatus(401)
            .bodyJson().extractingPath("$.detail").isEqualTo("Username or password is incorrect");
        assertThat(logIn("unknown", PASSWORD))
            .hasStatus(401)
            .bodyJson().extractingPath("$.detail").isEqualTo("Username or password is incorrect");
    }

    @Test
    void reportsMissingCredentialsAsBadRequest() {
        assertThat(post(AuthController.BASE_PATH + AuthController.LOGIN_PATH, "{}", new MockHttpSession()))
            .hasStatus(400)
            .bodyJson().extractingPath("$.errors").isEqualTo(Map.of(
                "username", "Username is required",
                "password", "Password is required"));
    }

    @Test
    void reportsNoCurrentUserWithoutLogin() {
        assertThat(currentUser(new MockHttpSession())).hasStatus(401);
    }

    @Test
    void reportsNoCurrentUserWhenUserNoLongerExists() {
        register("alice", "alice@example.com", PASSWORD);
        MockHttpSession session = sessionOf(logIn("alice", PASSWORD));
        deleteUsers();

        assertThat(currentUser(session)).hasStatus(401);
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void rejectsRequestWithoutCsrfToken() {
        assertThat(mockMvc.post().uri(AuthController.BASE_PATH + AuthController.REGISTER_PATH)
            .contentType(MediaType.APPLICATION_JSON).content("{}")).hasStatus(403);
    }

    private MvcTestResult register(final String username, final String email, final String password) {
        return post("""
            {"username": "%s", "email": "%s", "password": "%s"}
            """.formatted(username, email, password));
    }

    private MvcTestResult logIn(final String username, final String password) {
        return logIn(username, password, new MockHttpSession());
    }

    private MvcTestResult logIn(final String username, final String password, final MockHttpSession session) {
        return post(AuthController.BASE_PATH + AuthController.LOGIN_PATH, """
            {"username": "%s", "password": "%s"}
            """.formatted(username, password), session);
    }

    private MvcTestResult currentUser(final MockHttpSession session) {
        return mockMvc.get()
            .uri(AuthController.BASE_PATH + AuthController.CURRENT_USER_PATH).session(session).exchange();
    }

    private static MockHttpSession sessionOf(final MvcTestResult result) {
        return (MockHttpSession) result.getRequest().getSession();
    }

    private MvcTestResult post(final String body) {
        return post(AuthController.BASE_PATH + AuthController.REGISTER_PATH, body, new MockHttpSession());
    }

    private MvcTestResult post(final String uri, final String body, final MockHttpSession session) {
        return mockMvc.post().uri(uri).session(session).with(csrf())
            .with(request -> {
                request.setRequestedSessionId(session.getId());
                return request;
            })
            .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }

    private Map<String, Object> storedUser(final String username) {
        return jdbcClient.sql("select * from app_user where username = ?").param(username).query().singleRow();
    }
}
