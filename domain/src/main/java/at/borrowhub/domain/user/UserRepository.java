package at.borrowhub.domain.user;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findById(UUID id);

    Optional<User> findByUsername(String username);

    void add(User user);
}
