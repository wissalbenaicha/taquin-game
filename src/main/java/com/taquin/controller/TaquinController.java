package com.taquin.controller;

import com.taquin.model.*;
import com.taquin.service.TaquinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.*;

@Controller
public class TaquinController {

    @Autowired
    private TaquinService taquinService;

    // ==================== INDEX ====================
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "Taquin - Puzzle Coulissant");
        return "index";
    }

    // ==================== START ====================
    @PostMapping("/start")
    public String startGame(@RequestParam("username") String username,
                            HttpSession session) {
        if (username == null || username.trim().isEmpty())
            return "redirect:/?error=required";
        Player player = taquinService.createOrGetPlayer(username.trim());
        session.setAttribute("playerId", player.getId());
        session.setAttribute("username", player.getUsername());
        session.setAttribute("maxLevelReached", 1);
        return "redirect:/levels";
    }

    // ==================== LEVELS ====================
    @GetMapping("/levels")
    public String showLevels(HttpSession session, Model model) {
        Long playerId = (Long) session.getAttribute("playerId");
        if (playerId == null) return "redirect:/";
        model.addAttribute("savedGames", taquinService.getPlayerActiveGames(playerId));
        model.addAttribute("username", session.getAttribute("username"));
        return "level";
    }

    // ==================== GAME ====================
    @GetMapping("/game")
    public String playGame(@RequestParam(value = "level", defaultValue = "2") int level,
                           HttpSession session, Model model) {
        Long playerId = (Long) session.getAttribute("playerId");
        if (playerId == null) return "redirect:/";
        if (level < 1 || level > 3) return "redirect:/levels";

        TaquinGrid grid = taquinService.createGrid(level);
        session.setAttribute("currentGrid", grid);
        session.setAttribute("currentLevel", level);
        session.setAttribute("currentMoves", 0);
        session.setAttribute("startTime", System.currentTimeMillis());

        model.addAttribute("grid", grid.getGrid());
        model.addAttribute("size", grid.getSize());
        model.addAttribute("level", level);
        model.addAttribute("levelName", getLevelName(level));
        model.addAttribute("levelDescription", getLevelDescription(level));
        model.addAttribute("username", session.getAttribute("username"));
        return "game";
    }

    // ==================== COMPLETE LEVEL ====================
    @PostMapping("/complete-level")
    @ResponseBody
    public Map<String, Object> completeLevel(@RequestParam("moves") int moves,
                                              @RequestParam("time") int time,
                                              HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long playerId = (Long) session.getAttribute("playerId");
        Integer level = (Integer) session.getAttribute("currentLevel");
        if (level == null) level = 2;

        int score = taquinService.calculateScore(level, moves, time);
        taquinService.updateScoreAndWin(playerId, score);

        Integer maxLevel = (Integer) session.getAttribute("maxLevelReached");
        if (maxLevel == null) maxLevel = 1;
        if (level > maxLevel) {
            session.setAttribute("maxLevelReached", level);
            taquinService.updatePlayerLevel(playerId, level + 1);
        }

        response.put("success", true);
        response.put("score", score);
        response.put("level", level);
        response.put("levelName", getLevelName(level));
        response.put("nextLevel", level < 3 ? level + 1 : null);
        response.put("totalScore", taquinService.getPlayerScore(playerId));
        return response;
    }

    // ==================== SAVE ====================
    @PostMapping("/save")
    @ResponseBody
    public Map<String, Object> saveGame(@RequestParam("moves") int moves,
                                         @RequestParam("time") int time,
                                         HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        Long playerId = (Long) session.getAttribute("playerId");
        TaquinGrid grid = (TaquinGrid) session.getAttribute("currentGrid");
        Integer level = (Integer) session.getAttribute("currentLevel");

        if (playerId == null || grid == null) {
            response.put("success", false);
            response.put("message", "Impossible de sauvegarder");
            return response;
        }

        int score = taquinService.getPlayerScore(playerId);
        GameSession saved = taquinService.saveGame(playerId, level, score, moves, time, grid.getGridAsString());
        response.put("success", true);
        response.put("message", "💾 Partie sauvegardée !");
        response.put("sessionId", saved.getId());
        return response;
    }

    // ==================== LOAD ====================
    @GetMapping("/load/{sessionId}")
    public String loadGame(@PathVariable("sessionId") Long sessionId,
                           HttpSession session, Model model) {
        Long playerId = (Long) session.getAttribute("playerId");
        if (playerId == null) return "redirect:/";

        Optional<GameSession> gameOpt = taquinService.loadGame(sessionId);
        if (gameOpt.isPresent()) {
            GameSession game = gameOpt.get();
            if (!game.getPlayer().getId().equals(playerId))
                return "redirect:/levels?error=unauthorized";

            TaquinGrid grid = new TaquinGrid(game.getLevel());
            grid.loadFromString(game.getGridState());
            grid.setMoves(game.getMoves());

            session.setAttribute("currentGrid", grid);
            session.setAttribute("currentLevel", game.getLevel());
            session.setAttribute("currentMoves", game.getMoves());
            session.setAttribute("startTime",
                    System.currentTimeMillis() - (game.getTimeSpent() != null ? game.getTimeSpent() * 1000L : 0));

            model.addAttribute("grid", grid.getGrid());
            model.addAttribute("size", grid.getSize());
            model.addAttribute("level", game.getLevel());
            model.addAttribute("levelName", getLevelName(game.getLevel()));
            model.addAttribute("levelDescription", getLevelDescription(game.getLevel()));
            model.addAttribute("username", session.getAttribute("username"));
            return "game";
        }
        return "redirect:/levels?error=notfound";
    }

    // ==================== SCOREBOARD ====================
    @GetMapping("/scoreboard")
    public String scoreboard(Model model) {
        model.addAttribute("players", taquinService.getTopPlayers());
        return "scoreboard";
    }

    // ==================== HELPERS ====================
    private String getLevelName(int level) {
        switch (level) {
            case 1: return "🌟 FACILE (2x2)";
            case 2: return "⭐⭐ MOYEN (3x3)";
            case 3: return "⭐⭐⭐ DIFFICILE (4x4)";
            default: return "Moyen (3x3)";
        }
    }

    private String getLevelDescription(int level) {
        switch (level) {
            case 1: return "Grille 2x2 - Parfait pour apprendre !";
            case 2: return "Grille 3x3 - La version classique !";
            case 3: return "Grille 4x4 - Réservé aux experts !";
            default: return "Remettez les chiffres dans l'ordre";
        }
    }
}