import type { Dispatch } from 'react';
import type { GameAction, GameState } from '../game/game';
import { isEditable, size } from '../game/game';

/** Digits 1 to n and Erase, for touch screens and for boards bigger than 9×9. */
export function NumberPad({ state, dispatch }: { state: GameState; dispatch: Dispatch<GameAction> }) {
  const n = size(state);
  if (n === 0) return null;
  const enabled = isEditable(state, state.selected);

  return (
    <div className="pad" role="group" aria-label="Enter a number">
      {Array.from({ length: n }, (_, i) => i + 1).map((digit) => (
        <button key={digit} type="button" disabled={!enabled} onClick={() => dispatch({ type: 'input', digit })}>
          {digit}
        </button>
      ))}
      <button type="button" className="erase" disabled={!enabled} onClick={() => dispatch({ type: 'erase' })}>
        Erase
      </button>
    </div>
  );
}
