package ssu.bench.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ssu.bench.backend.models.Payment;

public interface PaymentsRepository extends JpaRepository<Payment, Long> {
}
