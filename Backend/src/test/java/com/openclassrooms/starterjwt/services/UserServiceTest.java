package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.payload.request.SignupRequest;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("user@test.com")
                .lastName("Doe")
                .firstName("John")
                .password("encodedPassword")
                .admin(false)
                .build();
    }

    @Test
    void findByIdShouldReturnUserWhenUserExists() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        User result = userService.findById(1L);

        assertEquals(user, result);
    }

    @Test
    void findByIdShouldReturnNullWhenUserDoesNotExist() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        User result = userService.findById(1L);

        assertNull(result);
    }

    @Test
    void findByIdOrThrowShouldReturnUserWhenUserExists() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        User result = userService.findByIdOrThrow(1L);

        assertEquals(user, result);
    }

    @Test
    void findByIdOrThrowShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> userService.findByIdOrThrow(1L)
        );
    }

    @Test
    void findByEmailShouldReturnUserWhenUserExists() {
        when(userRepository.findByEmail("user@test.com"))
                .thenReturn(Optional.of(user));

        User result = userService.findByEmail("user@test.com");

        assertEquals(user, result);
    }

    @Test
    void findByEmailShouldReturnNullWhenUserDoesNotExist() {
        when(userRepository.findByEmail("unknown@test.com"))
                .thenReturn(Optional.empty());

        User result = userService.findByEmail("unknown@test.com");

        assertNull(result);
    }

    @Test
    void existsByEmailShouldReturnRepositoryResult() {
        when(userRepository.existsByEmail("user@test.com"))
                .thenReturn(true);

        boolean result = userService.existsByEmail("user@test.com");

        assertEquals(true, result);
    }

    @Test
    void registerShouldEncodePasswordAndSaveUser() {
        SignupRequest signupRequest = new SignupRequest();
        signupRequest.setEmail("new@test.com");
        signupRequest.setLastName("Doe");
        signupRequest.setFirstName("Jane");
        signupRequest.setPassword("password");

        when(passwordEncoder.encode("password"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.register(signupRequest);

        assertEquals("new@test.com", result.getEmail());
        assertEquals("Doe", result.getLastName());
        assertEquals("Jane", result.getFirstName());
        assertEquals("encodedPassword", result.getPassword());
        assertFalse(result.isAdmin());

        verify(passwordEncoder).encode("password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void deleteShouldCallRepository() {
        userService.delete(1L);

        verify(userRepository).deleteById(1L);
    }
}