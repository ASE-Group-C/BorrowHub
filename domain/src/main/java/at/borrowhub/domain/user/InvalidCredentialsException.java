package at.borrowhub.domain.user;

public final class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Username or password is incorrect");
    }
}
