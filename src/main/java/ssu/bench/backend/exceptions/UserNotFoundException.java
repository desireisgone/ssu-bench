package ssu.bench.backend.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(int userId) {
        super(String.format("User %d not found", userId));
    }
}
