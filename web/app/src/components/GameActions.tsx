import type { Dispatch } from 'react';
import type { GameAction, GameState } from '../game/game';
import { canClearInitial, canResume, canSetInitial, hasGivens } from '../game/game';

/**
 * The desktop game's Game menu: Check progress, Show solution, Restart game, Resume game, and
 * Set as / Clear initial board, for a puzzle you type in yourself.
 */
export function GameActions({ state, dispatch, onSetInitial }: {
  state: GameState;
  dispatch: Dispatch<GameAction>;
  /** Setting the initial board asks the engine first whether the board has a solution. */
  onSetInitial: () => void;
}) {
  const playing = hasGivens(state) && !state.busy;
  const idle = state.puzzle !== null && !state.busy;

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
      <button type="button" className="secondary" disabled={!playing || !canResume(state)} onClick={() => dispatch({ type: 'resume' })}>
        Resume game
      </button>
      {hasGivens(state) ? (
        <button type="button" className="secondary" disabled={!idle || !canClearInitial(state)} onClick={() => dispatch({ type: 'clearInitial' })}>
          Clear initial board
        </button>
      ) : (
        <button type="button" disabled={!idle || !canSetInitial(state)} onClick={onSetInitial}>
          Set as initial board
        </button>
      )}
    </div>
  );
}
