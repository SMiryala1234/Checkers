package com.checkers.api;

import com.checkers.game.Game;
import com.checkers.game.Square;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

/** The REST API. Handlers only translate HTTP to service calls. */
@RestController
@RequestMapping("/api")
public class GameController {

    public record CreateGameRequest(Game.Mode mode) {
    }

    public record MoveRequest(List<Square> path) {
    }

    private final GameService service;
    private final JdbcTemplate jdbc;

    public GameController(GameService service, JdbcTemplate jdbc) {
        this.service = service;
        this.jdbc = jdbc;
    }

    @PostMapping("/games")
    @ResponseStatus(HttpStatus.CREATED)
    public GameView create(@RequestBody(required = false) CreateGameRequest request) {
        Game.Mode mode = request == null || request.mode() == null ? Game.Mode.AI : request.mode();
        return service.create(mode);
    }

    @GetMapping("/games/{id}")
    public GameView get(@PathVariable String id) {
        return service.get(id);
    }

    @PostMapping("/games/{id}/moves")
    public GameView move(@PathVariable String id, @RequestBody MoveRequest request) {
        if (request == null || request.path() == null || request.path().size() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A move needs at least two squares.");
        }
        return service.move(id, request.path());
    }

    @PostMapping("/games/{id}/resign")
    public GameView resign(@PathVariable String id) {
        return service.resign(id);
    }

    /** Used by Kubernetes: the pod only receives traffic once it can reach the database. */
    @GetMapping("/health")
    public Map<String, String> health() {
        jdbc.queryForObject("SELECT 1", Integer.class);
        return Map.of("status", "ok");
    }
}
