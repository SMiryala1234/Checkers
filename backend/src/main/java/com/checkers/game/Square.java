package com.checkers.game;

/** A square on the board. Row 0 is the top (Light's side), column 0 is the left. */
public record Square(int row, int col) {

    public boolean inside() {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    public Square offset(int dRow, int dCol) {
        return new Square(row + dRow, col + dCol);
    }

    /** Chess-style name, e.g. row 7, col 0 is "a1" (bottom-left). */
    public String toNotation() {
        return "" + (char) ('a' + col) + (8 - row);
    }
}
