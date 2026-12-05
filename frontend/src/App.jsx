import { useEffect, useState } from 'react';
import Board from './Board.jsx';
import * as api from './api.js';

const SAVED_GAME_KEY = 'checkers.gameId';
const FILES = 'abcdefgh';

export default function App() {
  const [game, setGame] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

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

  // Runs one API call and shows its result (or its error message).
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
    }
  }

  function handleResign() {
    if (window.confirm(`${colorName(game.turn)}, do you want to resign?`)) {
      run(() => api.resign(game.id));
    }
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
        <p className="tagline">Two players, one board. Dark moves first.</p>
        <button className="btn btn-primary btn-big" disabled={busy} onClick={() => run(api.createGame)}>
          Play
        </button>
        {error && <p className="error">{error}</p>}
      </main>
    );
  }

  const over = game.status !== 'ONGOING';
  const mustCapture = !over && game.legalMoves.length > 0 && game.legalMoves[0].captures.length > 0;

  return (
    <main className="game">
      <div className="board-wrap">
        <Board
          board={game.board}
          legalMoves={game.legalMoves}
          lastMove={parseNotation(game.history[game.history.length - 1])}
          disabled={busy || over}
          onMove={(path) => run(() => api.playMove(game.id, path))}
        />
        {over && (
          <div className="result-overlay">
            <div className="result-card">
              <h2>{resultText(game.status)}</h2>
              <button className="btn btn-primary" onClick={leaveGame}>New game</button>
            </div>
          </div>
        )}
      </div>

      <aside className="panel">
        <h1 className="logo logo-small">Checkers</h1>

        <div className={`status ${over ? 'status-over' : ''}`}>
          {!over && <span className={`turn-dot turn-${game.turn.toLowerCase()}`} />}
          {over ? resultText(game.status) : `${colorName(game.turn)} to move`}
        </div>
        {mustCapture && <p className="hint">{colorName(game.turn)} has a capture, so it must jump.</p>}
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
          {game.history.length === 0 && <li className="history-empty">No moves yet.</li>}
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

const colorName = (turn) => (turn === 'DARK' ? 'Dark' : 'Light');

function resultText(status) {
  if (status === 'DRAW') return 'Draw';
  return status === 'DARK_WON' ? 'Dark wins!' : 'Light wins!';
}

function countPieces(board, letter) {
  return board.join('').toLowerCase().split(letter).length - 1;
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
