package com.checkers.api;

import com.checkers.game.Color;
import com.checkers.game.Game;
import com.checkers.game.Move;

import java.util.List;

/**
 * What the frontend receives after every request. {@code legalMoves} is computed by the server,
 * so the frontend never needs its own copy of the rules.
 */
public record GameView(
        String id,
        Game.Mode mode,
        Game.Status status,
        Color turn,
        List<String> board,
        List<Move> legalMoves,
        List<String> history
) {
}
