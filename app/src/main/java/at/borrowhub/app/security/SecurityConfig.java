package at.borrowhub.app.security;

import at.borrowhub.app.SystemVersionController;
import at.borrowhub.app.api.ApiPaths;
import at.borrowhub.app.api.AuthController;
import at.borrowhub.app.api.HealthController;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(final HttpSecurity http) {
        return http
            .csrf(CsrfConfigurer::spa)
            .requestCache(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .authorizeHttpRequests(requests -> requests
                .requestMatchers(HttpMethod.POST,
                    AuthController.BASE_PATH + AuthController.REGISTER_PATH,
                    AuthController.BASE_PATH + AuthController.LOGIN_PATH).permitAll()
                .requestMatchers(HttpMethod.GET,
                    HealthController.HEALTH_PATH,
                    SystemVersionController.BASE_PATH + SystemVersionController.VERSION_PATH).permitAll()
                .requestMatchers(ApiPaths.API_PATH + "/**").authenticated()
                .anyRequest().permitAll())
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }
}
