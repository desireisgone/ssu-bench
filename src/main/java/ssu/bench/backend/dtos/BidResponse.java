package ssu.bench.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssu.bench.backend.enums.BidStatus;
import ssu.bench.backend.models.Bid;

import java.time.OffsetDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BidResponse {
    private long id;
    private UserProfileResponse user;
    private TaskResponse task;
    private BidStatus status;
    private OffsetDateTime createdAt;

    public BidResponse(Bid bid) {
        this(
                bid.getId(),
                new UserProfileResponse(bid.getUser()),
                new TaskResponse(bid.getTask(), bid.getUser().getUsername()),
                bid.getStatus(),
                bid.getCreatedAt()
        );
    }
}
