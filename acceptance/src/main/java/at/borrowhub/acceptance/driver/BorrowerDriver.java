package at.borrowhub.acceptance.driver;

public interface BorrowerDriver {

    String register();

    void assertRegistered(String userId);
}
