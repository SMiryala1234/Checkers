CREATE TABLE IF NOT EXISTS games (
    id           VARCHAR(36) PRIMARY KEY,
    status       VARCHAR(20) NOT NULL,
    current_turn VARCHAR(5)  NOT NULL,
    board        CHAR(64)    NOT NULL,
    quiet_turns  INT         NOT NULL DEFAULT 0,
    move_count   INT         NOT NULL DEFAULT 0,
    created_at   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS moves (
    game_id     VARCHAR(36)  NOT NULL,
    move_number INT          NOT NULL,
    color       VARCHAR(5)   NOT NULL,
    notation    VARCHAR(100) NOT NULL,
    PRIMARY KEY (game_id, move_number),
    FOREIGN KEY (game_id) REFERENCES games (id) ON DELETE CASCADE
);
