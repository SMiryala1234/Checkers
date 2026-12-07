package com.checkers.game;

import java.util.List;
import java.util.stream.Collectors;

public record Move(List<Square> path, List<Square> captures) {

    public Square from() {
        return path.get(0);
    }

    public Square to() {
        return path.get(path.size() - 1);
    }

    public String toNotation() {
        String separator = captures.isEmpty() ? "-" : "x";
        return path.stream().map(Square::toNotation).collect(Collectors.joining(separator));
    }
}
