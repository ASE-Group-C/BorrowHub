package at.borrowhub.acceptance.driver;

import at.borrowhub.domain.user.AuthenticationInteractor;
import at.borrowhub.domain.user.InMemoryUserRepository;
import at.borrowhub.domain.user.InvalidCredentialsException;
import at.borrowhub.domain.user.Role;
import at.borrowhub.domain.user.User;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class DomainBorrowerDriver implements BorrowerDriver {

    private static final String PASSWORD = "correct-horse";
    private static final String WRONG_PASSWORD = "wrong-horse";

    private final AuthenticationInteractor authenticationInteractor = new AuthenticationInteractor(
        new InMemoryUserRepository(), (password, passwordHash) -> passwordHash.equals(hash(password)));

    private int registeredUsers;
    private User loggedInUser;

    @Override
    public String register() {
        registeredUsers++;
        String username = "borrower" + registeredUsers;
        loggedInUser = authenticationInteractor.register(username, username + "@example.com", hash(PASSWORD));
        return loggedInUser.id().toString();
    }

    @Override
    public void assertRegistered(final String userId) {
        assertThat(findUser(userId).role()).isEqualTo(Role.BORROWER);
    }

    @Override
    public void logIn(final String userId) {
        loggedInUser = authenticationInteractor.logIn(findUser(userId).username(), PASSWORD);
    }

    @Override
    public void assertLoggedIn(final String userId) {
        assertThat(loggedInUser).isEqualTo(findUser(userId));
    }

    @Override
    public void assertLoginWithWrongPasswordRejected(final String userId) {
        String username = findUser(userId).username();
        assertThatThrownBy(() -> authenticationInteractor.logIn(username, WRONG_PASSWORD))
            .isInstanceOf(InvalidCredentialsException.class);
    }

    private User findUser(final String userId) {
        return authenticationInteractor.findUser(UUID.fromString(userId)).orElseThrow();
    }

    private static String hash(final String password) {
        return "hash of " + password;
    }
}
