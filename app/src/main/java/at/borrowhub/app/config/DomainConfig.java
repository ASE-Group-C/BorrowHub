package at.borrowhub.app.config;

import at.borrowhub.domain.equipment.CatalogInteractor;
import at.borrowhub.domain.equipment.EquipmentRepository;
import at.borrowhub.domain.equipment.EquipmentUnitRepository;
import at.borrowhub.domain.user.AuthenticationInteractor;
import at.borrowhub.domain.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DomainConfig {

    @Bean
    AuthenticationInteractor authenticationInteractor(final UserRepository userRepository,
                                                      final PasswordEncoder passwordEncoder) {
        return new AuthenticationInteractor(userRepository, passwordEncoder::matches);
    }

    @Bean
    CatalogInteractor catalogInteractor(EquipmentRepository equipmentRepository,
                                        EquipmentUnitRepository equipmentUnitRepository) {
        return new CatalogInteractor(equipmentRepository, equipmentUnitRepository);
    }
}
