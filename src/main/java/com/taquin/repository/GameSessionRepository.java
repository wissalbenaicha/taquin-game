package com.taquin.repository;

import com.taquin.model.GameSession;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class GameSessionRepository {

    @Autowired
    private SessionFactory sessionFactory;

    public GameSession save(GameSession session) {
        sessionFactory.getCurrentSession().saveOrUpdate(session);
        return session;
    }

    public List<GameSession> findByPlayerId(Long playerId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM GameSession WHERE player.id = :pid ORDER BY savedAt DESC", GameSession.class)
                .setParameter("pid", playerId)
                .list();
    }

    public Optional<GameSession> findById(Long id) {
        return Optional.ofNullable(
                sessionFactory.getCurrentSession().get(GameSession.class, id));
    }
}
