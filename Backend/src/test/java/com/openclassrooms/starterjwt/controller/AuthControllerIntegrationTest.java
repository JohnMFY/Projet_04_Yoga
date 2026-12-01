package com.openclassrooms.starterjwt.controller;

import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerIntegrationTest
        extends AbstractControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registerShouldCreateUser() throws Exception {
        String body = """
                {
                    "email": "new@test.com",
                    "firstName": "John",
                    "lastName": "Doe",
                    "password": "password123"
                }
                """;

        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.message")
                                .value("User registered successfully!")
                );

        assertTrue(
                userRepository.existsByEmail("new@test.com")
        );
    }

    @Test
    void registerShouldReturnBadRequestWhenEmailAlreadyExists()
            throws Exception {

        User user = User.builder()
                .email("user@test.com")
                .firstName("John")
                .lastName("Doe")
                .password(
                        passwordEncoder.encode("password123")
                )
                .admin(false)
                .build();

        userRepository.save(user);

        String body = """
                {
                    "email": "user@test.com",
                    "firstName": "John",
                    "lastName": "Doe",
                    "password": "password123"
                }
                """;

        mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.message")
                                .value("Error: Email is already taken!")
                );
    }

    @Test
    void loginShouldReturnJwtWhenCredentialsAreValid()
            throws Exception {

        User user = User.builder()
                .email("user@test.com")
                .firstName("John")
                .lastName("Doe")
                .password(
                        passwordEncoder.encode("password123")
                )
                .admin(false)
                .build();

        userRepository.save(user);

        String body = """
                {
                    "email": "user@test.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(
                        jsonPath("$.username")
                                .value("user@test.com")
                )
                .andExpect(
                        jsonPath("$.firstName")
                                .value("John")
                )
                .andExpect(
                        jsonPath("$.lastName")
                                .value("Doe")
                )
                .andExpect(jsonPath("$.admin").value(false));
    }
}