package com.checkers.game;

public enum Color {
    DARK,
    LIGHT;

    public Color opponent() {
        return this == DARK ? LIGHT : DARK;
    }

    public int forward() {
        return this == DARK ? -1 : 1;
    }

    public int kingRow() {
        return this == DARK ? 0 : 7;
    }
}
