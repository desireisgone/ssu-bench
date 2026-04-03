package ssu.bench.backend.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserRegisterRequest {
    @NotNull
    @Length(min = 8, max = 255)
    private String username;
    @NotNull
    @Size(min = 8, max = 255)
    private char[] password;
    @NotNull
    private String role;
}
