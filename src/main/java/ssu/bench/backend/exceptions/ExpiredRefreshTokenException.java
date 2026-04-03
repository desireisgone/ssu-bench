package ssu.bench.backend.exceptions;

public class ExpiredRefreshTokenException extends RuntimeException {
    public ExpiredRefreshTokenException(String username) {
        super("Refresh token expired for user " + username);
    }
}
