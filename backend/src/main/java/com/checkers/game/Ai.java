package com.checkers.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Computer opponent: minimax search (negamax form) with alpha-beta pruning.
 * It tries every move a few turns deep and picks the one with the best guaranteed result.
 */
public class Ai {

    private static final int INFINITY = 1_000_000;
    private static final int WIN = 100_000;
    private static final int MAN_VALUE = 100;
    private static final int KING_VALUE = 200;

    private final Random random;

    public Ai(Random random) {
        this.random = random;
    }

    public Move chooseMove(Board board, Color color, int depth) {
        List<Move> moves = new ArrayList<>(Rules.legalMoves(board, color));
        if (moves.isEmpty()) {
            throw new IllegalStateException("No legal moves for " + color);
        }
        // Shuffle so that equally good moves are picked at random and games vary.
        Collections.shuffle(moves, random);

        Move best = moves.get(0);
        int bestScore = -INFINITY;
        for (Move move : moves) {
            int score = -search(Rules.apply(board, move), color.opponent(), depth - 1, -INFINITY, -bestScore);
            if (score > bestScore) {
                bestScore = score;
                best = move;
            }
        }
        return best;
    }

    /** Score of the position for the side to move ({@code turn}). Higher is better for that side. */
    private int search(Board board, Color turn, int depth, int alpha, int beta) {
        List<Move> moves = Rules.legalMoves(board, turn);
        if (moves.isEmpty()) {
            // The side to move has lost. Adding depth makes the AI prefer faster wins and slower losses.
            return -(WIN + depth);
        }
        if (depth <= 0) {
            return evaluate(board, turn);
        }
        for (Move move : moves) {
            int score = -search(Rules.apply(board, move), turn.opponent(), depth - 1, -beta, -alpha);
            if (score >= beta) {
                return score; // the opponent would never allow this line, stop looking
            }
            alpha = Math.max(alpha, score);
        }
        return alpha;
    }

    /** Material count: a man is worth 100, a king 200. */
    static int evaluate(Board board, Color perspective) {
        int score = 0;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                char piece = board.get(new Square(row, col));
                Color owner = Board.colorOf(piece);
                if (owner == null) continue;
                int value = Board.isKing(piece) ? KING_VALUE : MAN_VALUE;
                score += owner == perspective ? value : -value;
            }
        }
        return score;
    }
}
