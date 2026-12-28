package at.borrowhub.acceptance.driver;

import at.borrowhub.app.api.AuthController;
import at.borrowhub.app.api.AuthController.UserResponse;
import at.borrowhub.domain.user.Role;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

public class AppBorrowerDriver implements BorrowerDriver {

    private static final String PASSWORD = "correct-horse";
    private static final String WRONG_PASSWORD = "wrong-horse";

    private final MockMvcTester mockMvc;
    private final MockHttpSession session = new MockHttpSession();

    public AppBorrowerDriver(final MockMvcTester mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Override
    public String register() {
        String username = "borrower-" + UUID.randomUUID().toString().substring(0, 8);
        MvcTestResult registration = post(AuthController.BASE_PATH + AuthController.REGISTER_PATH, """
            {"username": "%s", "email": "%s@example.com", "password": "%s"}
            """.formatted(username, username, PASSWORD));
        assertThat(registration).hasStatus(201);
        return userIn(registration).username();
    }

    @Override
    public void assertRegistered(final String username) {
        MvcTestResult freshLogin = mockMvc.post()
            .uri(AuthController.BASE_PATH + AuthController.LOGIN_PATH)
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"username": "%s", "password": "%s"}
                """.formatted(username, PASSWORD))
            .exchange();
        assertThat(freshLogin).hasStatus(200);
        UserResponse user = userIn(freshLogin);
        assertThat(user.username()).isEqualTo(username);
        assertThat(user.role()).isEqualTo(Role.BORROWER);
    }

    @Override
    public void logIn(final String username) {
        assertThat(logIn(username, PASSWORD)).hasStatus(200);
    }

    @Override
    public void assertLoggedIn(final String username) {
        MvcTestResult currentUser = mockMvc.get()
            .uri(AuthController.BASE_PATH + AuthController.CURRENT_USER_PATH).session(session).exchange();
        assertThat(currentUser).hasStatus(200);
        assertThat(userIn(currentUser).username()).isEqualTo(username);
    }

    @Override
    public void assertLoginWithWrongPasswordRejected(final String username) {
        assertThat(logIn(username, WRONG_PASSWORD)).hasStatus(401);
    }

    private MvcTestResult logIn(final String username, final String password) {
        return post(AuthController.BASE_PATH + AuthController.LOGIN_PATH, """
            {"username": "%s", "password": "%s"}
            """.formatted(username, password));
    }

    private MvcTestResult post(final String uri, final String body) {
        return mockMvc.post().uri(uri).session(session).with(csrf())
            .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }

    private static UserResponse userIn(final MvcTestResult result) {
        return assertThat(result).bodyJson().convertTo(UserResponse.class).actual();
    }
}
