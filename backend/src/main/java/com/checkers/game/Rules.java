package com.checkers.game;

import java.util.ArrayList;
import java.util.List;

public final class Rules {

    public static final int DRAW_AFTER_QUIET_TURNS = 80;

    private static final int[][] ALL_DIRECTIONS = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

    private Rules() {
    }

    public static List<Move> legalMoves(Board board, Color color) {
        List<Move> captures = new ArrayList<>();
        List<Move> steps = new ArrayList<>();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Square from = new Square(row, col);
                char piece = board.get(from);
                if (Board.colorOf(piece) != color) continue;

                Board lifted = board.copy();
                lifted.set(from, Board.EMPTY);
                List<Square> path = new ArrayList<>();
                path.add(from);
                findJumps(lifted, piece, from, path, new ArrayList<>(), captures);

                for (int[] d : directions(piece)) {
                    Square to = from.offset(d[0], d[1]);
                    if (to.inside() && board.get(to) == Board.EMPTY) {
                        steps.add(new Move(List.of(from, to), List.of()));
                    }
                }
            }
        }
        return captures.isEmpty() ? steps : captures;
    }

    private static void findJumps(Board board, char piece, Square at,
                                  List<Square> path, List<Square> captured, List<Move> out) {
        Color color = Board.colorOf(piece);
        boolean jumped = false;

        for (int[] d : directions(piece)) {
            Square over = at.offset(d[0], d[1]);
            Square land = at.offset(2 * d[0], 2 * d[1]);
            if (!land.inside()) continue;
            if (Board.colorOf(board.get(over)) != color.opponent()) continue;
            if (captured.contains(over)) continue;
            if (board.get(land) != Board.EMPTY) continue;

            jumped = true;
            path.add(land);
            captured.add(over);

            boolean crowned = !Board.isKing(piece) && land.row() == color.kingRow();
            if (crowned) {
                out.add(new Move(List.copyOf(path), List.copyOf(captured)));
            } else {
                findJumps(board, piece, land, path, captured, out);
            }

            path.remove(path.size() - 1);
            captured.remove(captured.size() - 1);
        }

        if (!jumped && !captured.isEmpty()) {
            out.add(new Move(List.copyOf(path), List.copyOf(captured)));
        }
    }

    private static int[][] directions(char piece) {
        if (Board.isKing(piece)) return ALL_DIRECTIONS;
        int f = Board.colorOf(piece).forward();
        return new int[][]{{f, -1}, {f, 1}};
    }

    public static Board apply(Board board, Move move) {
        Board next = board.copy();
        char piece = next.get(move.from());
        next.set(move.from(), Board.EMPTY);
        for (Square captured : move.captures()) {
            next.set(captured, Board.EMPTY);
        }
        if (promotes(board, move)) {
            piece = Character.toUpperCase(piece);
        }
        next.set(move.to(), piece);
        return next;
    }

    public static boolean promotes(Board board, Move move) {
        char piece = board.get(move.from());
        return !Board.isKing(piece) && move.to().row() == Board.colorOf(piece).kingRow();
    }
}
