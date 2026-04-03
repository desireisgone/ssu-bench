package ssu.bench.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ssu.bench.backend.dtos.UserProfileResponse;
import ssu.bench.backend.enums.RoleEnum;
import ssu.bench.backend.repository.UsersRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserDetailsService {
    private final UsersRepository usersRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return usersRepository.findByUsername(username)
                .map(user -> User.builder()
                                .username(user.getUsername())
                                .password(user.getPassword())
                                .disabled(user.isBlocked())
                                .authorities(user.getRoles().stream()
                                        .map(RoleEnum::name)
                                        .map(SimpleGrantedAuthority::new)
                                        .toList())
                                .build()
                        )
                .orElseThrow(() -> userNotFoundExceptionCallback(username));
    }

    public UserProfileResponse getProfile(String username) {
        return usersRepository.findByUsername(username)
                .map(UserProfileResponse::new)
                .orElseThrow(() -> userNotFoundExceptionCallback(username));
    }

    private UsernameNotFoundException userNotFoundExceptionCallback(String username) {
        log.atWarn()
                .setMessage("User not found")
                .addKeyValue("username", username)
                .log();
        return new UsernameNotFoundException(username);
    }
}
