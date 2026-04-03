package ssu.bench.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ssu.bench.backend.dtos.PaymentResponse;
import ssu.bench.backend.exceptions.InsufficientBalanceException;
import ssu.bench.backend.models.Payment;
import ssu.bench.backend.models.Task;
import ssu.bench.backend.models.User;
import ssu.bench.backend.repository.PaymentsRepository;
import ssu.bench.backend.repository.UsersRepository;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    private final PaymentsRepository paymentsRepository;
    private final UsersRepository usersRepository;

    @Transactional(propagation = Propagation.MANDATORY, isolation = Isolation.REPEATABLE_READ)
    public PaymentResponse makePayment(User from, User to, Task task) {
        long pay = task.getPay();
        if (from.getBalance() < pay) {
            throw new InsufficientBalanceException(from.getId(), task.getId());
        }

        Payment payment = new Payment();
        payment.setTask(task);
        payment.setConsumer(from);
        payment.setExecutor(to);
        payment.setAmount(pay);
        payment.setCreatedAt(OffsetDateTime.now());
        from.setBalance(from.getBalance() - pay);
        to.setBalance(to.getBalance() + pay);

        usersRepository.save(from);
        usersRepository.save(to);
        payment = paymentsRepository.save(payment);

        log.atInfo()
                .setMessage("Payment completed")
                .addKeyValue("task_id", task.getId())
                .addKeyValue("payment_id", payment.getId())
                .log();

        return new PaymentResponse(payment);
    }
}
