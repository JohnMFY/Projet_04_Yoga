package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SessionService sessionService;

    private Session session;
    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("user@test.com")
                .lastName("Doe")
                .firstName("John")
                .password("password")
                .admin(false)
                .build();

        session = Session.builder()
                .id(1L)
                .name("Yoga")
                .description("Yoga session")
                .users(new ArrayList<>())
                .build();
    }

    @Test
    void createShouldSaveSession() {
        when(sessionRepository.save(session))
                .thenReturn(session);

        Session result = sessionService.create(session);

        assertEquals(session, result);
        verify(sessionRepository).save(session);
    }

    @Test
    void createShouldThrowWhenSessionIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> sessionService.create(null)
        );
    }

    @Test
    void findAllShouldReturnSessions() {
        when(sessionRepository.findAll())
                .thenReturn(List.of(session));

        List<Session> result = sessionService.findAll();

        assertEquals(1, result.size());
        assertEquals(session, result.get(0));
    }

    @Test
    void findByIdOrThrowShouldReturnSessionWhenSessionExists() {
        when(sessionRepository.findById(1L))
                .thenReturn(Optional.of(session));

        Session result = sessionService.findByIdOrThrow(1L);

        assertEquals(session, result);
    }

    @Test
    void findByIdOrThrowShouldThrowWhenSessionDoesNotExist() {
        when(sessionRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> sessionService.findByIdOrThrow(1L)
        );
    }

    @Test
    void updateShouldSetIdAndSaveSession() {
        Session updatedSession = Session.builder()
                .name("Updated yoga")
                .description("Updated description")
                .users(new ArrayList<>())
                .build();

        when(sessionRepository.save(updatedSession))
                .thenReturn(updatedSession);

        Session result = sessionService.update(
                1L,
                updatedSession
        );

        assertEquals(1L, result.getId());
        verify(sessionRepository).save(updatedSession);
    }

    @Test
    void updateShouldThrowWhenSessionIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> sessionService.update(1L, null)
        );
    }

    @Test
    void deleteShouldDeleteSessionWhenSessionExists() {
        when(sessionRepository.findById(1L))
                .thenReturn(Optional.of(session));

        sessionService.delete(1L);

        verify(sessionRepository).deleteById(1L);
    }

    @Test
    void deleteShouldThrowWhenSessionDoesNotExist() {
        when(sessionRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> sessionService.delete(1L)
        );

        verify(sessionRepository, never())
                .deleteById(1L);
    }

    @Test
    void participateShouldAddUserToSession() {
        when(sessionRepository.findById(1L))
                .thenReturn(Optional.of(session));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        sessionService.participate(1L, 1L);

        assertTrue(session.getUsers().contains(user));
        verify(sessionRepository).save(session);
    }

    @Test
    void participateShouldThrowWhenSessionDoesNotExist() {
        when(sessionRepository.findById(1L))
                .thenReturn(Optional.empty());

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        assertThrows(
                NotFoundException.class,
                () -> sessionService.participate(1L, 1L)
        );
    }

    @Test
    void participateShouldThrowWhenUserDoesNotExist() {
        when(sessionRepository.findById(1L))
                .thenReturn(Optional.of(session));

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> sessionService.participate(1L, 1L)
        );
    }

    @Test
    void participateShouldThrowWhenUserAlreadyParticipates() {
        session.getUsers().add(user);

        when(sessionRepository.findById(1L))
                .thenReturn(Optional.of(session));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        assertThrows(
                BadRequestException.class,
                () -> sessionService.participate(1L, 1L)
        );

        verify(sessionRepository, never())
                .save(session);
    }

    @Test
    void noLongerParticipateShouldRemoveUser() {
        session.getUsers().add(user);

        when(sessionRepository.findById(1L))
                .thenReturn(Optional.of(session));

        sessionService.noLongerParticipate(1L, 1L);

        assertFalse(session.getUsers().contains(user));
        verify(sessionRepository).save(session);
    }

    @Test
    void noLongerParticipateShouldThrowWhenSessionDoesNotExist() {
        when(sessionRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> sessionService.noLongerParticipate(1L, 1L)
        );
    }

    @Test
    void noLongerParticipateShouldThrowWhenUserDoesNotParticipate() {
        when(sessionRepository.findById(1L))
                .thenReturn(Optional.of(session));

        assertThrows(
                BadRequestException.class,
                () -> sessionService.noLongerParticipate(1L, 1L)
        );

        verify(sessionRepository, never())
                .save(session);
    }
}