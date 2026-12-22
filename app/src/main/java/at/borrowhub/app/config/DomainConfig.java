package at.borrowhub.app.config;

import at.borrowhub.domain.user.AuthenticationInteractor;
import at.borrowhub.domain.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    AuthenticationInteractor authenticationInteractor(final UserRepository userRepository) {
        return new AuthenticationInteractor(userRepository);
    }
}
