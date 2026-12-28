package at.borrowhub.acceptance.driver;

import at.borrowhub.domain.user.AuthenticationInteractor;
import at.borrowhub.domain.user.InMemoryUserRepository;
import at.borrowhub.domain.user.InvalidCredentialsException;
import at.borrowhub.domain.user.Role;
import at.borrowhub.domain.user.User;
import at.borrowhub.domain.user.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class DomainBorrowerDriver implements BorrowerDriver {

    private static final String PASSWORD = "correct-horse";
    private static final String WRONG_PASSWORD = "wrong-horse";

    private final UserRepository userRepository = new InMemoryUserRepository();
    private final AuthenticationInteractor authenticationInteractor = new AuthenticationInteractor(
        userRepository, (password, passwordHash) -> passwordHash.equals(hash(password)));

    private int registeredUsers;
    private User loggedInUser;

    @Override
    public String register() {
        registeredUsers++;
        String username = "borrower" + registeredUsers;
        loggedInUser = authenticationInteractor.register(username, username + "@example.com", hash(PASSWORD));
        return loggedInUser.username();
    }

    @Override
    public void assertRegistered(final String username) {
        assertThat(findUser(username).role()).isEqualTo(Role.BORROWER);
    }

    @Override
    public void logIn(final String username) {
        loggedInUser = authenticationInteractor.logIn(username, PASSWORD);
    }

    @Override
    public void assertLoggedIn(final String username) {
        assertThat(loggedInUser).isEqualTo(findUser(username));
    }

    @Override
    public void assertLoginWithWrongPasswordRejected(final String username) {
        assertThatThrownBy(() -> authenticationInteractor.logIn(username, WRONG_PASSWORD))
            .isInstanceOf(InvalidCredentialsException.class);
    }

    private User findUser(final String username) {
        return userRepository.findByUsername(username).orElseThrow();
    }

    private static String hash(final String password) {
        return "hash of " + password;
    }
}
