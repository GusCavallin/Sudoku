/**
 * Turns board and game files into what the screen shows, and back, the way the desktop game
 * does: an opened board becomes the puzzle (its digits are the givens); an opened game brings
 * back its initial board, the board in progress and its pencil marks.
 */
import type { Puzzle } from '../engine/types';
import { boardSize } from '../engine/types';
import type { GameAction, GameState } from '../game/game';
import { emptyCells, NOTE_SLOTS } from '../game/game';
import type { BoardFile, GameFile } from './sudokuFiles';
import { BOARD_EXTENSION, fileKind, FileFormatError, GAME_EXTENSION, readBoard, readGame } from './sudokuFiles';

type Loaded = Extract<GameAction, { type: 'loaded' }>;

/** Reads a board or game file (by its content, whatever its extension) into a 'loaded' action. */
export function loadFile(fileName: string, xml: string): Loaded {
  switch (fileKind(xml)) {
    case 'board':
      return fromBoardFile(readBoard(xml), fileName);
    case 'game':
      return fromGameFile(readGame(xml), fileName);
    default:
      throw new FileFormatError('Not a Sudoku board or game file.');
  }
}

export function fromBoardFile(board: BoardFile, fileName: string): Loaded {
  const puzzle = toPuzzle(board, board.name ?? baseName(fileName));
  return {
    type: 'loaded',
    puzzle,
    values: board.cells.slice(),
    notes: notesFrom(null, board.cells.length, boardSize(board.box)),
    status: `'${puzzle.name}' board loaded. Empty cells: ${emptyCells(board.cells)}`,
  };
}

export function fromGameFile(game: GameFile, fileName: string): Loaded {
  const current = game.current ?? game.initial;
  if (!current) throw new FileFormatError('The game has no board.');
  if (game.initial && game.initial.box.width * game.initial.box.height !== boardSize(current.box)) {
    throw new FileFormatError('The initial board and the board in progress have different sizes.');
  }
  const name = current.name ?? game.initial?.name ?? baseName(fileName);
  const n = boardSize(current.box);
  const givens = game.initial?.cells ?? new Array<number>(n * n).fill(0);
  return {
    type: 'loaded',
    puzzle: toPuzzle({ ...current, cells: givens }, name),
    values: current.cells.slice(),
    notes: notesFrom(game.auxiliaryCells, n * n, n),
    status: `'${name}' game loaded. Empty cells: ${emptyCells(current.cells)}`,
  };
}

/** The board on screen, as the desktop game's "Save board" writes it: your entries included. */
export function toBoardFile(state: GameState): BoardFile {
  const puzzle = state.puzzle!;
  return { name: puzzle.name, box: puzzle.box, cells: state.values.slice() };
}

/** The game on screen, as the desktop game's "Save game" writes it. */
export function toGameFile(state: GameState): GameFile {
  const puzzle = state.puzzle!;
  const n = boardSize(puzzle.box);
  const auxiliaryCells = Array.from({ length: n }, (_, x) =>
    Array.from({ length: n }, (_, y) => (state.notes[y * n + x] ?? new Array<number>(NOTE_SLOTS).fill(0)).slice()));
  return {
    // A board you typed in yourself has no givens, and so no initial board.
    initial: puzzle.cells.some((c) => c !== 0) ? { name: puzzle.name, box: puzzle.box, cells: puzzle.cells.slice() } : null,
    current: toBoardFile(state),
    auxiliaryCells,
  };
}

export function boardFileName(state: GameState): string {
  return `${state.puzzle?.name ?? 'Board'}.${BOARD_EXTENSION}`;
}

export function gameFileName(state: GameState): string {
  return `${state.puzzle?.name ?? 'Game'}.${GAME_EXTENSION}`;
}

function toPuzzle(board: BoardFile, name: string): Puzzle {
  return { name, box: board.box, cells: board.cells.slice(), emptyCells: emptyCells(board.cells), millis: 0 };
}

/** Pencil marks from the file's [x][y][slot] into the app's row-by-row cells of NOTE_SLOTS each. */
function notesFrom(auxiliaryCells: number[][][] | null, cells: number, n: number): number[][] {
  return Array.from({ length: cells }, (_, i) => {
    // Slots keep their places: the desktop game shows them as three separate fields.
    const slots = auxiliaryCells?.[i % n]?.[Math.floor(i / n)] ?? [];
    return Array.from({ length: NOTE_SLOTS }, (_, k) => (slots[k] >= 1 && slots[k] <= n ? slots[k] : 0));
  });
}

function baseName(fileName: string): string {
  return fileName.replace(/^.*[\\/]/, '').replace(/\.[^.]*$/, '') || 'Board';
}
