package com.checkers.game;

public record Square(int row, int col) {

    public boolean inside() {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    public Square offset(int dRow, int dCol) {
        return new Square(row + dRow, col + dCol);
    }

    public String toNotation() {
        return "" + (char) ('a' + col) + (8 - row);
    }
}
