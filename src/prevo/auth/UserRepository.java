package prevo.auth;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findById(int id);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    boolean existsByNimOrEmail(String nim, String email);

    int save(User user);

    void updateActive(int userId, boolean active);

    default void markVerified(int userId) {
    }
}