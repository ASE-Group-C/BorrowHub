package at.borrowhub.app.persistence;

import at.borrowhub.domain.user.User;
import at.borrowhub.domain.user.UserAlreadyExistsException;
import at.borrowhub.domain.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class DatabaseUserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserJpaRepository jpaRepository;

    @BeforeEach
    void storeAlice() {
        jpaRepository.deleteAll();
        userRepository.add(user("alice", "alice@example.com"));
    }

    @Test
    void reportsUsernameTakenByConcurrentRegistration() {
        assertThatThrownBy(() -> userRepository.add(user("alice", "other@example.com")))
            .isInstanceOf(UserAlreadyExistsException.class)
            .hasMessage("Username is already taken");
    }

    @Test
    void reportsEmailTakenByConcurrentRegistration() {
        assertThatThrownBy(() -> userRepository.add(user("other", "alice@example.com")))
            .isInstanceOf(UserAlreadyExistsException.class)
            .hasMessage("Email is already registered");
    }

    private static User user(final String username, final String email) {
        return User.newBorrower(username, email, "hash");
    }
}
