package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.UserDto;
import com.openclassrooms.starterjwt.models.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private final UserMapper mapper =
            new UserMapperImpl();

    @Test
    void toEntityShouldReturnNullWhenDtoIsNull() {
        assertNull(
                mapper.toEntity((UserDto) null)
        );
    }

    @Test
    void toDtoShouldReturnNullWhenUserIsNull() {
        assertNull(
                mapper.toDto((User) null)
        );
    }

    @Test
    void toEntityShouldMapUserDto() {
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        UserDto dto = new UserDto(
                1L,
                "user@test.com",
                "Doe",
                "John",
                false,
                "password",
                createdAt,
                updatedAt
        );

        User user = mapper.toEntity(dto);

        assertEquals(1L, user.getId());
        assertEquals("user@test.com", user.getEmail());
        assertEquals("Doe", user.getLastName());
        assertEquals("John", user.getFirstName());
        assertFalse(user.isAdmin());
        assertEquals("password", user.getPassword());
        assertEquals(createdAt, user.getCreatedAt());
        assertEquals(updatedAt, user.getUpdatedAt());
    }

    @Test
    void toDtoShouldMapUser() {
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        User user = User.builder()
                .id(1L)
                .email("user@test.com")
                .lastName("Doe")
                .firstName("John")
                .admin(true)
                .password("password")
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();

        UserDto dto = mapper.toDto(user);

        assertEquals(1L, dto.getId());
        assertEquals("user@test.com", dto.getEmail());
        assertEquals("Doe", dto.getLastName());
        assertEquals("John", dto.getFirstName());
        assertTrue(dto.isAdmin());
        assertEquals("password", dto.getPassword());
        assertEquals(createdAt, dto.getCreatedAt());
        assertEquals(updatedAt, dto.getUpdatedAt());
    }

    @Test
    void toEntityListShouldReturnNullWhenListIsNull() {
        assertNull(
                mapper.toEntity((List<UserDto>) null)
        );
    }

    @Test
    void toDtoListShouldReturnNullWhenListIsNull() {
        assertNull(
                mapper.toDto((List<User>) null)
        );
    }

    @Test
    void toEntityListShouldMapList() {
        UserDto first = new UserDto();
        first.setId(1L);
        first.setEmail("first@test.com");
        first.setLastName("Doe");
        first.setFirstName("John");
        first.setAdmin(false);
        first.setPassword("password");

        UserDto second = new UserDto();
        second.setId(2L);
        second.setEmail("second@test.com");
        second.setLastName("Doe");
        second.setFirstName("Jane");
        second.setAdmin(true);
        second.setPassword("password");

        List<User> users =
                mapper.toEntity(List.of(first, second));

        assertEquals(2, users.size());
        assertEquals(1L, users.get(0).getId());
        assertEquals(2L, users.get(1).getId());
        assertEquals("first@test.com", users.get(0).getEmail());
        assertEquals("second@test.com", users.get(1).getEmail());
        assertEquals("password", users.get(0).getPassword());
        assertEquals("password", users.get(1).getPassword());
    }

    @Test
    void toDtoListShouldMapList() {
        User first = User.builder()
                .id(1L)
                .email("first@test.com")
                .lastName("Doe")
                .firstName("John")
                .password("password")
                .admin(false)
                .build();

        User second = User.builder()
                .id(2L)
                .email("second@test.com")
                .lastName("Doe")
                .firstName("Jane")
                .password("password")
                .admin(true)
                .build();

        List<UserDto> users =
                mapper.toDto(List.of(first, second));

        assertEquals(2, users.size());
        assertEquals(1L, users.get(0).getId());
        assertEquals(2L, users.get(1).getId());
        assertEquals("first@test.com", users.get(0).getEmail());
        assertEquals("second@test.com", users.get(1).getEmail());
    }
}