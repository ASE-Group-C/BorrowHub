package at.borrowhub.domain.user;

public interface UserRepository {

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    void add(User user);
}
