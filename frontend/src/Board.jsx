import { useEffect, useState } from 'react';

const FILES = 'abcdefgh';

const sameSquare = (a, b) => a.row === b.row && a.col === b.col;
const includesSquare = (list, square) => list.some((s) => sameSquare(s, square));
const startsWith = (move, prefix) =>
  prefix.every((square, i) => move.path[i] && sameSquare(move.path[i], square));

/**
 * Draws the board and lets the player build a move by clicking squares.
 * The board knows nothing about the rules: it only offers moves from `legalMoves`,
 * which the server sends with every game state.
 */
export default function Board({ board, legalMoves, lastMove, disabled, onMove }) {
  // The squares clicked so far for the move being built: [] = nothing selected,
  // [from] = piece selected, [from, a, ...] = in the middle of a multi-jump.
  const [path, setPath] = useState([]);

  // A new position from the server clears any half-built move.
  useEffect(() => setPath([]), [legalMoves]);

  const movablePieces = disabled ? [] : legalMoves.map((m) => m.path[0]);
  const candidates = path.length ? legalMoves.filter((m) => startsWith(m, path)) : [];
  const targets = candidates.map((m) => m.path[path.length]).filter(Boolean);
  // Pieces already jumped during a multi-jump that is still being entered.
  const jumpedSoFar = candidates.length ? candidates[0].captures.slice(0, path.length - 1) : [];

  function handleClick(square) {
    if (disabled) return;

    if (includesSquare(targets, square)) {
      const next = [...path, square];
      const complete = legalMoves.find((m) => m.path.length === next.length && startsWith(m, next));
      if (complete) {
        setPath([]);
        onMove(complete.path);
      } else {
        setPath(next); // multi-jump continues: wait for the next landing square
      }
      return;
    }

    if (includesSquare(movablePieces, square)) {
      setPath(path.length === 1 && sameSquare(path[0], square) ? [] : [square]);
      return;
    }
    setPath([]);
  }

  // What to draw on a square: during a multi-jump the piece is shown where it currently stands.
  function pieceAt(row, col) {
    const square = { row, col };
    if (path.length > 1) {
      if (sameSquare(square, path[0])) return '.';
      if (sameSquare(square, path[path.length - 1])) return board[path[0].row][path[0].col];
    }
    return board[row][col];
  }

  return (
    <div className="board" role="grid" aria-label="Checkers board">
      {board.map((rowText, row) =>
        [...rowText].map((_, col) => {
          const square = { row, col };
          const playable = (row + col) % 2 === 1;
          const piece = pieceAt(row, col);
          const name = `${FILES[col]}${8 - row}`;

          const classes = ['square', playable ? 'square-dark' : 'square-light'];
          if (lastMove && includesSquare(lastMove, square)) classes.push('last-move');
          if (path.length && sameSquare(path[path.length - 1], square)) classes.push('selected');
          if (includesSquare(targets, square)) classes.push('target');
          if (path.length === 0 && includesSquare(movablePieces, square)) classes.push('movable');

          return (
            <button
              key={name}
              type="button"
              className={classes.join(' ')}
              onClick={() => handleClick(square)}
              disabled={!playable}
              aria-label={`${name}${piece !== '.' ? ', ' + describe(piece) : ''}`}
            >
              {col === 0 && <span className="coord coord-rank">{8 - row}</span>}
              {row === 7 && <span className="coord coord-file">{FILES[col]}</span>}
              {piece !== '.' && (
                <span
                  className={[
                    'piece',
                    piece.toLowerCase() === 'd' ? 'piece-dark' : 'piece-light',
                    piece === piece.toUpperCase() ? 'king' : '',
                    includesSquare(jumpedSoFar, square) ? 'jumped' : '',
                  ].join(' ')}
                >
                  {piece === piece.toUpperCase() && <span className="crown">♛</span>}
                </span>
              )}
            </button>
          );
        })
      )}
    </div>
  );
}

function describe(piece) {
  const color = piece.toLowerCase() === 'd' ? 'dark' : 'light';
  return piece === piece.toUpperCase() ? `${color} king` : `${color} piece`;
}
