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
  /**
   * The game in progress, kept when Restart or Show solution replaces it, for Resume game
   * (as the desktop game backs it up).
   */
  backup: Progress | null;
  /**
   * The game as it was last generated, opened or saved, to tell whether there are unsaved
   * changes (as the desktop game's 8.6.1 does). Null when unknown: then there are.
   */
  saved: Baseline | null;
  /** True while the engine generates a puzzle. */
  busy: boolean;
  status: string;
}

/** Your entries and pencil marks. */
export interface Progress {
  values: number[];
  notes: number[][];
}

/** The givens, entries and notes: what "unsaved changes" compares. */
export interface Baseline extends Progress {
  cells: number[];
}

/** What the browser keeps of the game on screen, to bring it back next time. */
export interface Snapshot extends Progress {
  puzzle: Puzzle;
  /** Missing in snapshots kept before it was added. */
  saved?: Baseline | null;
  backup: Progress | null;
  solutionShown: boolean;
  pencil: boolean;
}

export type GameAction =
  | { type: 'generating'; seed: number; size: number }
  | { type: 'generated'; puzzle: Puzzle }
  | { type: 'failed'; message: string }
  | { type: 'solutionFound'; name: string; solution: Solution }
  | { type: 'solutionFailed'; name: string; message: string }
  | { type: 'status'; status: string }
  | { type: 'resume' }
  | { type: 'markSaved' }
  | { type: 'setInitial'; solution: number[] | null }
  | { type: 'clearInitial' }
  | { type: 'restored'; snapshot: Snapshot }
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
  backup: null,
  saved: null,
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

function progress(state: GameState): Progress {
  return { values: state.values.slice(), notes: state.notes };
}

/**
 * Resume game is there while Restart or Show solution has replaced a game in progress: the
 * solution is shown, or the initial board is, and the backup has more than the initial board.
 */
export function canResume(state: GameState): boolean {
  const { puzzle, backup } = state;
  if (!puzzle || !backup) return false;
  const backupHasProgress = !sameCells(backup.values, puzzle.cells) || hasNotes(backup.notes);
  return backupHasProgress && (state.solutionShown || initialShown(state));
}

/**
 * The solver works by logic, as a person would, and stops when a puzzle has more than one
 * solution (or needs guessing it does not do).
 */
export function noSingleSolution(name: string): string {
  return `'${name}' has no single solution the solver can find.`;
}

/** The puzzle has givens: an initial board to play, check and restart. */
export function hasGivens(state: GameState): state is GameState & { puzzle: Puzzle } {
  return state.puzzle !== null && state.puzzle.cells.some((c) => c !== 0);
}

/** As the desktop game: there are no givens yet, and the board is neither empty nor full. */
export function canSetInitial(state: GameState): boolean {
  const filled = state.values.filter((v) => v !== 0).length;
  return state.puzzle !== null && !hasGivens(state) && filled > 0 && filled < state.values.length;
}

/** As the desktop game: there are givens, and the board is not full. */
export function canClearInitial(state: GameState): boolean {
  return hasGivens(state) && emptyCells(state.values) > 0;
}

/** Only the puzzle's givens are on screen: no entries, no notes. */
export function initialShown(state: GameState): boolean {
  return state.puzzle !== null && sameCells(state.values, state.puzzle.cells) && !hasNotes(state.notes);
}

function sameCells(a: number[], b: number[]): boolean {
  return a.length === b.length && a.every((v, i) => v === b[i]);
}

function hasNotes(notes: number[][]): boolean {
  return notes.some((cell) => cell.some((n) => n !== 0));
}

/** What the browser keeps of the game on screen. */
export function snapshot(state: GameState): Snapshot | null {
  if (!state.puzzle) return null;
  const { puzzle, values, notes, backup, solutionShown, pencil, saved } = state;
  return { puzzle, values, notes, backup, solutionShown, pencil, saved };
}

function baseline(state: GameState): Baseline {
  return { cells: state.puzzle!.cells.slice(), values: state.values.slice(), notes: state.notes };
}

/**
 * Whether replacing the game would lose something not saved: the game on screen differs from
 * the one last generated, opened or saved (givens, entries and notes), or the game kept for
 * Resume game does (after Restart or Show solution, the screen alone does not tell).
 * When unsure, it says yes.
 */
