/**
 * What the screen shows while you play: the puzzle's given cells, your entries, the
 * selected cell, highlighted mistakes and the status line. The puzzles and their
 * solutions come from the Java engine; this only keeps track of the play.
 *
 * Cells are row by row: index = y * size + x, 0 = empty.
 */
import type { Puzzle, Solution } from '../engine/types';
import { boardSize } from '../engine/types';

export interface GameState {
  puzzle: Puzzle | null;
  /** The board on screen: the given cells plus your entries. */
  values: number[];
  /**
   * Pencil marks: NOTE_SLOTS numbers per cell, 0 = empty slot, as the desktop game's
   * "auxiliary cells" (and its .gxml files) keep them. Shown on empty cells only.
   */
  notes: number[][];
  /** True when digits go into the selected cell's notes instead of the cell. */
  pencil: boolean;
  /** The puzzle's solution, once the engine has found it. */
  solution: number[] | null;
  /** Why there is no solution, when the engine found none (an opened file can be unsolvable). */
  solutionError: string | null;
  selected: number | null;
  /** Cells highlighted as wrong by the last "Check progress". */
  mistakes: ReadonlySet<number>;
  solutionShown: boolean;
  /** True while the engine generates a puzzle. */
  busy: boolean;
  status: string;
}

export type GameAction =
  | { type: 'generating'; seed: number }
  | { type: 'generated'; puzzle: Puzzle }
  | { type: 'failed'; message: string }
  | { type: 'solutionFound'; name: string; solution: Solution }
  | { type: 'solutionFailed'; name: string; message: string }
  | { type: 'status'; status: string }
  | { type: 'loaded'; puzzle: Puzzle; values: number[]; notes: number[][]; status: string }
  | { type: 'select'; index: number }
  | { type: 'move'; dx: number; dy: number }
  | { type: 'input'; digit: number }
  | { type: 'erase' }
  | { type: 'togglePencil' }
  | { type: 'check' }
  | { type: 'showSolution' }
  | { type: 'restart' };

/** Pencil-mark slots per cell, as in the desktop game. */
export const NOTE_SLOTS = 3;

export function emptyNotes(cells: number): number[][] {
  return Array.from({ length: cells }, () => new Array<number>(NOTE_SLOTS).fill(0));
}

export const initialState: GameState = {
  puzzle: null,
  values: [],
  notes: [],
  pencil: false,
  solution: null,
  solutionError: null,
  selected: null,
  mistakes: new Set(),
  solutionShown: false,
  busy: false,
  status: 'Welcome to Sudoku!',
};

export function size(state: GameState): number {
  return state.puzzle ? boardSize(state.puzzle.box) : 0;
}

export function isGiven(state: GameState, index: number): boolean {
  return (state.puzzle?.cells[index] ?? 0) !== 0;
}

/** Whether the cell can take an entry now: a cell you fill in, and the solution not shown. */
export function isEditable(state: GameState, index: number | null): index is number {
  return index !== null && state.puzzle !== null && !isGiven(state, index) && !state.solutionShown;
}

export function emptyCells(values: number[]): number {
  return values.filter((v) => v === 0).length;
}

function named(state: GameState, message: string): string {
  return `'${state.puzzle?.name ?? 'Board'}' ${message}`;
}

function withValue(state: GameState, index: number, value: number): GameState {
  const values = state.values.slice();
  values[index] = value;
  const mistakes = new Set(state.mistakes);
  mistakes.delete(index); // A cell marked wrong is no longer marked once you change it.
  return { ...state, values, mistakes };
}

function withNotes(state: GameState, index: number, cellNotes: number[]): GameState {
  const notes = state.notes.slice();
  notes[index] = cellNotes;
  return { ...state, notes };
}

/**
 * A digit typed in pencil mode: removes it if the cell's notes have it, otherwise adds it
 * in the first free slot. With all slots taken, the oldest note makes room.
 */
export function toggleNote(cellNotes: number[], digit: number): number[] {
  const kept = cellNotes.filter((n) => n !== 0);
  const next = kept.includes(digit) ? kept.filter((n) => n !== digit) : [...kept, digit].slice(-NOTE_SLOTS);
  return [...next, ...new Array<number>(NOTE_SLOTS - next.length).fill(0)];
}

/** The notes worth showing for a cell: only on an empty cell. */
export function visibleNotes(state: GameState, index: number): number[] {
  return state.values[index] === 0 ? (state.notes[index] ?? []).filter((n) => n !== 0) : [];
}

