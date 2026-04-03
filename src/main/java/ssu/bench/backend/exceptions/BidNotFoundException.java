package ssu.bench.backend.exceptions;

public class BidNotFoundException extends RuntimeException {
    public BidNotFoundException(long bidId) {
        super(String.format("Bid %d not found", bidId));
    }
}
