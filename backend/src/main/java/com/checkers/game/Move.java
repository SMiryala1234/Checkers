package com.checkers.game;

import java.util.List;
import java.util.stream.Collectors;

/**
 * One full turn. {@code path} is every square the piece visits (2 squares for a step,
 * more for a multi-jump). {@code captures} are the opponent pieces jumped over.
 */
public record Move(List<Square> path, List<Square> captures) {

    public Square from() {
        return path.get(0);
    }

    public Square to() {
        return path.get(path.size() - 1);
    }

    /** "c3-d4" for a step, "c3xe5xg7" for a jump. */
    public String toNotation() {
        String separator = captures.isEmpty() ? "-" : "x";
        return path.stream().map(Square::toNotation).collect(Collectors.joining(separator));
    }
}
