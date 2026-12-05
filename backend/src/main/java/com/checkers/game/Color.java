package com.checkers.game;

/** The two sides. Dark starts at the bottom of the board (rows 5-7) and moves first. */
public enum Color {
    DARK,
    LIGHT;

    public Color opponent() {
        return this == DARK ? LIGHT : DARK;
    }

    /** Row direction a man of this color moves in: Dark moves up the board, Light moves down. */
    public int forward() {
        return this == DARK ? -1 : 1;
    }

    /** The far row where this color's men are crowned. */
    public int kingRow() {
        return this == DARK ? 0 : 7;
    }
}
