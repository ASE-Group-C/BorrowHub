package at.borrowhub.domain.user;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public class AuthenticationInteractor {

    private final UserRepository userRepository;
    private final PasswordVerifier passwordVerifier;

    public AuthenticationInteractor(final UserRepository userRepository, final PasswordVerifier passwordVerifier) {
        this.userRepository = userRepository;
        this.passwordVerifier = passwordVerifier;
    }

    public User register(final String username, final String email, final String passwordHash) {
        User user = User.newBorrower(toLowerCase(username), toLowerCase(email), passwordHash);
        requireUnique(user);
        userRepository.add(user);
        return user;
    }

    public User logIn(final String username, final String password) {
        return userRepository.findByUsername(toLowerCase(username))
            .filter(user -> passwordVerifier.matches(password, user.passwordHash()))
            .orElseThrow(InvalidCredentialsException::new);
    }

    public Optional<User> findUser(final UUID id) {
        return userRepository.findById(id);
    }

    private void requireUnique(final User user) {
        if (userRepository.existsByUsername(user.username())) {
            throw UserAlreadyExistsException.forUsername();
        }
        if (userRepository.existsByEmail(user.email())) {
            throw UserAlreadyExistsException.forEmail();
        }
    }

    private static String toLowerCase(final String value) {
        return value.toLowerCase(Locale.ROOT);
    }
}
