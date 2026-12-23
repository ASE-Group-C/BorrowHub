package at.borrowhub.domain.user;

import java.util.UUID;

public record User(UUID id, String username, String email, String passwordHash, Role role) {

    public static User newBorrower(final String username, final String email, final String passwordHash) {
        return new User(UUID.randomUUID(), username, email, passwordHash, Role.BORROWER);
    }
}
