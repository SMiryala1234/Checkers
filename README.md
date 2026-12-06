# Checkers

Two-player checkers in the browser, played on one shared screen.

**Stack:** Java 21 + Spring Boot · MySQL 8 · React + Vite · Docker Compose · Kubernetes

## Run it

Requires [Docker Desktop](https://www.docker.com/products/docker-desktop/).

```bash
docker compose up --build
```

Open **http://localhost:8080**.

**Kubernetes** (Docker Desktop → Settings → Kubernetes → Enable):
```bash
docker compose build
kubectl apply -f k8s/
```
Open **http://localhost:30080**. Remove with `kubectl delete -f k8s/`.

**Tests:** `cd backend && mvn test`

## How to play

- Click **Play**. Dark moves first. Click a highlighted piece, then a green dot.
- Captures are mandatory, and multi-jumps are allowed.
- Reach the far row to become a **king**, which can move backward.
- Win when the opponent has no pieces or moves. 40 moves each with no capture is a draw.
- The game saves after every move.

## How it works

```
Browser (React) → nginx → Spring Boot → MySQL
```

The frontend sends a move. The backend checks it against the rules, saves it, and returns the new board plus the legal moves for the next turn. The frontend only allows moves from that list.

```
backend/   game/ (rules, no Spring or SQL) · api/ (REST endpoints, SQL)
frontend/  App.jsx (screens) · Board.jsx (board) · api.js (backend calls)
k8s/       Kubernetes configs
```

## Design

- Rules live only on the server. The frontend never checks moves.
- Game logic is separate from Spring and SQL and is tested with JUnit.
- Database access uses plain SQL (JdbcTemplate).
- `SELECT … FOR UPDATE` locks a game row during a move.
- The backend keeps no state in memory, so Kubernetes can run multiple copies.
- Not included: AI opponent, online play, accounts, undo.

## Next steps

1. Online multiplayer with WebSockets
2. Computer opponent (minimax)
3. Undo and game replay
4. Integration tests and CI with GitHub Actions

## Time spent

| Part | Time |
|---|---|
| Planning | _fill in_ |
| Rules engine and tests | _fill in_ |
| Spring API and MySQL | _fill in_ |
| React UI | _fill in_ |
| Docker, Kubernetes | _fill in_ |
| README and testing | _fill in_ |
| **Total** | _fill in_ |

## AI usage

Built with Claude Code (Anthropic) as a coding agent. I chose the game, stack and scope, and reviewed and tested the result. Transcripts are in [`transcripts/`](transcripts/).
