import type { Dispatch } from 'react';
import type { GameAction, GameState } from '../game/game';

/** The desktop game's Game menu: Check progress, Show solution and Restart game. */
export function GameActions({ state, dispatch }: { state: GameState; dispatch: Dispatch<GameAction> }) {
  const playing = state.puzzle !== null && !state.busy;

  return (
    <div className="actions">
      <button type="button" disabled={!playing} onClick={() => dispatch({ type: 'check' })}>
        Check progress
      </button>
      <button type="button" disabled={!playing || state.solutionShown} onClick={() => dispatch({ type: 'showSolution' })}>
        Show solution
      </button>
      <button type="button" className="secondary" disabled={!playing} onClick={() => dispatch({ type: 'restart' })}>
        Restart
      </button>
    </div>
  );
}
