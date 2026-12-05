package com.checkers.api;

import com.checkers.game.Board;
import com.checkers.game.Color;
import com.checkers.game.Game;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** All SQL lives here. Plain JdbcTemplate, no ORM. */
@Repository
public class GameRepository {

    private static final String SELECT_GAME =
            "SELECT id, mode, status, current_turn, board, quiet_turns, move_count FROM games WHERE id = ?";

    private static final RowMapper<Game> GAME_MAPPER = (rs, rowNum) -> new Game(
            rs.getString("id"),
            Game.Mode.valueOf(rs.getString("mode")),
            Board.fromString(rs.getString("board")),
            Color.valueOf(rs.getString("current_turn")),
            Game.Status.valueOf(rs.getString("status")),
            rs.getInt("quiet_turns"),
            rs.getInt("move_count"));

    private final JdbcTemplate jdbc;

    public GameRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(Game game) {
        jdbc.update("INSERT INTO games (id, mode, status, current_turn, board, quiet_turns, move_count) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                game.getId(), game.getMode().name(), game.getStatus().name(), game.getTurn().name(),
                game.getBoard().toString(), game.getQuietTurns(), game.getMoveCount());
    }

    public void update(Game game) {
        jdbc.update("UPDATE games SET status = ?, current_turn = ?, board = ?, quiet_turns = ?, move_count = ?, "
                        + "updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                game.getStatus().name(), game.getTurn().name(), game.getBoard().toString(),
                game.getQuietTurns(), game.getMoveCount(), game.getId());
    }

    public Optional<Game> find(String id) {
        return jdbc.query(SELECT_GAME, GAME_MAPPER, id).stream().findFirst();
    }

    /**
     * Same as find, but locks the row until the transaction ends, so two requests
     * (e.g. two browser tabs) can never play a move on the same game at the same time.
     */
    public Optional<Game> findForUpdate(String id) {
        return jdbc.query(SELECT_GAME + " FOR UPDATE", GAME_MAPPER, id).stream().findFirst();
    }

    public void insertMove(String gameId, int moveNumber, Color color, String notation) {
        jdbc.update("INSERT INTO moves (game_id, move_number, color, notation) VALUES (?, ?, ?, ?)",
                gameId, moveNumber, color.name(), notation);
    }

    public List<String> findMoves(String gameId) {
        return jdbc.queryForList("SELECT notation FROM moves WHERE game_id = ? ORDER BY move_number",
                String.class, gameId);
    }
}
