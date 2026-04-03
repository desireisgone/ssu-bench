package ssu.bench.backend.exceptions;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(long taskId) {
        super(String.format("Task %d not found", taskId));
    }
}
