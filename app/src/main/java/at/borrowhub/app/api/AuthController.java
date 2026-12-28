package at.borrowhub.app.api;

import at.borrowhub.app.security.SessionAuthenticator;
import at.borrowhub.domain.user.AuthenticationInteractor;
import at.borrowhub.domain.user.Role;
import at.borrowhub.domain.user.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping(AuthController.BASE_PATH)
public class AuthController {

    public static final String BASE_PATH = ApiPaths.API_PATH + "/auth";
    public static final String REGISTER_PATH = "/register";
    public static final String LOGIN_PATH = "/login";
    public static final String CURRENT_USER_PATH = "/me";

    private final AuthenticationInteractor authenticationInteractor;
    private final PasswordEncoder passwordEncoder;
    private final SessionAuthenticator sessionAuthenticator;

    public AuthController(final AuthenticationInteractor authenticationInteractor,
                          final PasswordEncoder passwordEncoder,
                          final SessionAuthenticator sessionAuthenticator) {
        this.authenticationInteractor = authenticationInteractor;
        this.passwordEncoder = passwordEncoder;
        this.sessionAuthenticator = sessionAuthenticator;
    }

    @PostMapping(REGISTER_PATH)
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody final RegisterRequest registration,
                                 final HttpServletRequest request, final HttpServletResponse response) {
        String passwordHash = passwordEncoder.encode(registration.password());
        User user = authenticationInteractor.register(registration.username(), registration.email(), passwordHash);
        sessionAuthenticator.logIn(user, request, response);
        return UserResponse.from(user);
    }

    @PostMapping(LOGIN_PATH)
    public UserResponse logIn(@Valid @RequestBody final LoginRequest credentials,
                              final HttpServletRequest request, final HttpServletResponse response) {
        User user = authenticationInteractor.logIn(credentials.username(), credentials.password());
        sessionAuthenticator.logIn(user, request, response);
        return UserResponse.from(user);
    }

    @GetMapping(CURRENT_USER_PATH)
    public UserResponse currentUser(@AuthenticationPrincipal final UUID userId,
                                    final HttpServletRequest request) {
        return authenticationInteractor.findUser(userId)
            .map(UserResponse::from)
            .orElseThrow(() -> {
                sessionAuthenticator.logOut(request);
                return new ResponseStatusException(HttpStatus.UNAUTHORIZED);
            });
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

    public record LoginRequest(
        @NotBlank(message = "Username is required") String username,
        @NotBlank(message = "Password is required") String password) {
    }

    public record UserResponse(UUID id, String username, String email, Role role) {

        static UserResponse from(final User user) {
            return new UserResponse(user.id(), user.username(), user.email(), user.role());
        }
    }
}
