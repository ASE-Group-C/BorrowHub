package at.borrowhub.acceptance.driver;

public interface BorrowerDriver {

    String register();

    void assertRegistered(String userId);

    void logIn(String userId);

    void assertLoggedIn(String userId);

    void assertLoginWithWrongPasswordRejected(String userId);
}
