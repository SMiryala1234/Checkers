package com.checkers.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class Board {

    public static final char EMPTY = '.';

    private final char[] cells;

    private Board(char[] cells) {
        this.cells = cells;
    }

    public static Board initial() {
        char[] cells = new char[64];
        Arrays.fill(cells, EMPTY);
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (!isPlayable(row, col)) continue;
                if (row < 3) cells[row * 8 + col] = 'l';
                if (row > 4) cells[row * 8 + col] = 'd';
            }
        }
        return new Board(cells);
    }

    public static Board fromString(String text) {
        if (text == null || text.length() != 64) {
            throw new IllegalArgumentException("Board must be 64 characters");
        }
        return new Board(text.toCharArray());
    }

    public static Board fromRows(String... rows) {
        return fromString(String.join("", rows));
    }

    public static boolean isPlayable(int row, int col) {
        return (row + col) % 2 == 1;
    }

    public char get(Square square) {
        return cells[square.row() * 8 + square.col()];
    }

    public void set(Square square, char piece) {
        cells[square.row() * 8 + square.col()] = piece;
    }

    public Board copy() {
        return new Board(cells.clone());
    }

    public List<String> rows() {
        List<String> rows = new ArrayList<>(8);
        for (int row = 0; row < 8; row++) {
            rows.add(new String(cells, row * 8, 8));
        }
        return rows;
    }

    public int count(Color color) {
        int total = 0;
        for (char cell : cells) {
            if (colorOf(cell) == color) total++;
        }
        return total;
    }

    public static Color colorOf(char piece) {
        return switch (piece) {
            case 'd', 'D' -> Color.DARK;
            case 'l', 'L' -> Color.LIGHT;
            default -> null;
        };
    }

    public static boolean isKing(char piece) {
        return piece == 'D' || piece == 'L';
    }

    @Override
    public String toString() {
        return new String(cells);
    }
}
