package ssu.bench.backend.service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ssu.bench.backend.dtos.AuthenticationResponse;
import ssu.bench.backend.dtos.UserLoginRequest;
import ssu.bench.backend.dtos.UserProfileResponse;
import ssu.bench.backend.dtos.UserRegisterRequest;
import ssu.bench.backend.enums.RoleEnum;
import ssu.bench.backend.exceptions.ExpiredRefreshTokenException;
import ssu.bench.backend.exceptions.MissedRefreshTokenException;
import ssu.bench.backend.exceptions.UserAlreadyExistsException;
import ssu.bench.backend.models.User;
import ssu.bench.backend.repository.UsersRepository;

import java.nio.CharBuffer;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private static final String REFRESH_TOKEN_COOKIE_NAME = "refresh-token";

    private final UsersRepository usersRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthenticationResponse registerUser(UserRegisterRequest userRegisterRequest,
                                               HttpServletResponse response) {
        if (usersRepository.existsByUsername(userRegisterRequest.getUsername())) {
            log.atWarn()
                    .setMessage("User already exists")
                    .addKeyValue("username", userRegisterRequest.getUsername())
                    .log();
            throw new UserAlreadyExistsException(userRegisterRequest.getUsername());
        }

        User user = User.builder()
                .username(userRegisterRequest.getUsername())
                .password(passwordEncoder.encode(CharBuffer.wrap(userRegisterRequest.getPassword())))
                .balance(1000)
                .createdAt(OffsetDateTime.now())
                .roles(Set.of(RoleEnum.valueOf(userRegisterRequest.getRole())))
                .build();
        usersRepository.save(user);

        return createTokens(user, response);
    }

    @Transactional
    public AuthenticationResponse authenticateUser(UserLoginRequest userLoginRequest,
                                                   HttpServletResponse response) {
        User user = getUser(userLoginRequest.getUsername());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                userLoginRequest.getUsername(),
                CharBuffer.wrap(userLoginRequest.getPassword())
        ));

        return createTokens(user, response);
    }

    @Transactional
    public AuthenticationResponse refreshTokens(HttpServletRequest request, HttpServletResponse response) {
        String refreshToken = extractRefreshToken(request);
        String username = jwtService.getUsername(refreshToken);
        if (jwtService.isExpired(refreshToken)) {
            log.atInfo()
                    .setMessage("Refresh token expired")
                    .addKeyValue("username", username)
                    .log();
            throw new ExpiredRefreshTokenException(username);
        }

        User user = getUser(username);

        return createTokens(user, response);
    }

    public User getUser(String username) throws UsernameNotFoundException {
        return usersRepository.findByUsername(username).orElseThrow(() -> {
            log.atWarn()
                    .setMessage("User not found")
                    .addKeyValue("username", username)
                    .log();
            return new UsernameNotFoundException(username);
        });
    }

    public String extractRefreshToken(HttpServletRequest request) {
        return Arrays.stream(request.getCookies())
                .filter((Cookie c) -> REFRESH_TOKEN_COOKIE_NAME.equals(c.getName()))
                .findFirst()
                .orElseThrow(() -> {
                    log.atWarn()
                            .setMessage("No refresh token in cookies")
                            .log();
                    return new MissedRefreshTokenException();
                })
                .getValue();
    }

    public AuthenticationResponse createTokens(User user, HttpServletResponse response) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        Cookie refreshCookie = new Cookie(REFRESH_TOKEN_COOKIE_NAME, refreshToken);
        refreshCookie.setPath("/");
        refreshCookie.setSecure(true);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setAttribute("SameSite", "Lax");
        response.addCookie(refreshCookie);

        return new AuthenticationResponse(
                accessToken,
                new UserProfileResponse(user)
        );
    }
}
