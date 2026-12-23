package at.borrowhub.acceptance.scenario;

import at.borrowhub.acceptance.driver.AppBorrowerDriver;
import at.borrowhub.app.BorrowHubApplication;
import at.borrowhub.domain.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest(classes = BorrowHubApplication.class)
@AutoConfigureMockMvc
class AppBorrowerScenarioTest extends BorrowerScenario {

    @Autowired
    AppBorrowerScenarioTest(final MockMvcTester mockMvc, final UserRepository userRepository) {
        super(new AppBorrowerDriver(mockMvc, userRepository));
    }
}
