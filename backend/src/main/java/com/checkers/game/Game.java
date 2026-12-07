package com.checkers.game;

import java.util.List;

public class Game {

    public enum Status { ONGOING, DARK_WON, LIGHT_WON, DRAW }

    private final String id;
    private Board board;
    private Color turn;
    private Status status;
    private int quietTurns;
    private int moveCount;

    public Game(String id, Board board, Color turn, Status status, int quietTurns, int moveCount) {
        this.id = id;
        this.board = board;
        this.turn = turn;
        this.status = status;
        this.quietTurns = quietTurns;
        this.moveCount = moveCount;
    }

    public static Game start(String id) {
        return new Game(id, Board.initial(), Color.DARK, Status.ONGOING, 0, 0);
    }

    public List<Move> legalMoves() {
        return status == Status.ONGOING ? Rules.legalMoves(board, turn) : List.of();
    }

    public Move findLegalMove(List<Square> path) {
        return legalMoves().stream()
                .filter(move -> move.path().equals(path))
                .findFirst()
                .orElse(null);
    }

    public void play(Move move) {
        boolean quiet = move.captures().isEmpty() && !Rules.promotes(board, move);
        board = Rules.apply(board, move);
        quietTurns = quiet ? quietTurns + 1 : 0;
        moveCount++;
        turn = turn.opponent();

        if (Rules.legalMoves(board, turn).isEmpty()) {
            status = turn == Color.DARK ? Status.LIGHT_WON : Status.DARK_WON;
        } else if (quietTurns >= Rules.DRAW_AFTER_QUIET_TURNS) {
            status = Status.DRAW;
        }
    }

    public void resign() {
        status = turn == Color.DARK ? Status.LIGHT_WON : Status.DARK_WON;
    }

    public String getId() { return id; }
    public Board getBoard() { return board; }
    public Color getTurn() { return turn; }
    public Status getStatus() { return status; }
    public int getQuietTurns() { return quietTurns; }
    public int getMoveCount() { return moveCount; }
}
