package com.checkers.api;

import com.checkers.game.Color;
import com.checkers.game.Game;
import com.checkers.game.Move;

import java.util.List;

public record GameView(
        String id,
        Game.Status status,
        Color turn,
        List<String> board,
        List<Move> legalMoves,
        List<String> history
) {
}
