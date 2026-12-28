package at.borrowhub.acceptance.scenario;

import at.borrowhub.acceptance.driver.DomainBorrowerDriver;

class DomainBorrowerScenarioTest extends BorrowerScenario {

    DomainBorrowerScenarioTest() {
        super(new DomainBorrowerDriver());
    }
}
