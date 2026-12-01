package com.openclassrooms.starterjwt.controller;

import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TeacherControllerIntegrationTest
        extends AbstractControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TeacherRepository teacherRepository;

    private Teacher teacher;

    @BeforeEach
    void setUp() {
        teacherRepository.deleteAll();

        teacher = Teacher.builder()
                .firstName("John")
                .lastName("Doe")
                .build();

        teacher = teacherRepository.save(teacher);
    }

    @Test
    @WithMockUser
    void findAllShouldReturnTeachers() throws Exception {
        mockMvc.perform(
                        get("/api/teacher")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(teacher.getId()))
                .andExpect(jsonPath("$[0].firstName").value("John"))
                .andExpect(jsonPath("$[0].lastName").value("Doe"));
    }

    @Test
    @WithMockUser
    void findByIdShouldReturnTeacher() throws Exception {
        mockMvc.perform(
                        get("/api/teacher/{id}", teacher.getId())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(teacher.getId()))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"));
    }

    @Test
    @WithMockUser
    void findByIdShouldReturnNotFoundWhenTeacherDoesNotExist()
            throws Exception {

        mockMvc.perform(
                        get("/api/teacher/{id}", 999999L)
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void teacherEndpointShouldRequireAuthentication()
            throws Exception {

        mockMvc.perform(
                        get("/api/teacher")
                )
                .andExpect(status().isUnauthorized());
    }
}