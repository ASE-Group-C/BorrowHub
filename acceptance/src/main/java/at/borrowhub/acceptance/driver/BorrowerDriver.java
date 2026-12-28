package at.borrowhub.acceptance.driver;

public interface BorrowerDriver {

    String register();

    void assertRegistered(String username);

    void logIn(String username);

    void assertLoggedIn(String username);

    void assertLoginWithWrongPasswordRejected(String username);
}
