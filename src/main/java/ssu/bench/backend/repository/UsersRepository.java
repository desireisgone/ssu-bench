package ssu.bench.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ssu.bench.backend.models.User;

import java.util.Optional;

public interface UsersRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);

    @Query("SELECT u.username FROM User u JOIN Bid b WHERE b.task.id = ?1 AND b.status = 'ACCEPTED'")
    Optional<String> findExecutorUsernameByTaskId(long taskId);
}