export function gameReducer(state: GameState, action: GameAction): GameState {
  switch (action.type) {
    case 'generating':
      return { ...state, busy: true, status: `Generating board with seed ${action.seed}…` };

    case 'generated': {
      const values = action.puzzle.cells.slice();
      return {
        ...initialState,
        puzzle: action.puzzle,
        values,
        notes: emptyNotes(values.length),
        pencil: state.pencil,
        status: `'${action.puzzle.name}' is shown. Empty cells: ${emptyCells(values)}`,
      };
    }

    case 'failed':
      return { ...state, busy: false, status: action.message };

    case 'solutionFound':
      // Ignore a solution that arrives for a puzzle no longer on screen.
      if (state.puzzle?.name !== action.name || !action.solution.solved) {
        return state;
      }
      return { ...state, solution: action.solution.cells };

    case 'status':
      return { ...state, status: action.status };

    case 'solutionFailed':
      return state.puzzle?.name === action.name ? { ...state, solutionError: action.message } : state;

    case 'loaded':
      return {
        ...initialState,
        puzzle: action.puzzle,
        values: action.values.slice(),
        notes: action.notes,
        pencil: state.pencil,
        // A full board is a solved one, as the desktop game takes it.
        solutionShown: emptyCells(action.values) === 0,
        status: action.status,
      };

    case 'select':
      return state.puzzle && action.index >= 0 && action.index < state.values.length
        ? { ...state, selected: action.index }
        : state;

    case 'move': {
      const n = size(state);
      if (n === 0) return state;
      if (state.selected === null) return { ...state, selected: 0 };
      const x = Math.min(n - 1, Math.max(0, (state.selected % n) + action.dx));
      const y = Math.min(n - 1, Math.max(0, Math.floor(state.selected / n) + action.dy));
      return { ...state, selected: y * n + x };
    }

    case 'input':
      if (!isEditable(state, state.selected) || action.digit < 1 || action.digit > size(state)) {
        return state;
      }
      if (state.pencil) {
        // Notes go on empty cells only.
        return state.values[state.selected] === 0
          ? withNotes(state, state.selected, toggleNote(state.notes[state.selected], action.digit))
          : state;
      }
      return withValue(state, state.selected, action.digit);

    case 'erase':
      if (!isEditable(state, state.selected)) return state;
      // A digit goes first; on an empty cell, Erase clears its notes.
      return state.values[state.selected] !== 0
        ? withValue(state, state.selected, 0)
        : withNotes(state, state.selected, new Array<number>(NOTE_SLOTS).fill(0));

    case 'togglePencil':
      return { ...state, pencil: !state.pencil };

    case 'check':
      return check(state);

    case 'showSolution':
      if (!state.puzzle) return state;
      if (state.solutionError) return { ...state, status: state.solutionError };
      if (!state.solution) return { ...state, status: named(state, 'is still being solved. Try again in a moment.') };
      return {
        ...state,
        values: state.solution.slice(),
        notes: emptyNotes(state.values.length),
        mistakes: new Set(),
        solutionShown: true,
        status: named(state, 'solution shown.'),
      };

    case 'restart':
      if (!state.puzzle) return state;
      return {
        ...state,
        values: state.puzzle.cells.slice(),
        notes: emptyNotes(state.puzzle.cells.length),
        mistakes: new Set(),
        solutionShown: false,
        status: `Game restarted. Empty cells: ${emptyCells(state.puzzle.cells)}`,
      };
  }
}

/** "Check progress", with the desktop game's messages. */
function check(state: GameState): GameState {
  if (!state.puzzle) return state;
  if (state.solutionShown) return { ...state, status: 'The game is solved.' };
  if (state.solutionError) return { ...state, status: state.solutionError };
  if (!state.solution) return { ...state, status: named(state, 'is still being solved. Try again in a moment.') };

  const mistakes = new Set<number>();
  state.values.forEach((v, i) => {
    if (v !== 0 && !isGiven(state, i) && v !== state.solution![i]) {
      mistakes.add(i);
    }
  });
  const toGo = emptyCells(state.values) + mistakes.size;

  let status: string;
  if (toGo === 0) {
    status = 'Congratulations! You have solved the game!';
  } else if (mistakes.size > 0) {
    status = `Mistakes are highlighted. You have ${toGo} to go!`;
  } else {
    status = `No mistakes here. You have ${toGo} to go!`;
  }
  return { ...state, mistakes, status };
}

/**
 * Typing on boards bigger than 9×9 needs two digits for 10 and up. Given what was typed
 * so far and the next digit key, says what to enter now and what to keep waiting for.
 * On a 16×16 board "1" waits for a possible second digit; "2" to "9" enter at once.
 */
export function typeDigit(pending: number | null, key: number, boardSize: number): { enter: number | null; pending: number | null } {
  if (pending !== null) {
    const combined = pending * 10 + key;
    if (combined <= boardSize) return { enter: combined, pending: null };
    // Not a number on this board (e.g. "17" on 16×16): the new digit starts over in the same cell.
    return typeDigit(null, key, boardSize);
  }
  if (key === 0) return { enter: null, pending: null };
  if (key * 10 > boardSize) return { enter: key, pending: null };
  return { enter: null, pending: key };
}
