# Checkers

Two-player checkers in the browser, played on one shared screen.

**Stack:** Java 21 + Spring Boot · MySQL 8 · React + Vite · Docker Compose · Kubernetes

## Run it

Requires [Docker Desktop](https://www.docker.com/products/docker-desktop/).

```bash
docker compose up --build
```

Open **http://localhost:8080**. The first build takes a few minutes.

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
- The game saves after every move, so refreshing won't lose it.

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

## Key decisions

- **Rules live only on the server**, so they're written and tested once, and players can't cheat by editing JavaScript.
- **Game logic is separate from Spring and SQL**, so it's tested with plain JUnit.
- **Plain SQL (JdbcTemplate)** instead of JPA, since there are only two tables.
- **Row locking (`SELECT … FOR UPDATE`)** prevents two simultaneous moves from corrupting a game.
- **Stateless backend**, so Kubernetes can run multiple copies.
- **Skipped on purpose:** AI opponent, online play, accounts and undo, so I could focus on a correct, polished core game.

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
