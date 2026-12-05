import { useEffect, useState } from 'react';
import Board from './Board.jsx';
import * as api from './api.js';

const SAVED_GAME_KEY = 'checkers.gameId';
const FILES = 'abcdefgh';

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

export default function App() {
  const [game, setGame] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  // The player's move, shown on the board while the server (and the computer) answer.
  const [pendingMove, setPendingMove] = useState(null);

  // Resume the last game after a page refresh.
  useEffect(() => {
    const savedId = localStorage.getItem(SAVED_GAME_KEY);
    if (!savedId) {
      setLoading(false);
      return;
    }
    api
      .getGame(savedId)
      .then(setGame)
      .catch(() => localStorage.removeItem(SAVED_GAME_KEY))
      .finally(() => setLoading(false));
  }, []);

  async function run(action) {
    setBusy(true);
    setError('');
    try {
      const next = await action();
      setGame(next);
      localStorage.setItem(SAVED_GAME_KEY, next.id);
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
      setPendingMove(null);
    }
  }

  function handleMove(path) {
    setPendingMove(game.legalMoves.find((m) => m.path === path));
    run(async () => {
      // A short pause before the computer's reply makes its move easier to follow.
      const [next] = await Promise.all([api.playMove(game.id, path), sleep(game.mode === 'AI' ? 450 : 0)]);
      return next;
    });
  }

  function handleResign() {
    if (window.confirm('Resign this game?')) run(() => api.resign(game.id));
  }

  function leaveGame() {
    localStorage.removeItem(SAVED_GAME_KEY);
    setGame(null);
    setError('');
  }

  if (loading) return null;

  if (!game) {
    return (
      <main className="start">
        <h1 className="logo">Checkers</h1>
        <p className="tagline">Classic American checkers. Captures are mandatory.</p>
        <div className="start-buttons">
          <button className="btn btn-primary" disabled={busy} onClick={() => run(() => api.createGame('AI'))}>
            Play vs computer
          </button>
          <button className="btn" disabled={busy} onClick={() => run(() => api.createGame('LOCAL'))}>
            Two players, one screen
          </button>
        </div>
        {error && <p className="error">{error}</p>}
      </main>
    );
  }

  const over = game.status !== 'ONGOING';
  const board = pendingMove ? previewMove(game.board, pendingMove) : game.board;
  const lastMove = pendingMove ? pendingMove.path : parseNotation(game.history[game.history.length - 1]);
  const mustCapture = !over && game.legalMoves.length > 0 && game.legalMoves[0].captures.length > 0;

  return (
    <main className="game">
      <div className="board-wrap">
        <Board
          board={board}
          legalMoves={busy ? [] : game.legalMoves}
          lastMove={lastMove}
          disabled={busy || over}
          onMove={handleMove}
        />
        {over && (
          <div className="result-overlay">
            <div className="result-card">
              <h2>{resultText(game)}</h2>
              <button className="btn btn-primary" onClick={leaveGame}>New game</button>
            </div>
          </div>
        )}
      </div>

      <aside className="panel">
        <h1 className="logo logo-small">Checkers</h1>
        <p className="mode">{game.mode === 'AI' ? 'You (Dark) vs computer (Light)' : 'Two players, one screen'}</p>

        <div className={`status ${over ? 'status-over' : ''}`}>
          {!over && <span className={`turn-dot turn-${game.turn.toLowerCase()}`} />}
          {statusText(game, busy)}
        </div>
        {mustCapture && !busy && <p className="hint">You have a capture available, so you must jump.</p>}
        {error && <p className="error">{error}</p>}

        <div className="counts">
          <PieceCount label="Dark" color="dark" count={countPieces(game.board, 'd')} />
          <PieceCount label="Light" color="light" count={countPieces(game.board, 'l')} />
        </div>

        <h3 className="history-title">Moves</h3>
        <ol className="history">
          {pairs(game.history).map(([dark, light], i) => (
            <li key={i}>
              <span className="history-num">{i + 1}.</span>
              <span>{dark}</span>
              <span>{light ?? ''}</span>
            </li>
          ))}
          {game.history.length === 0 && <li className="history-empty">No moves yet. Dark moves first.</li>}
        </ol>

        <div className="actions">
          {!over && (
            <button className="btn" onClick={handleResign} disabled={busy}>Resign</button>
          )}
          <button className="btn" onClick={leaveGame} disabled={busy}>New game</button>
        </div>
      </aside>
    </main>
  );
}

function PieceCount({ label, color, count }) {
  return (
    <div className="count">
      <span className={`piece piece-${color} piece-mini`} />
      <span>{label}</span>
      <strong>{count}</strong>
    </div>
  );
}

function statusText(game, busy) {
  if (game.status === 'DRAW') return 'Draw: 40 moves each without a capture.';
  if (game.status !== 'ONGOING') return resultText(game);
  if (game.mode === 'AI') return busy ? 'Computer is thinking…' : 'Your move';
  return game.turn === 'DARK' ? 'Dark to move' : 'Light to move';
}

function resultText(game) {
  if (game.status === 'DRAW') return 'Draw';
  const darkWon = game.status === 'DARK_WON';
  if (game.mode === 'AI') return darkWon ? 'You win! 🎉' : 'The computer wins';
  return darkWon ? 'Dark wins' : 'Light wins';
}

function countPieces(board, letter) {
  return board.join('').toLowerCase().split(letter).length - 1;
}

/** Display only: shows the player's own move right away while waiting for the server. */
function previewMove(board, move) {
  const cells = board.map((row) => row.split(''));
  const from = move.path[0];
  const to = move.path[move.path.length - 1];
  const piece = cells[from.row][from.col];
  cells[from.row][from.col] = '.';
  move.captures.forEach((s) => (cells[s.row][s.col] = '.'));
  cells[to.row][to.col] = piece;
  return cells.map((row) => row.join(''));
}

/** "c3-d4" or "c3xe5xg7" -> list of squares, used to highlight the last move. */
function parseNotation(text) {
  if (!text) return null;
  return text.split(/[-x]/).map((name) => ({ row: 8 - Number(name[1]), col: FILES.indexOf(name[0]) }));
}

function pairs(list) {
  const result = [];
  for (let i = 0; i < list.length; i += 2) result.push([list[i], list[i + 1]]);
  return result;
}
