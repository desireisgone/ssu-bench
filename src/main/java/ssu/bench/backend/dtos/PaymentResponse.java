package ssu.bench.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssu.bench.backend.models.Payment;

import java.time.OffsetDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PaymentResponse {
    private long id;
    private long amount;
    private String consumer;
    private String executor;
    private long taskId;
    private OffsetDateTime createdAt;

    public PaymentResponse(Payment payment) {
        this(
                payment.getId(),
                payment.getAmount(),
                payment.getConsumer().getUsername(),
                payment.getExecutor().getUsername(),
                payment.getTask().getId(),
                payment.getCreatedAt()
        );
    }
}
