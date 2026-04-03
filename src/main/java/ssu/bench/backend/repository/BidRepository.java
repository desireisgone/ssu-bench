package ssu.bench.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import ssu.bench.backend.enums.BidStatus;
import ssu.bench.backend.models.Bid;

import java.util.List;

public interface BidRepository extends JpaRepository<Bid, Long> {
    @Query("SELECT b FROM Bid b WHERE b.user.id = ?1")
    List<Bid> findBidsByExecutorId(int executorId);

    List<Bid> findBidsByTaskId(long taskId);

    @Query(value = "SELECT b FROM Bid b JOIN FETCH b.user JOIN FETCH b.task WHERE b.task.id = ?1",
            countQuery = "SELECT count(b) FROM Bid b WHERE b.task.id = ?1")
    Page<Bid> findBidsByTaskId(long taskId, Pageable pageable);

    boolean existsBidByTaskIdAndUserIdAndStatus(long taskId, int userId, BidStatus status);

    @Modifying
    @Query("UPDATE Bid b SET b.status = 'REJECTED' WHERE b.id = ?1 AND b.task.id = ?2")
    int rejectBidByIdAndTaskId(long bidId, long taskId);

    @Modifying
    @Query("UPDATE Bid b SET b.status = 'REJECTED' WHERE b.task.id = ?1 AND b.status = 'WAITING'")
    int rejectWaitingBidByTaskId(long taskId);
}
