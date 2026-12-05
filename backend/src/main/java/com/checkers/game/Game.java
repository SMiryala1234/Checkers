package com.checkers.game;

import java.util.List;

/** One game: the board, whose turn it is and whether it is over. Plain Java, no Spring or SQL. */
public class Game {

    public enum Mode { AI, LOCAL }

    public enum Status { ONGOING, DARK_WON, LIGHT_WON, DRAW }

    private final String id;
    private final Mode mode;
    private Board board;
    private Color turn;
    private Status status;
    private int quietTurns;   // turns in a row with no capture and no promotion
    private int moveCount;

    public Game(String id, Mode mode, Board board, Color turn, Status status, int quietTurns, int moveCount) {
        this.id = id;
        this.mode = mode;
        this.board = board;
        this.turn = turn;
        this.status = status;
        this.quietTurns = quietTurns;
        this.moveCount = moveCount;
    }

    public static Game start(String id, Mode mode) {
        return new Game(id, mode, Board.initial(), Color.DARK, Status.ONGOING, 0, 0);
    }

    public List<Move> legalMoves() {
        return status == Status.ONGOING ? Rules.legalMoves(board, turn) : List.of();
    }

    /** The legal move whose path matches exactly, or null if the requested path is not legal. */
    public Move findLegalMove(List<Square> path) {
        return legalMoves().stream()
                .filter(move -> move.path().equals(path))
                .findFirst()
                .orElse(null);
    }

    /** Plays a move that came from {@link #legalMoves()} and updates turn and result. */
    public void play(Move move) {
        boolean quiet = move.captures().isEmpty() && !Rules.promotes(board, move);
        board = Rules.apply(board, move);
        quietTurns = quiet ? quietTurns + 1 : 0;
        moveCount++;
        turn = turn.opponent();

        if (Rules.legalMoves(board, turn).isEmpty()) {
            // No pieces left or every piece is blocked: the player who just moved wins.
            status = turn == Color.DARK ? Status.LIGHT_WON : Status.DARK_WON;
        } else if (quietTurns >= Rules.DRAW_AFTER_QUIET_TURNS) {
            status = Status.DRAW;
        }
    }

    public void resign(Color loser) {
        status = loser == Color.DARK ? Status.LIGHT_WON : Status.DARK_WON;
    }

    public String getId() { return id; }
    public Mode getMode() { return mode; }
    public Board getBoard() { return board; }
    public Color getTurn() { return turn; }
    public Status getStatus() { return status; }
    public int getQuietTurns() { return quietTurns; }
    public int getMoveCount() { return moveCount; }
}
