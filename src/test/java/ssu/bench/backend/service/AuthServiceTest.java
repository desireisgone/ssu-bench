package ssu.bench.backend.service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import ssu.bench.backend.dtos.AuthenticationResponse;
import ssu.bench.backend.dtos.UserLoginRequest;
import ssu.bench.backend.dtos.UserRegisterRequest;
import ssu.bench.backend.enums.RoleEnum;
import ssu.bench.backend.exceptions.ExpiredRefreshTokenException;
import ssu.bench.backend.exceptions.MissedRefreshTokenException;
import ssu.bench.backend.exceptions.UserAlreadyExistsException;
import ssu.bench.backend.models.User;
import ssu.bench.backend.repository.UsersRepository;

import java.nio.CharBuffer;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UsersRepository usersRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private HttpServletResponse response;
    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private final String USERNAME = "username";
    private final char[] PASSWORD = "12345678".toCharArray();
    private final String ENCODED_PASSWORD = "encoded";
    private final String ACCESS_TOKEN = "access_token";
    private final String REFRESH_TOKEN = "refresh_token";

    @BeforeEach
    void before() {
        testUser = User.builder()
                .id(1)
                .username(USERNAME)
                .password(ENCODED_PASSWORD)
                .roles(Set.of(RoleEnum.ROLE_CONSUMER))
                .build();
    }

    @Test
    @DisplayName("Successful registration")
    void givenValidRegistrationData_whenRegister_thenSuccess() {
        UserRegisterRequest request = new UserRegisterRequest(USERNAME, PASSWORD, RoleEnum.ROLE_CONSUMER.name());

        when(usersRepository.existsByUsername(USERNAME)).thenReturn(false);
        when(passwordEncoder.encode(any(CharBuffer.class))).thenReturn(ENCODED_PASSWORD);
        when(jwtService.generateAccessToken(any(User.class))).thenReturn(ACCESS_TOKEN);
        when(jwtService.generateRefreshToken(any(User.class))).thenReturn(ACCESS_TOKEN);

        AuthenticationResponse result = authService.registerUser(request, response);

        assertNotNull(result);
        assertEquals("access_token", result.getAccessToken());
        verify(usersRepository, times(1)).save(any(User.class));
        verify(response, times(1)).addCookie(any(Cookie.class));
    }

    @Test
    @DisplayName("User already exists when registration")
    void givenAlreadyExistsUserData_whenRegister_thenThrowsException() {
        UserRegisterRequest requestDto = new UserRegisterRequest(USERNAME, PASSWORD, RoleEnum.ROLE_CONSUMER.name());
        when(usersRepository.existsByUsername(USERNAME)).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () ->
                authService.registerUser(requestDto, response)
        );
        verify(usersRepository, never()).save(any());
    }

    @Test
    @DisplayName("Success login")
    void givenValidLoginData_whenLogin_thenSuccess() {
        UserLoginRequest loginRequest = new UserLoginRequest(USERNAME, PASSWORD);

        when(usersRepository.findByUsername(USERNAME)).thenReturn(Optional.of(testUser));
        when(jwtService.generateAccessToken(testUser)).thenReturn(ACCESS_TOKEN);
        when(jwtService.generateRefreshToken(testUser)).thenReturn(REFRESH_TOKEN);

        AuthenticationResponse result = authService.authenticateUser(loginRequest, response);

        assertNotNull(result);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("Invalid username when login")
    void givenInvalidUsername_whenLogin_thenThrowsException() {
        UserLoginRequest loginRequest = new UserLoginRequest("invalid", PASSWORD);
        when(usersRepository.findByUsername("invalid")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () ->
                authService.authenticateUser(loginRequest, response)
        );
    }

    @Test
    @DisplayName("Refresh token when token valid and not expired")
    void givenValidRefreshTokenInCookie_whenRefreshToken_thenSuccess() {
        Cookie refreshCookie = new Cookie("refresh-token", REFRESH_TOKEN);
        when(request.getCookies()).thenReturn(new Cookie[]{refreshCookie});
        when(jwtService.getUsername(REFRESH_TOKEN)).thenReturn(USERNAME);
        when(jwtService.isExpired(REFRESH_TOKEN)).thenReturn(false);
        when(usersRepository.findByUsername(USERNAME)).thenReturn(Optional.of(testUser));
        when(jwtService.generateAccessToken(testUser)).thenReturn("new_access_token");

        AuthenticationResponse result = authService.refreshTokens(request, response);

        assertNotNull(result);
        assertEquals("new_access_token", result.getAccessToken());
    }

    @Test
    @DisplayName("Missed cookie with refresh token")
    void givenEmptyCookies_whenRefreshToken_thenThrowsException() {
        when(request.getCookies()).thenReturn(new Cookie[]{});

        assertThrows(MissedRefreshTokenException.class, () ->
                authService.refreshTokens(request, response)
        );
    }

    @Test
    @DisplayName("Refresh token is expired")
    void givenExpiredRefreshToken_whenRefreshToken_thenThrowsException() {
        Cookie refreshCookie = new Cookie("refresh-token", "expired_token");
        when(request.getCookies()).thenReturn(new Cookie[]{refreshCookie});
        when(jwtService.getUsername("expired_token")).thenReturn(USERNAME);
        when(jwtService.isExpired("expired_token")).thenReturn(true);

        assertThrows(ExpiredRefreshTokenException.class, () ->
                authService.refreshTokens(request, response)
        );
    }
}
