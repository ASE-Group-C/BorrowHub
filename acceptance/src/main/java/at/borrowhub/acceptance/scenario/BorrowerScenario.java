package at.borrowhub.acceptance.scenario;

import at.borrowhub.acceptance.driver.BorrowerDriver;
import org.junit.jupiter.api.Test;

abstract class BorrowerScenario {

    final BorrowerDriver borrowerDriver;

    BorrowerScenario(final BorrowerDriver borrowerDriverToUse) {
        this.borrowerDriver = borrowerDriverToUse;
    }

    @Test
    void register() {
        String userId = borrowerDriver.register();
        borrowerDriver.assertRegistered(userId);
    }

    @Test
    void loggedInAfterRegistration() {
        String userId = borrowerDriver.register();
        borrowerDriver.assertLoggedIn(userId);
    }

    @Test
    void logIn() {
        String userId = borrowerDriver.register();
        borrowerDriver.register();
        borrowerDriver.logIn(userId);
        borrowerDriver.assertLoggedIn(userId);
    }

    @Test
    void rejectLoginWithWrongPassword() {
        String userId = borrowerDriver.register();
        borrowerDriver.assertLoginWithWrongPasswordRejected(userId);
    }
}
