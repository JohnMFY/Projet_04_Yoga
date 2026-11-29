package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.BadRequestException;
import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.SessionRepository;
import com.openclassrooms.starterjwt.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Objects;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;

    public SessionService(
            SessionRepository sessionRepository,
            UserRepository userRepository
    ) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    public Session create(Session session) {
        return this.sessionRepository.save(
                Objects.requireNonNull(session)
        );
    }

    public List<Session> findAll() {
        return this.sessionRepository.findAll();
    }

    public Session findByIdOrThrow(long id) {
        return this.sessionRepository
                .findById(id)
                .orElseThrow(NotFoundException::new);
    }

    public Session update(long id, Session session) {
        Objects.requireNonNull(session);

        session.setId(id);

        return this.sessionRepository.save(session);
    }

    public void delete(long id) {
        findByIdOrThrow(id);

        this.sessionRepository.deleteById(id);
    }

    public void participate(long id, long userId) {
        Session session = this.sessionRepository
                .findById(id)
                .orElse(null);

        User user = this.userRepository
                .findById(userId)
                .orElse(null);

        if (session == null || user == null) {
            throw new NotFoundException();
        }

        boolean alreadyParticipate = session
                .getUsers()
                .stream()
                .anyMatch(userSession ->
                        userSession.getId().equals(userId)
                );

        if (alreadyParticipate) {
            throw new BadRequestException();
        }

        session.getUsers().add(user);

        this.sessionRepository.save(session);
    }

    public void noLongerParticipate(long id, long userId) {
        Session session = this.sessionRepository
                .findById(id)
                .orElse(null);

        if (session == null) {
            throw new NotFoundException();
        }

        boolean alreadyParticipate = session
                .getUsers()
                .stream()
                .anyMatch(userSession ->
                        userSession.getId().equals(userId)
                );

        if (!alreadyParticipate) {
            throw new BadRequestException();
        }

        session.setUsers(
                session.getUsers()
                        .stream()
                        .filter(user ->
                                !user.getId().equals(userId)
                        )
                        .collect(Collectors.toList())
        );

        this.sessionRepository.save(session);
    }
}