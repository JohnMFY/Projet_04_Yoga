package com.openclassrooms.starterjwt.security.jwt;

import com.openclassrooms.starterjwt.security.services.UserDetailsImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtUtilsTest {

    private static final String SECRET =
            Base64.getEncoder().encodeToString(
                    "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
                            .getBytes(StandardCharsets.UTF_8)
            );

    private static final String OTHER_SECRET =
            Base64.getEncoder().encodeToString(
                    "abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789"
                            .getBytes(StandardCharsets.UTF_8)
            );

    @Mock
    private Authentication authentication;

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = createJwtUtils(SECRET, 60000);
    }

    @Test
    void generateJwtTokenShouldGenerateToken() {
        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(1L)
                .username("user@test.com")
                .firstName("John")
                .lastName("Doe")
                .admin(false)
                .password("password")
                .build();

        when(authentication.getPrincipal()).thenReturn(userDetails);

        String token = jwtUtils.generateJwtToken(authentication);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void getUserNameFromJwtTokenShouldReturnUsername() {
        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(1L)
                .username("user@test.com")
                .firstName("John")
                .lastName("Doe")
                .admin(false)
                .password("password")
                .build();

        when(authentication.getPrincipal()).thenReturn(userDetails);

        String token = jwtUtils.generateJwtToken(authentication);

        assertEquals(
                "user@test.com",
                jwtUtils.getUserNameFromJwtToken(token)
        );
    }

    @Test
    void validateJwtTokenShouldReturnTrueForValidToken() {
        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(1L)
                .username("user@test.com")
                .build();

        when(authentication.getPrincipal()).thenReturn(userDetails);

        String token = jwtUtils.generateJwtToken(authentication);

        assertTrue(jwtUtils.validateJwtToken(token));
    }

    @Test
    void validateJwtTokenShouldReturnFalseForInvalidSignature() {
        JwtUtils otherJwtUtils =
                createJwtUtils(OTHER_SECRET, 60000);

        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(1L)
                .username("user@test.com")
                .build();

        when(authentication.getPrincipal()).thenReturn(userDetails);

        String token =
                otherJwtUtils.generateJwtToken(authentication);

        assertFalse(jwtUtils.validateJwtToken(token));
    }

    @Test
    void validateJwtTokenShouldReturnFalseForMalformedToken() {
        assertFalse(
                jwtUtils.validateJwtToken("invalid-token")
        );
    }

    @Test
    void validateJwtTokenShouldReturnFalseForExpiredToken()
            throws InterruptedException {

        JwtUtils shortLivedJwtUtils =
                createJwtUtils(SECRET, 1);

        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(1L)
                .username("user@test.com")
                .build();

        when(authentication.getPrincipal()).thenReturn(userDetails);

        String token =
                shortLivedJwtUtils.generateJwtToken(authentication);

        Thread.sleep(10);

        assertFalse(
                jwtUtils.validateJwtToken(token)
        );
    }

    @Test
    void validateJwtTokenShouldReturnFalseForEmptyToken() {
        assertFalse(
                jwtUtils.validateJwtToken("")
        );
    }

    private JwtUtils createJwtUtils(
            String secret,
            int expirationMs
    ) {
        JwtUtils jwtUtils = new JwtUtils();

        ReflectionTestUtils.setField(
                jwtUtils,
                "jwtSecret",
                secret
        );

        ReflectionTestUtils.setField(
                jwtUtils,
                "jwtExpirationMs",
                expirationMs
        );

        return jwtUtils;
    }
}