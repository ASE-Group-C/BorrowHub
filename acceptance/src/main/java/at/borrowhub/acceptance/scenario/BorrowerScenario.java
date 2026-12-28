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
        String username = borrowerDriver.register();
        borrowerDriver.assertRegistered(username);
    }

    @Test
    void loggedInAfterRegistration() {
        String username = borrowerDriver.register();
        borrowerDriver.assertLoggedIn(username);
    }

    @Test
    void logIn() {
        String username = borrowerDriver.register();
        borrowerDriver.register();
        borrowerDriver.logIn(username);
        borrowerDriver.assertLoggedIn(username);
    }

    @Test
    void rejectLoginWithWrongPassword() {
        String username = borrowerDriver.register();
        borrowerDriver.assertLoginWithWrongPasswordRejected(username);
    }
}
