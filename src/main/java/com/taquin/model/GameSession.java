package com.taquin.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_sessions")
public class GameSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "player_id")
    private Player player;

    private int level;
    private int currentScore;
    private int moves;
    private Integer timeSpent;

    @Column(length = 1000)
    private String gridState;

    private LocalDateTime savedAt = LocalDateTime.now();

    public GameSession() {}

    public Long getId() { return id; }
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public int getCurrentScore() { return currentScore; }
    public void setCurrentScore(int currentScore) { this.currentScore = currentScore; }
    public int getMoves() { return moves; }
    public void setMoves(int moves) { this.moves = moves; }
    public Integer getTimeSpent() { return timeSpent; }
    public void setTimeSpent(Integer timeSpent) { this.timeSpent = timeSpent; }
    public String getGridState() { return gridState; }
    public void setGridState(String gridState) { this.gridState = gridState; }
    public LocalDateTime getSavedAt() { return savedAt; }
}
