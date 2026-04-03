package ssu.bench.backend.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import ssu.bench.backend.service.JwtService;

import java.io.IOException;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JwtFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserDetailsService userService;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtFilter jwtFilter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void before() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void after() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Don't interrupt chain if filter should not work")
    void givenRequestWithoutAuthHeader_whenDoFilter_thenContinueFilterChain() throws ServletException, IOException {
        jwtFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtService, userService);
    }

    @Test
    @DisplayName("Success authentication when valid token")
    void givenValidToken_whenDoFilter_thenSuccessAuthentication() throws ServletException, IOException {
        String token = "token";
        String username = "username";
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);

        UserDetails userDetails = new User(username, "password", Collections.emptyList());

        when(jwtService.getUsername(token)).thenReturn(username);
        when(jwtService.isExpired(token)).thenReturn(false);
        when(userService.loadUserByUsername(username)).thenReturn(userDetails);

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(username, SecurityContextHolder.getContext().getAuthentication().getName());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Does not authenticate if token expired")
    void givenExpiredToken_whenDoFilter_thenShouldNotAuthenticate() throws ServletException, IOException {
        String token = "token";
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);

        when(jwtService.getUsername(token)).thenReturn("user");
        when(jwtService.isExpired(token)).thenReturn(true);

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("Does not authenticate if token invalid")
    void givenInvalidToken_whenDoFilter_thenShouldNotAuthenticate() throws ServletException, IOException {
        String invalidToken = "token";
        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + invalidToken);

        when(jwtService.getUsername(invalidToken)).thenThrow(new RuntimeException("Invalid signature"));

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("Do not authenticate already authenticate users")
    void givenAlreadyAuthenticatedUser_whenDoFilter_thenDoNotAuthenticateAgain() throws ServletException, IOException {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("already_auth", null, Collections.emptyList())
        );

        request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token");
        when(jwtService.getUsername("token")).thenReturn("username");
        when(jwtService.isExpired("token")).thenReturn(false);

        jwtFilter.doFilterInternal(request, response, filterChain);

        verifyNoInteractions(userService);
        assertEquals("already_auth", SecurityContextHolder.getContext().getAuthentication().getName());
    }
}
