package at.borrowhub.app.api;

import at.borrowhub.domain.user.AuthenticationInteractor;
import at.borrowhub.domain.user.Role;
import at.borrowhub.domain.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationInteractor authenticationInteractor;
    private final PasswordEncoder passwordEncoder;

    public AuthController(final AuthenticationInteractor authenticationInteractor,
                          final PasswordEncoder passwordEncoder) {
        this.authenticationInteractor = authenticationInteractor;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@Valid @RequestBody final RegisterRequest request) {
        String passwordHash = passwordEncoder.encode(request.password());
        User user = authenticationInteractor.register(request.username(), request.email(), passwordHash);
        return RegisterResponse.from(user);
    }

    public record RegisterRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 30, message = "Username must be {min} to {max} characters long")
        @Pattern(regexp = "[A-Za-z0-9._-]*",
            message = "Username may only contain letters, digits, dots, underscores and hyphens")
        String username,

        @NotBlank(message = "Email is required")
        @Size(max = 254, message = "Email must be at most {max} characters long")
        @Email(message = "Enter a valid email address")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 128, message = "Password must be {min} to {max} characters long")
        String password) {
    }

    public record RegisterResponse(UUID id, String username, String email, Role role) {

        static RegisterResponse from(final User user) {
            return new RegisterResponse(user.id(), user.username(), user.email(), user.role());
        }
    }
}
