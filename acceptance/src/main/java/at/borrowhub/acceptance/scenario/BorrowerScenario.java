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
}
