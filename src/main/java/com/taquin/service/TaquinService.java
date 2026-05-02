package com.taquin.service;

import com.taquin.model.*;
import com.taquin.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TaquinService {

    @Autowired private PlayerRepository playerRepo;
    @Autowired private GameSessionRepository gameSessionRepo;

    public Player createOrGetPlayer(String username) {
        return playerRepo.findByUsername(username).orElseGet(() -> {
            Player p = new Player(username);
            return playerRepo.save(p);
        });
    }

    public TaquinGrid createGrid(int level) {
        return new TaquinGrid(level);
    }

    public int calculateScore(int level, int moves, int time) {
        int base = level * 1000;
        int penalty = moves * 5 + time;
        return Math.max(100, base - penalty);
    }

    public void updateScoreAndWin(Long playerId, int score) {
        playerRepo.findById(playerId).ifPresent(p -> {
            p.setTotalScore(p.getTotalScore() + score);
            p.setGamesPlayed(p.getGamesPlayed() + 1);
            p.setWins(p.getWins() + 1);
            playerRepo.save(p);
        });
    }

    public void updatePlayerLevel(Long playerId, int newLevel) {
        playerRepo.findById(playerId).ifPresent(p -> {
            if (newLevel > p.getCurrentLevel()) p.setCurrentLevel(newLevel);
            playerRepo.save(p);
        });
    }

    public int getPlayerScore(Long playerId) {
        return playerRepo.findById(playerId).map(Player::getTotalScore).orElse(0);
    }

    public GameSession saveGame(Long playerId, int level, int score, int moves, int time, String gridState) {
        Player player = playerRepo.findById(playerId).orElseThrow();
        GameSession gs = new GameSession();
        gs.setPlayer(player);
        gs.setLevel(level);
        gs.setCurrentScore(score);
        gs.setMoves(moves);
        gs.setTimeSpent(time);
        gs.setGridState(gridState);
        return gameSessionRepo.save(gs);
    }

    public List<GameSession> getPlayerActiveGames(Long playerId) {
        return gameSessionRepo.findByPlayerId(playerId);
    }

    public Optional<GameSession> loadGame(Long sessionId) {
        return gameSessionRepo.findById(sessionId);
    }

    public List<Player> getTopPlayers() {
        return playerRepo.findTopPlayers();
    }
}
