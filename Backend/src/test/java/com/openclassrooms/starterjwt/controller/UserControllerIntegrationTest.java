package com.openclassrooms.starterjwt.controller;

import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerIntegrationTest
        extends AbstractControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .email("user@test.com")
                .lastName("Doe")
                .firstName("John")
                .password("password")
                .admin(false)
                .build();

        user = userRepository.save(user);
    }

    @Test
    @WithMockUser
    void findByIdShouldReturnUser() throws Exception {
        mockMvc.perform(
                        get("/api/user/{id}", user.getId())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId()))
                .andExpect(jsonPath("$.email").value("user@test.com"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.admin").value(false));
    }

    @Test
    @WithMockUser
    void findByIdShouldReturnNotFoundWhenUserDoesNotExist()
            throws Exception {

        mockMvc.perform(
                        get("/api/user/{id}", 999999L)
                )
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "user@test.com")
    void deleteShouldDeleteOwnAccount() throws Exception {
        mockMvc.perform(
                        delete("/api/user/{id}", user.getId())
                )
                .andExpect(status().isOk());

        assertFalse(
                userRepository.existsById(user.getId())
        );
    }

    @Test
    @WithMockUser(username = "other@test.com")
    void deleteShouldReturnUnauthorizedForAnotherUser()
            throws Exception {

        mockMvc.perform(
                        delete("/api/user/{id}", user.getId())
                )
                .andExpect(status().isUnauthorized());

        assertTrue(
                userRepository.existsById(user.getId())
        );
    }
}