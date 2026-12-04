package com.openclassrooms.starterjwt.security.services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserDetailsImplTest {

    @Test
    void shouldReturnEmptyAuthorities() {
        UserDetailsImpl user = createUser(1L);

        assertTrue(user.getAuthorities().isEmpty());
    }

    @Test
    void accountShouldAlwaysBeValid() {
        UserDetailsImpl user = createUser(1L);

        assertTrue(user.isAccountNonExpired());
        assertTrue(user.isAccountNonLocked());
        assertTrue(user.isCredentialsNonExpired());
        assertTrue(user.isEnabled());
    }

    @Test
    void equalsShouldReturnTrueForSameInstance() {
        UserDetailsImpl user = createUser(1L);

        assertEquals(user, user);
    }

    @Test
    void equalsShouldReturnFalseForNull() {
        UserDetailsImpl user = createUser(1L);

        assertNotEquals(user, null);
    }

    @Test
    void equalsShouldReturnFalseForDifferentClass() {
        UserDetailsImpl user = createUser(1L);

        assertNotEquals(user, "user");
    }

    @Test
    void equalsShouldReturnTrueForSameId() {
        UserDetailsImpl firstUser = createUser(1L);
        UserDetailsImpl secondUser = createUser(1L);

        assertEquals(firstUser, secondUser);
    }

    @Test
    void equalsShouldReturnFalseForDifferentId() {
        UserDetailsImpl firstUser = createUser(1L);
        UserDetailsImpl secondUser = createUser(2L);

        assertNotEquals(firstUser, secondUser);
    }

    private UserDetailsImpl createUser(Long id) {
        return UserDetailsImpl.builder()
                .id(id)
                .username("user@test.com")
                .firstName("John")
                .lastName("Doe")
                .admin(false)
                .password("password")
                .build();
    }
}