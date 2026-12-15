import type { Dispatch, ReactNode } from 'react';
import type { GameAction, GameState } from '../game/game';
import { canRedo, canUndo, isEditable, size } from '../game/game';

/**
 * Digits 1 to n for touch screens and for boards bigger than 9×9, and below them Undo, Redo,
 * Erase and the Pencil toggle. In pencil mode the digits go into the selected cell's notes
 * (P or Space on the keyboard does the same).
 *
 * `instead`, when given, takes the digits' place (the buttons for the next puzzle, once this one
 * is solved). It covers the space the digits take, so nothing below moves, whatever the size.
 */
export function NumberPad({ state, dispatch, instead }: { state: GameState; dispatch: Dispatch<GameAction>; instead?: ReactNode }) {
  const n = size(state);
  if (n === 0) return null;
  const enabled = isEditable(state, state.selected);
  // Up to 9×9 the digits share one row; bigger boards wrap onto more rows.
  const oneRow = n <= 9;
  const classes = ['digits'];
  if (oneRow) classes.push('one-row');
  if (state.pencil) classes.push('pencil-on');
  if (instead) classes.push('covered');

  return (
    <div
      className="pad"
      // A click or tap leaves the focus on the board, so the keyboard (Space, P, digits, arrows)
      // keeps working there. Tab still reaches the keys.
      onMouseDown={(event) => event.preventDefault()}
    >
      <div
        className={classes.join(' ')}
        role="group"
        aria-label={state.pencil ? 'Enter a note' : 'Enter a number'}
        style={{ ['--keys' as string]: n }}
      >
        {Array.from({ length: n }, (_, i) => i + 1).map((digit) => (
          <button
            key={digit}
            type="button"
            disabled={!enabled}
            onClick={() => dispatch({ type: 'input', digit })}
            title={state.pencil ? `Add or remove the note ${digit} in the selected cell` : `Enter ${digit} in the selected cell`}
          >
            {digit}
          </button>
        ))}
        {instead}
      </div>
      <div className="tools" role="group" aria-label="Edit">
        <button
          type="button"
          className="undo"
          disabled={!canUndo(state)}
          onClick={() => dispatch({ type: 'undo' })}
          aria-keyshortcuts="Control+Z"
          title="Undo your last move: a number or a pencil mark (Ctrl+Z)"
        >
          <span aria-hidden="true">↶</span> Undo
        </button>
        <button
          type="button"
          className="redo"
          disabled={!canRedo(state)}
          onClick={() => dispatch({ type: 'redo' })}
          aria-keyshortcuts="Control+Shift+Z Control+Y"
          title="Redo the move you undid (Ctrl+Shift+Z or Ctrl+Y)"
        >
          <span aria-hidden="true">↷</span> Redo
        </button>
        <button
          type="button"
          className="erase"
          disabled={!enabled}
          onClick={() => dispatch({ type: 'erase' })}
          aria-keyshortcuts="Backspace Delete"
          title="Erase: clear the selected cell; on an empty cell, clear its notes (Backspace or Delete)"
        >
          <span aria-hidden="true">⌫</span> Erase
        </button>
        <button
          type="button"
          className="pencil"
          aria-pressed={state.pencil}
          aria-keyshortcuts="P Space"
          title="Pencil marks: when on, digits go into the selected cell's notes (P or Space, or right-click or press and hold a cell)"
          onClick={() => dispatch({ type: 'togglePencil' })}
        >
          <span aria-hidden="true">✎</span> Pencil
        </button>
      </div>
    </div>
  );
}
