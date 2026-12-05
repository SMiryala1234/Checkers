package com.checkers.game;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiTest {

    private static final String EMPTY_ROW = "........";

    @Test
    void startingPositionIsEven() {
        assertEquals(0, Ai.evaluate(Board.initial(), Color.DARK));
    }

    @Test
    void alwaysReturnsALegalMove() {
        Ai ai = new Ai(new Random(42));
        Board board = Board.initial();
        Move move = ai.chooseMove(board, Color.LIGHT, 6);
        assertTrue(Rules.legalMoves(board, Color.LIGHT).contains(move));
    }

    @Test
    void doesNotGiveAwayAPieceForFree() {
        // Light man on c7... can step to b6 (safe) or d6 (where Dark's e5 man jumps it).
        Board board = Board.fromRows(
                EMPTY_ROW,
                "..l.....",
                EMPTY_ROW,
                "....d...",
                EMPTY_ROW, EMPTY_ROW, EMPTY_ROW,
                "d.......");
        Move move = new Ai(new Random(1)).chooseMove(board, Color.LIGHT, 4);
        assertEquals(List.of(new Square(1, 2), new Square(2, 1)), move.path());
    }
}
