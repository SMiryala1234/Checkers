-- Runs automatically when the backend starts (spring.sql.init.mode=always).

CREATE TABLE IF NOT EXISTS games (
    id           VARCHAR(36) PRIMARY KEY,
    mode         VARCHAR(10) NOT NULL,          -- AI or LOCAL
    status       VARCHAR(20) NOT NULL,          -- ONGOING, DARK_WON, LIGHT_WON, DRAW
    current_turn VARCHAR(5)  NOT NULL,          -- DARK or LIGHT
    board        CHAR(64)    NOT NULL,          -- 64 squares, row by row: . d D l L
    quiet_turns  INT         NOT NULL DEFAULT 0,
    move_count   INT         NOT NULL DEFAULT 0,
    created_at   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS moves (
    game_id     VARCHAR(36)  NOT NULL,
    move_number INT          NOT NULL,
    color       VARCHAR(5)   NOT NULL,
    notation    VARCHAR(100) NOT NULL,          -- e.g. c3-d4 or c3xe5xg7
    PRIMARY KEY (game_id, move_number),
    FOREIGN KEY (game_id) REFERENCES games (id) ON DELETE CASCADE
);
