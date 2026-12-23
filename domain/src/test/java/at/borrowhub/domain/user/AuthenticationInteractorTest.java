package at.borrowhub.domain.user;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthenticationInteractorTest {

    private final InMemoryUserRepository userRepository = new InMemoryUserRepository();
    private final AuthenticationInteractor interactor = new AuthenticationInteractor(
        userRepository, (password, passwordHash) -> passwordHash.equals("hash of " + password));

    @Test
    void registersBorrowerWithLowerCaseUsernameAndEmail() {
        User user = interactor.register("Alice", "Alice@Example.com", "hash");

        assertThat(user.username()).isEqualTo("alice");
        assertThat(user.email()).isEqualTo("alice@example.com");
        assertThat(user.passwordHash()).isEqualTo("hash");
        assertThat(user.role()).isEqualTo(Role.BORROWER);
        assertThat(userRepository.users).containsExactly(user);
    }

    @Test
    void rejectsTakenUsernameIgnoringCase() {
        interactor.register("alice", "alice@example.com", "hash");

        assertThatThrownBy(() -> interactor.register("ALICE", "other@example.com", "hash"))
            .isInstanceOf(UserAlreadyExistsException.class)
            .hasMessage("Username is already taken");
        assertThat(userRepository.users).hasSize(1);
    }

    @Test
    void rejectsTakenEmailIgnoringCase() {
        interactor.register("alice", "alice@example.com", "hash");

        assertThatThrownBy(() -> interactor.register("other", "ALICE@example.com", "hash"))
            .isInstanceOf(UserAlreadyExistsException.class)
            .hasMessage("Email is already registered");
        assertThat(userRepository.users).hasSize(1);
    }

    @Test
    void logsInWithCorrectPasswordIgnoringUsernameCase() {
        User user = interactor.register("alice", "alice@example.com", "hash of secret");

        assertThat(interactor.logIn("ALICE", "secret")).isEqualTo(user);
    }

    @Test
    void rejectsWrongPassword() {
        interactor.register("alice", "alice@example.com", "hash of secret");

        assertThatThrownBy(() -> interactor.logIn("alice", "wrong"))
            .isInstanceOf(InvalidCredentialsException.class)
            .hasMessage("Username or password is incorrect");
    }

    @Test
    void rejectsUnknownUsernameWithSameMessage() {
        assertThatThrownBy(() -> interactor.logIn("unknown", "secret"))
            .isInstanceOf(InvalidCredentialsException.class)
            .hasMessage("Username or password is incorrect");
    }

    @Test
    void findsRegisteredUserById() {
        User user = interactor.register("alice", "alice@example.com", "hash");

        assertThat(interactor.findUser(user.id())).contains(user);
    }

    private static final class InMemoryUserRepository implements UserRepository {

        private final List<User> users = new ArrayList<>();

        @Override
        public boolean existsByUsername(final String username) {
            return users.stream().anyMatch(user -> user.username().equals(username));
        }

        @Override
        public boolean existsByEmail(final String email) {
            return users.stream().anyMatch(user -> user.email().equals(email));
        }

        @Override
        public Optional<User> findById(final UUID id) {
            return users.stream().filter(user -> user.id().equals(id)).findFirst();
        }

        @Override
        public Optional<User> findByUsername(final String username) {
            return users.stream().filter(user -> user.username().equals(username)).findFirst();
        }

        @Override
        public void add(final User user) {
            users.add(user);
        }
    }
}
