package com.checkers.api;

import com.checkers.game.Color;
import com.checkers.game.Game;
import com.checkers.game.Move;
import com.checkers.game.Square;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/** Connects the game rules to the database. Each public method is one database transaction. */
@Service
public class GameService {

    private final GameRepository repository;

    public GameService(GameRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public GameView create() {
        Game game = Game.start(UUID.randomUUID().toString());
        repository.insert(game);
        return view(game);
    }

    @Transactional(readOnly = true)
    public GameView get(String id) {
        return view(repository.find(id).orElseThrow(GameService::notFound));
    }

    @Transactional
    public GameView move(String id, List<Square> path) {
        Game game = loadOngoing(id);
        Move move = game.findLegalMove(path);
        if (move == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That move is not allowed.");
        }
        Color mover = game.getTurn();
        game.play(move);
        repository.insertMove(game.getId(), game.getMoveCount(), mover, move.toNotation());
        repository.update(game);
        return view(game);
    }

    @Transactional
    public GameView resign(String id) {
        Game game = loadOngoing(id);
        game.resign();
        repository.update(game);
        return view(game);
    }

    /** Loads and locks the game, and rejects the request if the game has already ended. */
    private Game loadOngoing(String id) {
        Game game = repository.findForUpdate(id).orElseThrow(GameService::notFound);
        if (game.getStatus() != Game.Status.ONGOING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The game is already over.");
        }
        return game;
    }

    private GameView view(Game game) {
        return new GameView(game.getId(), game.getStatus(), game.getTurn(),
                game.getBoard().rows(), game.legalMoves(), repository.findMoves(game.getId()));
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found.");
    }
}