export function hasUnsavedChanges(state: GameState): boolean {
  if (!state.puzzle) return false;
  const { saved, backup } = state;
  if (!saved) return true;
  const differs = (progress: Progress) => !sameCells(saved.values, progress.values)
    || saved.notes.length !== progress.notes.length || saved.notes.some((cell, i) => !sameCells(cell, progress.notes[i]));
  return !sameCells(saved.cells, state.puzzle.cells) || differs(state) || (backup !== null && differs(backup));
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

/** What to expect while a large board is generated (the engine in a browser, on a typical computer). */
function generationTime(size: number): string {
  if (size >= 25) return ' This takes a minute or two.';
  if (size >= 20) return ' This takes about half a minute.';
  if (size >= 16) return ' This takes a few seconds.';
  return '';
}

export function gameReducer(state: GameState, action: GameAction): GameState {
  switch (action.type) {
    case 'generating':
      return { ...state, busy: true, status: `Generating a ${action.size}×${action.size} board with seed ${action.seed}…${generationTime(action.size)}` };

    case 'generated': {
      const values = action.puzzle.cells.slice();
      return {
        ...initialState,
        puzzle: action.puzzle,
        values,
        notes: emptyNotes(values.length),
        pencil: state.pencil,
        saved: { cells: action.puzzle.cells.slice(), values: values.slice(), notes: emptyNotes(values.length) },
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

    case 'markSaved':
      return state.puzzle ? { ...state, saved: baseline(state) } : state;

    case 'resume':
      if (!canResume(state)) return state;
      return {
        ...state,
        values: state.backup!.values.slice(),
        notes: state.backup!.notes,
        mistakes: new Set(),
        solutionShown: false,
        status: `The game in progress is shown. Empty cells: ${emptyCells(state.backup!.values)}`,
      };

    case 'setInitial':
      if (!canSetInitial(state)) return state;
      return {
        ...state,
        puzzle: { ...state.puzzle!, cells: state.values.slice(), emptyCells: emptyCells(state.values) },
        notes: emptyNotes(state.values.length),
        solution: action.solution,
        solutionError: action.solution ? null : noSingleSolution(state.puzzle!.name),
        mistakes: new Set(),
        backup: null,
        status: `The initial board has been set. Empty cells: ${emptyCells(state.values)}`,
      };

    case 'clearInitial':
      if (!canClearInitial(state)) return state;
      return {
        ...state,
        puzzle: { ...state.puzzle!, cells: new Array<number>(state.values.length).fill(0), emptyCells: state.values.length },
        solution: null,
        solutionError: null,
        mistakes: new Set(),
        backup: null,
        status: 'The initial board has been cleared.',
      };

    case 'restored': {
      const { puzzle, values, notes, backup, solutionShown, pencil, saved } = action.snapshot;
      return {
        ...initialState,
        puzzle,
        values,
        notes,
        backup,
        saved: saved ?? null,
        solutionShown,
        pencil,
        status: `'${puzzle.name}' is back where you left it. Empty cells: ${emptyCells(values)}`,
      };
    }

    case 'solutionFailed':
      return state.puzzle?.name === action.name ? { ...state, solutionError: action.message } : state;

    case 'loaded':
      return {
        ...initialState,
        puzzle: action.puzzle,
        values: action.values.slice(),
        notes: action.notes,
        pencil: state.pencil,
        saved: { cells: action.puzzle.cells.slice(), values: action.values.slice(), notes: action.notes },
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
        const index = state.selected;
        if (state.values[index] === 0) {
          return withNotes(state, index, toggleNote(state.notes[index], action.digit));
        }
        // A number of yours gives way to the note: the number goes, the digit becomes a note
        // (kept if the cell's notes already have it, rather than toggled away).
        const cleared = withValue(state, index, 0);
        const notes = cleared.notes[index];
        return notes.includes(action.digit) ? cleared : withNotes(cleared, index, toggleNote(notes, action.digit));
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
      if (!hasGivens(state)) return state;
      if (state.solutionError) return { ...state, status: state.solutionError };
      if (!state.solution) return { ...state, status: named(state, 'is still being solved. Try again in a moment.') };
      return {
        ...state,
        values: state.solution.slice(),
        notes: emptyNotes(state.values.length),
        backup: state.solutionShown ? state.backup : progress(state),
        mistakes: new Set(),
        solutionShown: true,
        status: named(state, 'solution shown.'),
      };

    case 'restart':
      if (!hasGivens(state)) return state;
      return {
        ...state,
        values: state.puzzle.cells.slice(),
        notes: emptyNotes(state.puzzle.cells.length),
        backup: state.solutionShown || initialShown(state) ? state.backup : progress(state),
        mistakes: new Set(),
        solutionShown: false,
        status: `Game restarted. Empty cells: ${emptyCells(state.puzzle.cells)}`,
      };
  }
}

/** "Check progress", with the desktop game's messages. */
function check(state: GameState): GameState {
  if (!hasGivens(state)) return state;
  if (state.solutionShown) return { ...state, status: 'The game is solved.' };
  if (state.solutionError) return { ...state, status: state.solutionError };
  if (!state.solution) return { ...state, status: named(state, 'is still being solved. Try again in a moment.') };

  const mistakes = new Set<number>();
  let entries = 0;
  state.values.forEach((v, i) => {
    if (v === 0 || isGiven(state, i)) return;
    entries++;
    if (v !== state.solution![i]) mistakes.add(i);
  });
  const toGo = emptyCells(state.values) + mistakes.size;

  let status: string;
  if (toGo === 0) {
    status = 'Congratulations! You have solved the game!';
  } else if (mistakes.size > 0) {
    status = `Mistakes are highlighted. You have ${toGo} to go!`;
  } else if (entries === 0) {
    status = `Nothing to check yet. You have ${toGo} to go!`; // only the givens (and maybe notes)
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
