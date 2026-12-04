package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.Teacher;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.services.TeacherService;
import com.openclassrooms.starterjwt.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionMapperTest {

    @Mock
    private TeacherService teacherService;

    @Mock
    private UserService userService;

    private SessionMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new SessionMapperImpl();

        mapper.teacherService = teacherService;
        mapper.userService = userService;
    }

    @Test
    void toEntityShouldReturnNullWhenDtoIsNull() {
        assertNull(mapper.toEntity((SessionDto) null));
    }

    @Test
    void toDtoShouldReturnNullWhenSessionIsNull() {
        assertNull(mapper.toDto((Session) null));
    }

    @Test
    void toEntityShouldHandleNullTeacherAndUsers() {
        SessionDto dto = new SessionDto();
        dto.setName("Yoga");
        dto.setDescription("Session test");
        dto.setTeacher_id(null);
        dto.setUsers(null);

        Session session = mapper.toEntity(dto);

        assertNotNull(session);
        assertNull(session.getTeacher());
        assertNotNull(session.getUsers());
        assertTrue(session.getUsers().isEmpty());
    }

    @Test
    void toEntityShouldMapTeacherAndUsers() {
        Teacher teacher = Teacher.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .build();

        User user = User.builder()
                .id(2L)
                .email("user@test.com")
                .firstName("Jane")
                .lastName("Doe")
                .password("password")
                .admin(false)
                .build();

        when(teacherService.findById(1L))
                .thenReturn(teacher);

        when(userService.findById(2L))
                .thenReturn(user);

        SessionDto dto = new SessionDto();
        dto.setName("Yoga");
        dto.setDescription("Session test");
        dto.setTeacher_id(1L);
        dto.setUsers(List.of(2L));

        Session session = mapper.toEntity(dto);

        assertEquals(teacher, session.getTeacher());
        assertEquals(1, session.getUsers().size());
        assertEquals(user, session.getUsers().get(0));
    }

    @Test
    void toEntityShouldKeepNullWhenUserDoesNotExist() {
        when(userService.findById(99L))
                .thenReturn(null);

        SessionDto dto = new SessionDto();
        dto.setName("Yoga");
        dto.setDescription("Session test");
        dto.setUsers(List.of(99L));

        Session session = mapper.toEntity(dto);

        assertEquals(1, session.getUsers().size());
        assertNull(session.getUsers().get(0));
    }

    @Test
    void toDtoShouldHandleNullUsers() {
        Teacher teacher = Teacher.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .build();

        Session session = Session.builder()
                .id(1L)
                .name("Yoga")
                .description("Session test")
                .teacher(teacher)
                .users(null)
                .build();

        SessionDto dto = mapper.toDto(session);

        assertEquals(1L, dto.getTeacher_id());
        assertNotNull(dto.getUsers());
        assertTrue(dto.getUsers().isEmpty());
    }

    @Test
    void toDtoShouldMapUsers() {
        Teacher teacher = Teacher.builder()
                .id(1L)
                .build();

        User firstUser = User.builder()
                .id(2L)
                .email("first@test.com")
                .firstName("First")
                .lastName("User")
                .password("password")
                .admin(false)
                .build();

        User secondUser = User.builder()
                .id(3L)
                .email("second@test.com")
                .firstName("Second")
                .lastName("User")
                .password("password")
                .admin(false)
                .build();

        Session session = Session.builder()
                .id(1L)
                .name("Yoga")
                .description("Session test")
                .teacher(teacher)
                .users(List.of(firstUser, secondUser))
                .build();

        SessionDto dto = mapper.toDto(session);

        assertEquals(List.of(2L, 3L), dto.getUsers());
    }

    @Test
    void toEntityListShouldReturnNullWhenListIsNull() {
        assertNull(
                mapper.toEntity((List<SessionDto>) null)
        );
    }

    @Test
    void toDtoListShouldReturnNullWhenListIsNull() {
        assertNull(
                mapper.toDto((List<Session>) null)
        );
    }
}