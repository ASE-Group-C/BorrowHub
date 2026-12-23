package at.borrowhub.domain.user;

public final class UserAlreadyExistsException extends RuntimeException {

    private final String field;

    private UserAlreadyExistsException(final String field, final String message) {
        super(message);
        this.field = field;
    }

    public static UserAlreadyExistsException forUsername() {
        return new UserAlreadyExistsException("username", "Username is already taken");
    }

    public static UserAlreadyExistsException forEmail() {
        return new UserAlreadyExistsException("email", "Email is already registered");
    }

    public String getField() {
        return field;
    }
}
