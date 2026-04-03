package ssu.bench.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ssu.bench.backend.enums.RoleEnum;
import ssu.bench.backend.models.User;

import java.time.OffsetDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserProfileResponse {
    private int id;
    private String username;
    private long balance;
    private List<String> roles;
    private OffsetDateTime createdAt;

    public UserProfileResponse(User user) {
        this(
                user.getId(),
                user.getUsername(),
                user.getBalance(),
                user.getRoles().stream().map(RoleEnum::name).toList(),
                user.getCreatedAt());
    }
}
