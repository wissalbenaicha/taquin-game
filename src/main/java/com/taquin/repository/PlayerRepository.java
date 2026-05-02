package com.taquin.repository;

import com.taquin.model.Player;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class PlayerRepository {

    @Autowired
    private SessionFactory sessionFactory;

    public Optional<Player> findByUsername(String username) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Player WHERE username = :u", Player.class)
                .setParameter("u", username)
                .uniqueResultOptional();
    }

    public Player save(Player player) {
        sessionFactory.getCurrentSession().saveOrUpdate(player);
        return player;
    }

    public List<Player> findTopPlayers() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM Player ORDER BY totalScore DESC", Player.class)
                .setMaxResults(10)
                .list();
    }

    public Optional<Player> findById(Long id) {
        return Optional.ofNullable(
                sessionFactory.getCurrentSession().get(Player.class, id));
    }
}
