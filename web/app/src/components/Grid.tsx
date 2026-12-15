import { useEffect, useRef } from 'react';
import type { Dispatch } from 'react';
import type { GameAction, GameState } from '../game/game';
import { isGiven, size, typeDigit, visibleNotes } from '../game/game';

/** How long to wait for a second digit (10 and up) on boards bigger than 9×9. */
const SECOND_DIGIT_MS = 900;

/** Press and hold a cell this long to switch pencil mode (before Android's own long press). */
const HOLD_MS = 450;

/** A finger that moves farther than this is scrolling, not holding. */
const HOLD_SLOP_PX = 10;

const MOVES: Record<string, [number, number]> = {
  ArrowLeft: [-1, 0],
  ArrowRight: [1, 0],
  ArrowUp: [0, -1],
  ArrowDown: [0, 1],
};

interface GridProps {
  state: GameState;
  dispatch: Dispatch<GameAction>;
}

/** Keys typed into these stay theirs (the seed field, the drop-downs). */
function isFormField(target: EventTarget | null): boolean {
  return target instanceof HTMLElement && ['INPUT', 'SELECT', 'TEXTAREA'].includes(target.tagName);
}

/**
 * The board. Click or tap a cell to select it; type digits, Backspace or Delete to erase,
 * and use the arrow keys to move. The keys work anywhere on the page except in form fields,
 * so they keep working after a click on the number pad. Screen readers hear each cell's
 * row, column and value.
 */
