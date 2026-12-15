import type { GameAction, GameState } from '../game/game';
import { canClearInitial, canResume, canSetInitial, hasGivens } from '../game/game';
import type { MenuItem } from './Menu';

/**
 * The Play menu (the desktop game's Play menu): Check progress, Show solution, Restart game,
 * Resume game, and Set as / Clear initial board, for a puzzle you type in yourself. Check
 * progress is left out when the settings turn checking off.
 */
export function gameMenuItems(state: GameState, run: (action: GameAction) => void, onSetInitial: () => void, checking = true): MenuItem[] {
  return playItems(state, run, onSetInitial).filter((item) => checking || item.label !== CHECK);
}

const CHECK = 'Check progress';

function playItems(state: GameState, run: (action: GameAction) => void, onSetInitial: () => void): MenuItem[] {
  const playing = hasGivens(state) && !state.busy;
  const idle = state.puzzle !== null && !state.busy;
  return [
    {
      label: CHECK, title: 'Highlight wrong entries and count the cells left',
      onSelect: () => run({ type: 'check' }), disabled: !playing,
    },
    {
      label: 'Show solution', title: 'Fill in the whole solution (Resume game brings your game back)',
      onSelect: () => run({ type: 'showSolution' }), disabled: !playing || state.solutionShown,
    },
    {
      label: 'Restart game', title: 'Clear your entries and notes, back to the puzzle as given (Resume game brings them back)',
      onSelect: () => run({ type: 'restart' }), disabled: !playing,
    },
    {
      label: 'Resume game', title: 'Bring back the game you had before Restart game or Show solution',
      onSelect: () => run({ type: 'resume' }), disabled: !playing || !canResume(state),
    },
    {
      label: 'Set as initial board', title: 'Lock the digits on the board as the puzzle\'s givens',
      onSelect: onSetInitial, disabled: !idle || !canSetInitial(state),
    },
    {
      label: 'Clear initial board', title: 'Make the givens editable again, keeping the digits',
      onSelect: () => run({ type: 'clearInitial' }), disabled: !idle || !canClearInitial(state),
    },
  ];
}

/**
 * The everyday ones as buttons under the board: Check progress, Restart game and Resume game,
 * or Set as initial board while you type in a puzzle of your own. Show solution is in the Play
 * menu only, so it is not pressed by mistake. Check progress is left out when checking is off.
 */
export function GameActions({ state, run, onSetInitial, checking = true }: {
  state: GameState;
  run: (action: GameAction) => void;
  onSetInitial: () => void;
  checking?: boolean;
}) {
  const [check, , restart, resume, setInitial] = playItems(state, run, onSetInitial);
  const shown = hasGivens(state) ? (checking ? [check, restart, resume] : [restart, resume]) : [setInitial];
  return (
    <div className="actions">
      {shown.map((item) => (
        <button
          key={item.label}
          type="button"
          className={item === restart || item === resume ? 'secondary' : undefined}
          disabled={item.disabled}
          title={item.title}
          onClick={item.onSelect}
        >
          {item.label}
        </button>
      ))}
    </div>
  );
}
