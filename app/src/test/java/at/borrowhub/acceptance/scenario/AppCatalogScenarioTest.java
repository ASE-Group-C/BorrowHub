package at.borrowhub.acceptance.scenario;

import at.borrowhub.acceptance.driver.AppCatalogDriver;
import at.borrowhub.app.BorrowHubApplication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(classes = BorrowHubApplication.class)
@AutoConfigureMockMvc
class AppCatalogScenarioTest extends CatalogScenario {

    @Autowired
    AppCatalogScenarioTest(MockMvcTester mockMvc, JsonMapper jsonMapper) {
        super(new AppCatalogDriver(mockMvc, jsonMapper));
    }
}
