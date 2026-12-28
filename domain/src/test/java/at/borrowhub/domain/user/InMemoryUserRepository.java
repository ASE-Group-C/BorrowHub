package at.borrowhub.domain.user;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class InMemoryUserRepository implements UserRepository {

    private final List<User> users = new ArrayList<>();

    @Override
    public boolean existsByUsername(final String username) {
        return findByUsername(username).isPresent();
    }

    @Override
    public boolean existsByEmail(final String email) {
        return users.stream().anyMatch(user -> user.email().equals(email));
    }

    @Override
    public Optional<User> findById(final UUID id) {
        return users.stream().filter(user -> user.id().equals(id)).findFirst();
    }

    @Override
    public Optional<User> findByUsername(final String username) {
        return users.stream().filter(user -> user.username().equals(username)).findFirst();
    }

    @Override
    public void add(final User user) {
        users.add(user);
    }

    List<User> users() {
        return List.copyOf(users);
    }
}
