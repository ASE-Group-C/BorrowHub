package at.borrowhub.domain.user;

public interface PasswordVerifier {

    boolean matches(String password, String passwordHash);
}
