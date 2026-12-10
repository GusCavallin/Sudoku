/**
 * What the game's Java engine (core, compiled by TeaVM) works with, in TypeScript terms.
 * Boards travel as cells row by row: index = y * size + x, 0 = empty.
 */

export type Difficulty = 'EASY' | 'MODERATE' | 'DIFFICULT';

/** The size of one box: a 9×9 board has 3×3 boxes. The board is width × height cells on each side. */
export interface Box {
  width: number;
  height: number;
}

export interface Puzzle {
  name: string;
  box: Box;
  cells: number[];
  emptyCells: number;
  /** Time the engine took, in milliseconds. */
  millis: number;
}

export interface Solution {
  solved: boolean;
  /** As the Java solver rates it: "Easy", "Moderate", "Difficult" or "Solution Not Found". */
  complexity: string;
  cells: number[];
  millis: number;
}

/** Which build of the engine is running. */
export type EngineKind = 'wasm' | 'js';

/** A failure reported by the Java engine, e.g. NoMoreOpenCellsException for a seed that cannot be generated. */
export class EngineError extends Error {
  constructor(readonly kind: string, message: string) {
    super(message);
    this.name = 'EngineError';
  }
}

export function boardSize(box: Box): number {
  return box.width * box.height;
}

/** The engine's exported functions, as both builds (WebAssembly and JavaScript) provide them. */
export interface EngineExports {
  generate(seed: number, boxWidth: number, boxHeight: number, difficulty: string): string;
  solve(cells: string, boxWidth: number, boxHeight: number): string;
}

interface RawError {
  error: string;
  message: string;
}

function checkError(raw: object): void {
  if ('error' in raw) {
    const e = raw as RawError;
    throw new EngineError(e.error, e.message);
  }
}

/** Reads the JSON that SudokuWeb.generate() returns. */
export function parsePuzzle(json: string, box: Box): Puzzle {
  const raw = JSON.parse(json) as { name: string; cells: number[]; empty: number; millis: number };
  checkError(raw);
  return { name: raw.name, box, cells: raw.cells, emptyCells: raw.empty, millis: raw.millis };
}

/** Reads the JSON that SudokuWeb.solve() returns. */
export function parseSolution(json: string): Solution {
  const raw = JSON.parse(json) as Solution;
  checkError(raw);
  return { solved: raw.solved, complexity: raw.complexity, cells: raw.cells, millis: raw.millis };
}
