# Checkers

Two-player checkers in the browser, played on one shared screen.

Stack: Java 21 + Spring Boot · MySQL 8 · React + Vite · Docker · Kubernetes

## Run it

Requires [Docker Desktop](https://www.docker.com/products/docker-desktop/).

```bash
docker compose up --build
```

Open http://localhost:8080.

To run on Kubernetes instead:
```bash
docker compose build
kubectl apply -f k8s/
```
Open http://localhost:30080.

## How to play

- Click Play. Dark moves first. Click a highlighted piece, then a green dot.
- Captures are mandatory, and multi-jumps are allowed.
- Reaching the far row makes a king, which can move backward.
- A player wins when the opponent has no pieces or moves.

## How it works

```
Browser (React) → nginx → Spring Boot → MySQL
```

The frontend sends a move. The backend checks it against the rules, saves it, and returns the new board and the next legal moves.

## Time spent

| Part | Time |
|---|---|
| Planning | _fill in_ |
| Backend | _fill in_ |
| Frontend | _fill in_ |
| Docker, Kubernetes | _fill in_ |
| Total | _fill in_ |

## AI usage

Built with Claude Code (Anthropic). I chose the game, stack and scope, and reviewed and tested the result. Transcripts are in [`transcripts/`](transcripts/).