export function Grid({ state, dispatch }: GridProps) {
  const n = size(state);
  const box = state.puzzle?.box;
  const gridRef = useRef<HTMLDivElement>(null);
  const hold = useRef<{ timer: number; x: number; y: number } | null>(null);
  const lastHold = useRef(0);

  /**
   * Right-click, or press and hold, on a cell: select it and switch pencil mode, which stays
   * switched (as the Pencil button and P do).
   */
  const switchModeOn = (index: number) => {
    dispatch({ type: 'select', index });
    dispatch({ type: 'togglePencil' });
    navigator.vibrate?.(15);
    gridRef.current?.focus();
  };

  const cancelHold = () => {
    if (hold.current) window.clearTimeout(hold.current.timer);
    hold.current = null;
  };
  const pending = useRef<{ digit: number; timer: number } | null>(null);
  const boardSize = useRef(n);
  boardSize.current = n;

  // Drop a half-typed number when the selection or the puzzle changes.
  useEffect(() => clearPending(), [state.selected, state.puzzle]);

  useEffect(() => {
    const listener = (event: KeyboardEvent) => {
      // Keys belong to the board, except in form fields and menus, and while a dialog is open.
      const dialogOpen = document.querySelector('dialog[open]') !== null;
      const inMenu = event.target instanceof Element && event.target.closest('.menu') !== null;
      if (isFormField(event.target) || dialogOpen || inMenu) return;
      // Ctrl+Z undoes; Ctrl+Shift+Z and Ctrl+Y redo (Cmd on a Mac).
      const key = event.key.toLowerCase();
      if ((event.ctrlKey || event.metaKey) && !event.altKey && (key === 'z' || key === 'y')) {
        event.preventDefault();
        clearPending();
        dispatch({ type: key === 'z' && !event.shiftKey ? 'undo' : 'redo' });
        return;
      }
      if (!event.ctrlKey && !event.metaKey && !event.altKey) {
        onKeyDown(event);
      }
    };
    window.addEventListener('keydown', listener);
    return () => window.removeEventListener('keydown', listener);
  }, [dispatch]); // dispatch never changes; the board size is read through a ref.

  function clearPending() {
    if (pending.current) {
      window.clearTimeout(pending.current.timer);
      pending.current = null;
    }
  }

  function onKeyDown(event: KeyboardEvent) {
    const n = boardSize.current;
    if (n === 0) return;
    const move = MOVES[event.key];
    if (move) {
      event.preventDefault();
      dispatch({ type: 'move', dx: move[0], dy: move[1] });
      return;
    }
    // Space too, except on a button, which Space presses.
    const onButton = event.target instanceof Element && event.target.closest('button, a, summary') !== null;
    if (event.key === 'p' || event.key === 'P' || (event.key === ' ' && !onButton)) {
      event.preventDefault();
      clearPending();
      dispatch({ type: 'togglePencil' });
      return;
    }
    if (event.key === 'Backspace' || event.key === 'Delete') {
      event.preventDefault();
      clearPending();
      dispatch({ type: 'erase' });
      return;
    }
    if (/^[0-9]$/.test(event.key)) {
      event.preventDefault();
      const before = pending.current?.digit ?? null;
      clearPending();
      const { enter, pending: wait } = typeDigit(before, Number(event.key), n);
      if (enter !== null) {
        dispatch({ type: 'input', digit: enter });
      }
      if (wait !== null) {
        const timer = window.setTimeout(() => {
          pending.current = null;
          dispatch({ type: 'input', digit: wait });
        }, SECOND_DIGIT_MS);
        pending.current = { digit: wait, timer };
      }
    }
  }

  if (!state.puzzle || !box) {
    return <div className="grid grid-empty" aria-hidden="true" />;
  }

  const selected = state.selected;
  const selX = selected === null ? -1 : selected % n;
  const selY = selected === null ? -1 : Math.floor(selected / n);
  const sameBox = (x: number, y: number) =>
    selected !== null && Math.floor(x / box.width) === Math.floor(selX / box.width) && Math.floor(y / box.height) === Math.floor(selY / box.height);

  return (
    <div
      ref={gridRef}
      className={state.pencil ? 'grid pencil-on' : 'grid'}
      role="grid"
      aria-label={`Sudoku board, ${n} by ${n}`}
      aria-rowcount={n}
      aria-colcount={n}
      aria-activedescendant={selected === null ? undefined : `cell-${selected}`}
      tabIndex={0}
      style={{ ['--size' as string]: n }}
    >
      {Array.from({ length: n }, (_, y) => (
        <div role="row" className="row" key={y} aria-rowindex={y + 1}>
          {Array.from({ length: n }, (_, x) => {
            const i = y * n + x;
            const value = state.values[i];
            const given = isGiven(state, i);
            const mistake = state.mistakes.has(i);
            const classes = ['cell'];
            if (given) classes.push('given');
            if (mistake) classes.push('mistake');
            if (i === selected) classes.push('selected');
            else if (x === selX || y === selY || sameBox(x, y)) classes.push('peer');
            if ((x + 1) % box.width === 0 && x < n - 1) classes.push('box-right');
            if ((y + 1) % box.height === 0 && y < n - 1) classes.push('box-bottom');
            const notes = visibleNotes(state, i);
            const label = `Row ${y + 1}, column ${x + 1}: ${value || 'empty'}${given ? ', given' : ''}${mistake ? ', wrong' : ''}`
              + (notes.length ? `, notes ${notes.join(' ')}` : '');
            return (
              <div
                key={x}
                id={`cell-${i}`}
                role="gridcell"
                aria-colindex={x + 1}
                aria-selected={i === selected}
                aria-readonly={given || state.solutionShown}
                aria-label={label}
                className={classes.join(' ')}
                onClick={() => {
                  dispatch({ type: 'select', index: i });
                  gridRef.current?.focus();
                }}
                onContextMenu={(event) => {
                  event.preventDefault();
                  // Android sends this after a long press too: the hold below already switched.
                  if (Date.now() - lastHold.current < 1000) return;
                  switchModeOn(i);
                }}
                onPointerDown={(event) => {
                  if (event.pointerType === 'mouse') return; // a mouse right-clicks instead
                  cancelHold();
                  hold.current = {
                    x: event.clientX,
                    y: event.clientY,
                    timer: window.setTimeout(() => {
                      hold.current = null;
                      lastHold.current = Date.now();
                      switchModeOn(i);
                    }, HOLD_MS),
                  };
                }}
                onPointerMove={(event) => {
                  const start = hold.current;
                  if (start && Math.hypot(event.clientX - start.x, event.clientY - start.y) > HOLD_SLOP_PX) cancelHold();
                }}
                onPointerUp={cancelHold}
                onPointerCancel={cancelHold}
                onPointerLeave={cancelHold}
              >
                {value ? value : notes.length > 0 && (
                  // Each slot keeps its place (left, middle, right), so a note does not move
                  // when another is added.
                  <span className="notes" aria-hidden="true">
                    {state.notes[i].map((note, k) => <span key={k}>{note || ''}</span>)}
                  </span>
                )}
              </div>
            );
          })}
        </div>
      ))}
    </div>
  );
}
