package ssu.bench.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import ssu.bench.backend.dtos.UserProfileResponse;
import ssu.bench.backend.enums.RoleEnum;
import ssu.bench.backend.models.User;
import ssu.bench.backend.repository.UsersRepository;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UsersRepository usersRepository;

    @InjectMocks
    private UserService userService;

    private User user;
    private final String USERNAME = "username";

    @BeforeEach
    void before() {
        user = User.builder()
                .username(USERNAME)
                .password("password")
                .blocked(false)
                .roles(Set.of(RoleEnum.ROLE_CONSUMER, RoleEnum.ROLE_EXECUTOR))
                .build();
    }

    @Test
    @DisplayName("LoadUser with valid username")
    void givenValidUsername_whenLoadUserDetails_thenCorrectUserDetails() {
        when(usersRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user));

        UserDetails userDetails = userService.loadUserByUsername(USERNAME);

        assertNotNull(userDetails);
        assertEquals(user.getUsername(), userDetails.getUsername());
        assertEquals(user.getPassword(), userDetails.getPassword());
        assertTrue(userDetails.isEnabled());

        assertTrue(userDetails.getAuthorities().contains(new SimpleGrantedAuthority(RoleEnum.ROLE_CONSUMER.name())));
        assertTrue(userDetails.getAuthorities().contains(new SimpleGrantedAuthority(RoleEnum.ROLE_EXECUTOR.name())));
        assertEquals(2, userDetails.getAuthorities().size());
    }

    @Test
    @DisplayName("LoadUser with invalid username")
    void givenInvalidUsername_whenLoadUserDetails_thenThrowsException() {
        when(usersRepository.findByUsername("invalid")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () ->
                userService.loadUserByUsername("invalid")
        );
    }

    @Test
    @DisplayName("GetProfile with valid username")
    void givenValidUsername_whenGetProfile_thenSuccess() {
        when(usersRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user));

        UserProfileResponse profile = userService.getProfile(USERNAME);

        assertNotNull(profile);
        verify(usersRepository, times(1)).findByUsername(USERNAME);
    }

    @Test
    @DisplayName("GetProfile with invalid username")
    void givenInvalidUsername_whenGetProfile_thenThrowsException() {
        when(usersRepository.findByUsername("invalid")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () ->
                userService.getProfile("invalid")
        );
    }
}
