import type { Dispatch } from 'react';
import type { GameAction, GameState } from '../game/game';
import { isEditable, size } from '../game/game';

/**
 * Digits 1 to n, Erase and the Pencil toggle, for touch screens and for boards bigger than 9×9.
 * In pencil mode the digits go into the selected cell's notes (P or Space on the keyboard does the same).
 */
export function NumberPad({ state, dispatch }: { state: GameState; dispatch: Dispatch<GameAction> }) {
  const n = size(state);
  if (n === 0) return null;
  const enabled = isEditable(state, state.selected);
  // Up to 9×9 the digits, Erase and Pencil share one row; bigger boards wrap onto more rows.
  const oneRow = n <= 9;
  const classes = ['pad'];
  if (oneRow) classes.push('one-row');
  if (state.pencil) classes.push('pencil-on');

  return (
    <div
      className={classes.join(' ')}
      role="group"
      aria-label={state.pencil ? 'Enter a note' : 'Enter a number'}
      style={{ ['--keys' as string]: n + 2 }}
      // A click or tap leaves the focus on the board, so the keyboard (Space, P, digits, arrows)
      // keeps working there. Tab still reaches the keys.
      onMouseDown={(event) => event.preventDefault()}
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
      <button
        type="button"
        className="erase"
        disabled={!enabled}
        onClick={() => dispatch({ type: 'erase' })}
        aria-label="Erase"
        title="Erase: clear the selected cell; on an empty cell, clear its notes (Backspace or Delete)"
      >
        {oneRow ? '⌫' : 'Erase'}
      </button>
      <button
        type="button"
        className="pencil"
        aria-pressed={state.pencil}
        aria-keyshortcuts="P Space"
        aria-label="Pencil"
        title="Pencil marks: when on, digits go into the selected cell's notes (P or Space, or right-click or press and hold a cell)"
        onClick={() => dispatch({ type: 'togglePencil' })}
      >
        {oneRow ? '✎' : '✎ Pencil (P)'}
      </button>
    </div>
  );
}
