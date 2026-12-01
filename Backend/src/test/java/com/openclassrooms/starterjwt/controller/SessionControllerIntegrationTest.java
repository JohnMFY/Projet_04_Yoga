package com.openclassrooms.starterjwt.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SessionControllerIntegrationTest
        extends AbstractControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private UserRepository userRepository;

    private Teacher teacher;
    private User user;
    private Session session;

    @BeforeEach
    void setUp() {
        teacher = Teacher.builder()
                .firstName("John")
                .lastName("Doe")
                .build();

        teacher = teacherRepository.save(teacher);

        user = User.builder()
                .email("user@test.com")
                .firstName("Jane")
                .lastName("Doe")
                .password("password")
                .admin(false)
                .build();

        user = userRepository.save(user);

        session = Session.builder()
                .name("Yoga")
                .date(new Date())
                .description("Yoga session")
                .teacher(teacher)
                .users(new ArrayList<>())
                .build();

        session = sessionRepository.save(session);
    }

        @Test
        @WithMockUser
        void findAllShouldReturnSessions() throws Exception {
                mockMvc.perform(
                                get("/api/session")
                        )
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$[0].id").value(session.getId()))
                        .andExpect(jsonPath("$[0].name").value("Yoga"));
        }

        @Test
        @WithMockUser
        void findByIdShouldReturnSession() throws Exception {
                mockMvc.perform(
                                get("/api/session/{id}", session.getId())
                        )
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(session.getId()))
                        .andExpect(jsonPath("$.name").value("Yoga"))
                        .andExpect(
                                jsonPath("$.teacher_id")
                                        .value(teacher.getId())
                        );
        }

        @Test
        @WithMockUser
        void createShouldCreateSession() throws Exception {

        Teacher secondTeacher = Teacher.builder()
                .firstName("Jane")
                .lastName("Smith")
                .build();

        secondTeacher = teacherRepository.save(secondTeacher);

        SessionDto dto = new SessionDto();

        dto.setName("New session");
        dto.setDate(new Date());
        dto.setTeacher_id(secondTeacher.getId());
        dto.setDescription("New yoga session");
        dto.setUsers(List.of());

        mockMvc.perform(
                        post("/api/session")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(dto)
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.name")
                                .value("New session")
                )
                .andExpect(
                        jsonPath("$.teacher_id")
                                .value(secondTeacher.getId())
                );
        }

    @Test
    @WithMockUser
    void updateShouldUpdateSession() throws Exception {
        SessionDto dto = new SessionDto();

        dto.setName("Updated session");
        dto.setDate(new Date());
        dto.setTeacher_id(teacher.getId());
        dto.setDescription("Updated description");
        dto.setUsers(List.of());

        mockMvc.perform(
                        put("/api/session/{id}", session.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(dto)
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.name")
                                .value("Updated session")
                );
    }

    @Test
    @WithMockUser
    void deleteShouldDeleteSession() throws Exception {
        mockMvc.perform(
                        delete(
                                "/api/session/{id}",
                                session.getId()
                        )
                )
                .andExpect(status().isOk());

        assertFalse(
                sessionRepository.existsById(session.getId())
        );
    }

    @Test
    @WithMockUser
    void participateShouldAddUserToSession() throws Exception {
        mockMvc.perform(
                        post(
                                "/api/session/{id}/participate/{userId}",
                                session.getId(),
                                user.getId()
                        )
                )
                .andExpect(status().isOk());

        Session updatedSession = sessionRepository
                .findById(session.getId())
                .orElseThrow();

        assertTrue(
                updatedSession
                        .getUsers()
                        .stream()
                        .anyMatch(
                                participant ->
                                        participant
                                                .getId()
                                                .equals(user.getId())
                        )
        );
    }

    @Test
    @WithMockUser
    void noLongerParticipateShouldRemoveUser()
            throws Exception {

        session.getUsers().add(user);
        sessionRepository.save(session);

        mockMvc.perform(
                        delete(
                                "/api/session/{id}/participate/{userId}",
                                session.getId(),
                                user.getId()
                        )
                )
                .andExpect(status().isOk());

        Session updatedSession = sessionRepository
                .findById(session.getId())
                .orElseThrow();

        assertFalse(
                updatedSession
                        .getUsers()
                        .stream()
                        .anyMatch(
                                participant ->
                                        participant
                                                .getId()
                                                .equals(user.getId())
                        )
        );
    }
}