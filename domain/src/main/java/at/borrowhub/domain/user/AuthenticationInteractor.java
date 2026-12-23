package at.borrowhub.domain.user;

import java.util.Locale;

public class AuthenticationInteractor {

    private final UserRepository userRepository;

    public AuthenticationInteractor(final UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(final String username, final String email, final String passwordHash) {
        User user = User.newBorrower(toLowerCase(username), toLowerCase(email), passwordHash);
        requireUnique(user);
        userRepository.add(user);
        return user;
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
