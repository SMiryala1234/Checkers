# Checkers

Classic American checkers in the browser. You can play against the computer or with two players on one screen.

**Stack:** Java 21 + Spring Boot (backend) · MySQL 8 (database) · React + Vite (frontend) · Docker Compose and Kubernetes (infrastructure)

## Run it

You need [Docker Desktop](https://www.docker.com/products/docker-desktop/). Nothing else.

```bash
docker compose up --build
```

Then open **http://localhost:8080**. The first build takes a few minutes, because Maven and npm download their dependencies. The backend's unit tests run during the build.

### Run on Kubernetes

These steps use the Kubernetes cluster built into Docker Desktop (Settings → Kubernetes → Enable).

```bash
docker compose build            # builds checkers-backend:latest and checkers-frontend:latest
kubectl apply -f k8s/
kubectl get pods -w             # wait until all pods are Running and READY
```

Then open **http://localhost:30080**. The backend pods may restart once or twice while MySQL starts up. That's expected: each backend pod only becomes ready once `/api/health` can reach the database.

To remove everything: `kubectl delete -f k8s/`

### Run without Docker (for development)

Start a MySQL server with a `checkers` database and a `checkers`/`checkers` user, then:

```bash
cd backend && mvn spring-boot:run      # API on :8081
cd frontend && npm install && npm run dev   # UI on :5173, forwards /api to :8081
```

Run the tests with `cd backend && mvn test`.

## How to play

- You play **Dark** and move first. Click a highlighted piece, then click one of the green dots.
- Pieces move diagonally forward. Jump over an opponent piece to capture it.
- **Captures are mandatory.** If a jump is available, only jumping pieces are highlighted.
- **Multi-jumps:** if the same piece can keep jumping, click each landing square in turn.
- Reach the far row to become a **king** (♛). Kings move backward too. Getting crowned ends your turn.
- You **win** when the opponent has no pieces or no legal moves. 40 moves each without a capture or a crowning is a **draw**.
- The game is saved after every move. Refresh the page and it picks up where you left off.

## How it works

```
Browser (React)  ──>  nginx  ──/api──>  Spring Boot  ──>  MySQL
```

1. The **frontend** draws the board and sends the player's move: the list of squares the piece visits.
2. The **backend** checks the move against the rules, saves it, plays the computer's reply, and returns the new state. The state includes **the list of legal moves for the next turn**.
3. The frontend only lets the player click moves from that list.

### Code layout

```
backend/src/main/java/com/checkers/
  game/        Rules, board and AI: plain Java, no Spring, no SQL (this is what the tests cover)
    Board.java       64-character board ('.', d/D dark man/king, l/L light man/king)
    Rules.java       legal move generation (mandatory captures, multi-jumps), applying moves
    Game.java        turn, win/draw detection
    Ai.java          minimax with alpha-beta pruning, 6 turns deep
  api/         Spring layer
    GameController.java   REST endpoints
    GameService.java      one transaction per request; runs the computer's reply
    GameRepository.java   all SQL, using JdbcTemplate
backend/src/main/resources/schema.sql   the two tables, created on startup
frontend/src/
  App.jsx      screens, status panel, move history
  Board.jsx    the board and click-to-move logic
  api.js       fetch calls
  styles.css
k8s/           mysql.yaml, backend.yaml, frontend.yaml
```

### API

| Method | Path | Body | Returns |
|---|---|---|---|
| `POST` | `/api/games` | `{"mode": "AI"}` or `{"mode": "LOCAL"}` | new game |
| `GET` | `/api/games/{id}` | | game |
| `POST` | `/api/games/{id}/moves` | `{"path": [{"row":5,"col":0},{"row":4,"col":1}]}` | game after your move (and the computer's reply) |
| `POST` | `/api/games/{id}/resign` | | finished game |
| `GET` | `/api/health` | | `{"status":"ok"}` once the database is reachable |

A game looks like this: `{ id, mode, status, turn, board: [8 strings], legalMoves: [{path, captures}], history: ["c3-d4", ...] }`.
Illegal moves return `400`, moves in a finished game return `409`, and unknown games return `404`, each with a `message`.

### Database

- `games`: one row per game, with the board stored as a 64-character string, whose turn it is, the status, and the draw counter.
- `moves`: one row per move, in notation such as `c3-d4` or `c3xe5xg7`.

## Decisions and trade-offs

- **The rules live only on the server.** The frontend never checks moves itself; it shows the `legalMoves` the server sends. The rules are written once, in Java, and tested once, and a player can't cheat by editing the JavaScript. The cost is one request per move, which is fine for a turn-based game.
- **A move is the full path.** A multi-jump is one move with several squares, so a turn is always one request and one transaction. That also makes it simple to check: the requested path must exactly match one of the generated legal moves.
- **The game logic is separate from the framework.** `game/` has no Spring or SQL, so the rules and AI can be tested with plain JUnit and no database.
- **JdbcTemplate instead of JPA/Hibernate.** There are only two tables and a handful of queries, so plain SQL is easier to read and has no hidden behavior.
- **The board is stored as a 64-character string.** It's easy to read in the database and maps directly to the board. The trade-off is that you can't query individual squares with SQL, which this game never needs.
- **Concurrent moves are handled with `SELECT … FOR UPDATE`.** The game row is locked for the whole move, so two tabs submitting at once can't corrupt the game.
- **The backend keeps no state in memory**, so Kubernetes can run several replicas behind one Service.
- **AI:** minimax with alpha-beta pruning, 6 turns deep, scoring only material (man = 100, king = 200). It's fast and never makes a one-move blunder, but it has no positional strategy. Equal moves are chosen at random so games vary.
- **Not built, on purpose:** user accounts, online play between two browsers, undo. With limited time, a correct and polished core game came first.

## What I'd do next

1. Online multiplayer: share a link, and update the other player through WebSockets or Server-Sent Events.
2. Difficulty levels and a stronger evaluation (center control, keeping the back row, kings near the end).
3. Undo, and replaying a finished game move by move.
4. Slide animations for moves, and sound.
5. API integration tests against a real MySQL (Testcontainers), and a GitHub Actions pipeline.
6. Kubernetes: a StatefulSet or managed database for MySQL, an Ingress, and secrets from a secret manager.

## Time spent

| Part | Time |
|---|---|
| Planning (game choice, stack, spec) | _fill in_ |
| Rules engine, AI and tests | _fill in_ |
| Spring API and MySQL | _fill in_ |
| React UI and styling | _fill in_ |
| Docker, Kubernetes | _fill in_ |
| README, testing it end to end | _fill in_ |
| **Total** | _fill in_ |

## AI usage

Built with Claude Code (Anthropic) as a coding agent. I chose the game, the stack and the scope, and reviewed and tested the result. The full agent transcripts are in [`transcripts/`](transcripts/).
