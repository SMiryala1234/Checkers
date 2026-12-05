package com.checkers.game;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RulesTest {

    private static final String EMPTY_ROW = "........";

    private static Square sq(int row, int col) {
        return new Square(row, col);
    }

    @Test
    void startingPositionGivesDarkSevenMoves() {
        Board board = Board.initial();
        assertEquals(12, board.count(Color.DARK));
        assertEquals(12, board.count(Color.LIGHT));
        assertEquals(7, Rules.legalMoves(board, Color.DARK).size());
    }

    @Test
    void menOnlyMoveForward() {
        Board board = Board.fromRows(
                EMPTY_ROW, EMPTY_ROW, EMPTY_ROW,
                "..d.....",
                EMPTY_ROW, EMPTY_ROW, EMPTY_ROW, EMPTY_ROW);
        List<Move> moves = Rules.legalMoves(board, Color.DARK);
        assertEquals(2, moves.size());
        assertTrue(moves.stream().allMatch(m -> m.to().row() == 2));
    }

    @Test
    void kingsMoveInAllFourDirections() {
        Board board = Board.fromRows(
                EMPTY_ROW, EMPTY_ROW, EMPTY_ROW,
                "..D.....",
                EMPTY_ROW, EMPTY_ROW, EMPTY_ROW, EMPTY_ROW);
        assertEquals(4, Rules.legalMoves(board, Color.DARK).size());
    }

    @Test
    void captureIsMandatory() {
        Board board = Board.fromRows(
                EMPTY_ROW, EMPTY_ROW, EMPTY_ROW, EMPTY_ROW,
                "...l....",
                "..d...d.",
                EMPTY_ROW, EMPTY_ROW);
        List<Move> moves = Rules.legalMoves(board, Color.DARK);
        assertEquals(List.of(new Move(List.of(sq(5, 2), sq(3, 4)), List.of(sq(4, 3)))), moves);
    }

    @Test
    void multiJumpIsOneMove() {
        Board board = Board.fromRows(
                EMPTY_ROW, EMPTY_ROW, EMPTY_ROW,
                "....l...",
                EMPTY_ROW,
                "..l.....",
                ".d......",
                EMPTY_ROW);
        List<Move> moves = Rules.legalMoves(board, Color.DARK);
        assertEquals(1, moves.size());
        Move move = moves.get(0);
        assertEquals(List.of(sq(6, 1), sq(4, 3), sq(2, 5)), move.path());
        assertEquals("b2xd4xf6", move.toNotation());

        Board after = Rules.apply(board, move);
        assertEquals(0, after.count(Color.LIGHT));
        assertEquals('d', after.get(sq(2, 5)));
    }

    @Test
    void reachingTheFarRowCrownsAndEndsTheTurn() {
        // After jumping to the far row the new king could jump again, but crowning ends the move.
        Board board = Board.fromRows(
                EMPTY_ROW,
                "..l.l...",
                ".d......",
                EMPTY_ROW, EMPTY_ROW, EMPTY_ROW, EMPTY_ROW, EMPTY_ROW);
        List<Move> moves = Rules.legalMoves(board, Color.DARK);
        assertEquals(1, moves.size());
        assertEquals(List.of(sq(2, 1), sq(0, 3)), moves.get(0).path());

        Board after = Rules.apply(board, moves.get(0));
        assertEquals('D', after.get(sq(0, 3)));
        assertEquals(1, after.count(Color.LIGHT));
    }

    @Test
    void capturingTheLastPieceWinsTheGame() {
        Board board = Board.fromRows(
                EMPTY_ROW, EMPTY_ROW, EMPTY_ROW, EMPTY_ROW,
                "...l....",
                "..d.....",
                EMPTY_ROW, EMPTY_ROW);
        Game game = new Game("g", board, Color.DARK, Game.Status.ONGOING, 0, 0);
        game.play(game.legalMoves().get(0));
        assertEquals(Game.Status.DARK_WON, game.getStatus());
        assertTrue(game.legalMoves().isEmpty());
    }

    @Test
    void blockedPlayerLoses() {
        // Light's only man (b8) is boxed in: both squares in front are taken and it cannot jump.
        Board board = Board.fromRows(
                ".l......",
                "d.d.....",
                "...d....",
                EMPTY_ROW, EMPTY_ROW, EMPTY_ROW, EMPTY_ROW,
                "......d.");
        Game game = new Game("g", board, Color.DARK, Game.Status.ONGOING, 0, 0);
        Move quiet = game.findLegalMove(List.of(sq(7, 6), sq(6, 5)));
        game.play(quiet);
        assertEquals(Game.Status.DARK_WON, game.getStatus());
    }

    @Test
    void fortyQuietMovesEachIsADraw() {
        Board board = Board.fromRows(
                ".L......",
                EMPTY_ROW, EMPTY_ROW, EMPTY_ROW, EMPTY_ROW, EMPTY_ROW, EMPTY_ROW,
                "......D.");
        Game game = new Game("g", board, Color.DARK, Game.Status.ONGOING,
                Rules.DRAW_AFTER_QUIET_TURNS - 1, 79);
        game.play(game.legalMoves().get(0));
        assertEquals(Game.Status.DRAW, game.getStatus());
    }

    @Test
    void resigningGivesTheWinToTheOtherPlayer() {
        Game game = Game.start("g");
        game.resign(); // Dark is to move, so Dark resigns
        assertEquals(Game.Status.LIGHT_WON, game.getStatus());
        assertTrue(game.legalMoves().isEmpty());
    }

    @Test
    void illegalPathIsRejected() {
        Game game = Game.start("g");
        // Sideways / two squares forward without a capture.
        assertEquals(null, game.findLegalMove(List.of(sq(5, 0), sq(3, 2))));
        assertEquals(null, game.findLegalMove(List.of(sq(5, 0), sq(5, 2))));
    }
}
