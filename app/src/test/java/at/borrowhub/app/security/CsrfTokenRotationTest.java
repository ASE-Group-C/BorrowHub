package at.borrowhub.app.security;

import at.borrowhub.app.api.AuthController;
import at.borrowhub.app.api.HealthController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CsrfTokenRotationTest {

    private static final String PASSWORD = "correct-horse";

    private final String username = "borrower-" + UUID.randomUUID().toString().substring(0, 8);
    private final CookieManager cookies = new CookieManager();
    private final HttpClient browser = HttpClient.newBuilder().cookieHandler(cookies).build();

    @LocalServerPort
    private int port;

    @BeforeEach
    void receiveInitialToken() throws IOException, InterruptedException {
        send(request(HealthController.HEALTH_PATH).GET());
    }

    @Test
    void changesTokenOnRegistration() throws IOException, InterruptedException {
        String initialToken = currentToken();

        assertThat(register(initialToken)).isEqualTo(201);

        assertThat(currentToken()).isNotEqualTo(initialToken);
    }

    @Test
    void changesTokenOnLogin() throws IOException, InterruptedException {
        register(currentToken());
        String tokenBeforeLogin = currentToken();

        assertThat(logIn(tokenBeforeLogin)).isEqualTo(200);

        assertThat(currentToken()).isNotEqualTo(tokenBeforeLogin);
    }

    @Test
    void acceptsOnlyNewTokenAfterLogin() throws IOException, InterruptedException {
        register(currentToken());
        String tokenBeforeLogin = currentToken();
        logIn(tokenBeforeLogin);

        assertThat(logIn(tokenBeforeLogin)).isEqualTo(403);
        assertThat(logIn(currentToken())).isEqualTo(200);
    }

    private int register(final String token) throws IOException, InterruptedException {
        return post(AuthController.REGISTER_PATH, token, """
            {"username": "%s", "email": "%s@example.com", "password": "%s"}
            """.formatted(username, username, PASSWORD));
    }

    private int logIn(final String token) throws IOException, InterruptedException {
        return post(AuthController.LOGIN_PATH, token, """
            {"username": "%s", "password": "%s"}
            """.formatted(username, PASSWORD));
    }

    private int post(final String path, final String token, final String body)
        throws IOException, InterruptedException {
        return send(request(AuthController.BASE_PATH + path)
            .header("Content-Type", "application/json")
            .header("X-XSRF-TOKEN", token)
            .POST(HttpRequest.BodyPublishers.ofString(body)));
    }

    private HttpRequest.Builder request(final String path) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/borrow-hub" + path));
    }

    private int send(final HttpRequest.Builder request) throws IOException, InterruptedException {
        return browser.send(request.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    private String currentToken() {
        return cookies.getCookieStore().getCookies().stream()
            .filter(cookie -> cookie.getName().equals("XSRF-TOKEN"))
            .map(HttpCookie::getValue)
            .findFirst()
            .orElseThrow();
    }
}
