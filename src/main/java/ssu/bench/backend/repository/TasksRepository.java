package ssu.bench.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ssu.bench.backend.models.Task;

import java.util.List;

public interface TasksRepository extends JpaRepository<Task, Long> {
    @Query("SELECT t FROM Task t WHERE t.consumer.id = ?1")
    List<Task> findTasksByConsumerId(int consumerId);

    @Query("SELECT t FROM Task t JOIN User u WHERE u.username = ?1")
    List<Task> findTasksByConsumerUsername(String consumerUsername);

    @Query("SELECT t FROM Task t JOIN Bid b WHERE b.user.id = ?1 AND b.status = 'ACCEPTED'")
    List<Task> findTasksByExecutorId(int executorId);

    @Query("SELECT t FROM Task t JOIN Bid b JOIN b.user u WHERE u.username = ?1 AND b.status = 'ACCEPTED'")
    List<Task> findTasksByExecutorUsername(String executorUsername);
}
