package ssu.bench.backend.exceptions;

public class MissedRefreshTokenException extends RuntimeException {
    public MissedRefreshTokenException() {
        super("The token is missing from the cookie");
    }
}
