package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.repository.TeacherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {

    @Mock
    private TeacherRepository teacherRepository;

    @InjectMocks
    private TeacherService teacherService;

    private Teacher teacher;

    @BeforeEach
    void setUp() {
        teacher = Teacher.builder()
                .id(1L)
                .lastName("Doe")
                .firstName("John")
                .build();
    }

    @Test
    void findAllShouldReturnTeachers() {
        when(teacherRepository.findAll())
                .thenReturn(List.of(teacher));

        List<Teacher> result = teacherService.findAll();

        assertEquals(1, result.size());
        assertEquals(teacher, result.get(0));
    }

    @Test
    void findByIdShouldReturnTeacherWhenTeacherExists() {
        when(teacherRepository.findById(1L))
                .thenReturn(Optional.of(teacher));

        Teacher result = teacherService.findById(1L);

        assertEquals(teacher, result);
    }

    @Test
    void findByIdShouldReturnNullWhenTeacherDoesNotExist() {
        when(teacherRepository.findById(1L))
                .thenReturn(Optional.empty());

        Teacher result = teacherService.findById(1L);

        assertNull(result);
    }

    @Test
    void findByIdOrThrowShouldReturnTeacherWhenTeacherExists() {
        when(teacherRepository.findById(1L))
                .thenReturn(Optional.of(teacher));

        Teacher result = teacherService.findByIdOrThrow(1L);

        assertEquals(teacher, result);
    }

    @Test
    void findByIdOrThrowShouldThrowWhenTeacherDoesNotExist() {
        when(teacherRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> teacherService.findByIdOrThrow(1L)
        );
    }
}