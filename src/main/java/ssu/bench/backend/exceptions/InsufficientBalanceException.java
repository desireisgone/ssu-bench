package ssu.bench.backend.exceptions;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(int consumerId, long taskId) {
        super(String.format("User %d has insufficient balance to make payment for task %d", consumerId, taskId));
    }
}
