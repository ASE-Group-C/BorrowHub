package at.borrowhub.app.persistence;

import at.borrowhub.domain.user.User;
import at.borrowhub.domain.user.UserAlreadyExistsException;
import at.borrowhub.domain.user.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
class DatabaseUserRepository implements UserRepository {

    private final UserJpaRepository jpaRepository;

    DatabaseUserRepository(final UserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public boolean existsByUsername(final String username) {
        return jpaRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(final String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public Optional<User> findById(final UUID id) {
        return jpaRepository.findById(id).map(UserEntity::toUser);
    }

    @Override
    public Optional<User> findByUsername(final String username) {
        return jpaRepository.findByUsername(username).map(UserEntity::toUser);
    }

    @Override
    public void add(final User user) {
        try {
            jpaRepository.saveAndFlush(UserEntity.from(user));
        } catch (DataIntegrityViolationException e) {
            throw translate(e, user);
        }
    }

    private RuntimeException translate(final DataIntegrityViolationException exception, final User user) {
        if (existsByUsername(user.username())) {
            return UserAlreadyExistsException.forUsername();
        }
        if (existsByEmail(user.email())) {
            return UserAlreadyExistsException.forEmail();
        }
        return exception;
    }
}
