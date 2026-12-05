package com.checkers.api;

import com.checkers.game.Ai;
import com.checkers.game.Color;
import com.checkers.game.Game;
import com.checkers.game.Move;
import com.checkers.game.Square;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Random;
import java.util.UUID;

/** Connects the game rules to the database. Each public method is one database transaction. */
@Service
public class GameService {

    /** How many turns ahead the computer looks. */
    static final int AI_DEPTH = 6;

    /** In AI mode the human always plays Dark (moves first) and the computer plays Light. */
    static final Color HUMAN = Color.DARK;

    private final GameRepository repository;
    private final Ai ai = new Ai(new Random());

    public GameService(GameRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public GameView create(Game.Mode mode) {
        Game game = Game.start(UUID.randomUUID().toString(), mode);
        repository.insert(game);
        return view(game);
    }

    @Transactional(readOnly = true)
    public GameView get(String id) {
        return view(repository.find(id).orElseThrow(GameService::notFound));
    }

    @Transactional
    public GameView move(String id, List<Square> path) {
        Game game = repository.findForUpdate(id).orElseThrow(GameService::notFound);
        if (game.getStatus() != Game.Status.ONGOING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The game is already over.");
        }
        Move move = game.findLegalMove(path);
        if (move == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That move is not allowed.");
        }
        play(game, move);

        // The computer replies straight away, in the same request.
        if (game.getMode() == Game.Mode.AI && game.getStatus() == Game.Status.ONGOING && game.getTurn() != HUMAN) {
            play(game, ai.chooseMove(game.getBoard(), game.getTurn(), AI_DEPTH));
        }

        repository.update(game);
        return view(game);
    }

    @Transactional
    public GameView resign(String id) {
        Game game = repository.findForUpdate(id).orElseThrow(GameService::notFound);
        if (game.getStatus() != Game.Status.ONGOING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The game is already over.");
        }
        // Against the computer the human resigns; on a shared screen the player whose turn it is resigns.
        game.resign(game.getMode() == Game.Mode.AI ? HUMAN : game.getTurn());
        repository.update(game);
        return view(game);
    }

    private void play(Game game, Move move) {
        Color mover = game.getTurn();
        game.play(move);
        repository.insertMove(game.getId(), game.getMoveCount(), mover, move.toNotation());
    }

    private GameView view(Game game) {
        return new GameView(game.getId(), game.getMode(), game.getStatus(), game.getTurn(),
                game.getBoard().rows(), game.legalMoves(), repository.findMoves(game.getId()));
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found.");
    }
}
