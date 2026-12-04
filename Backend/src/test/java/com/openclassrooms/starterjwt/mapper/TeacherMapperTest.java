package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.models.Teacher;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TeacherMapperTest {

    private final TeacherMapper mapper =
            new TeacherMapperImpl();

    @Test
    void toEntityShouldReturnNullWhenDtoIsNull() {
        assertNull(
                mapper.toEntity((TeacherDto) null)
        );
    }

    @Test
    void toDtoShouldReturnNullWhenTeacherIsNull() {
        assertNull(
                mapper.toDto((Teacher) null)
        );
    }

    @Test
    void toEntityShouldMapTeacherDto() {
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        TeacherDto dto = new TeacherDto(
                1L,
                "Doe",
                "John",
                createdAt,
                updatedAt
        );

        Teacher teacher = mapper.toEntity(dto);

        assertEquals(1L, teacher.getId());
        assertEquals("Doe", teacher.getLastName());
        assertEquals("John", teacher.getFirstName());
        assertEquals(createdAt, teacher.getCreatedAt());
        assertEquals(updatedAt, teacher.getUpdatedAt());
    }

    @Test
    void toDtoShouldMapTeacher() {
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        Teacher teacher = Teacher.builder()
                .id(1L)
                .lastName("Doe")
                .firstName("John")
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();

        TeacherDto dto = mapper.toDto(teacher);

        assertEquals(1L, dto.getId());
        assertEquals("Doe", dto.getLastName());
        assertEquals("John", dto.getFirstName());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(updatedAt, dto.getUpdatedAt());
    }

    @Test
    void toEntityListShouldReturnNullWhenListIsNull() {
        assertNull(
                mapper.toEntity((List<TeacherDto>) null)
        );
    }

    @Test
    void toDtoListShouldReturnNullWhenListIsNull() {
        assertNull(
                mapper.toDto((List<Teacher>) null)
        );
    }

    @Test
    void toEntityListShouldMapList() {
        TeacherDto first = new TeacherDto();
        first.setId(1L);
        first.setFirstName("John");
        first.setLastName("Doe");

        TeacherDto second = new TeacherDto();
        second.setId(2L);
        second.setFirstName("Jane");
        second.setLastName("Doe");

        List<Teacher> teachers =
                mapper.toEntity(List.of(first, second));

        assertEquals(2, teachers.size());
        assertEquals(1L, teachers.get(0).getId());
        assertEquals(2L, teachers.get(1).getId());
    }

    @Test
    void toDtoListShouldMapList() {
        Teacher first = Teacher.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .build();

        Teacher second = Teacher.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Doe")
                .build();

        List<TeacherDto> teachers =
                mapper.toDto(List.of(first, second));

        assertEquals(2, teachers.size());
        assertEquals(1L, teachers.get(0).getId());
        assertEquals(2L, teachers.get(1).getId());
    }
}