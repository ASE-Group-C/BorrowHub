package at.borrowhub.acceptance.scenario;

import at.borrowhub.acceptance.driver.DomainCatalogDriver;

class DomainCatalogScenarioTest extends CatalogScenario {

    DomainCatalogScenarioTest() {
        super(new DomainCatalogDriver());
    }
}
