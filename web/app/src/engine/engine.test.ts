/**
 * The engine the app runs must give exactly what the desktop game gives.
 * Loads both TeaVM builds from public/engine (copied by `npm run engine`) directly in Node.
 */
import { fileURLToPath, pathToFileURL } from 'node:url';
import { describe, expect, it } from 'vitest';
import { parsePuzzle, parseSolution } from './types';
import type { EngineExports } from './types';

const engineDir = fileURLToPath(new URL('../../public/engine/', import.meta.url));

async function javascriptBuild(): Promise<EngineExports> {
  return (await import(pathToFileURL(engineDir + 'sudoku.js').href)) as EngineExports;
}

async function webAssemblyBuild(): Promise<EngineExports> {
  const runtime = await import(pathToFileURL(engineDir + 'wasm/wasm-gc-module-runtime.js').href);
  return (await runtime.load(engineDir + 'wasm/sudoku.wasm')).exports as EngineExports;
}

const box = { width: 3, height: 3 };

/** What the desktop game (Java) generates for seed 0, Moderate, row by row. */
const JAVA_SEED_0 = [
  3, 0, 0, 0, 0, 0, 0, 9, 1,
  0, 0, 0, 9, 0, 0, 3, 4, 0,
  0, 5, 0, 0, 0, 6, 0, 0, 0,
  5, 0, 0, 0, 8, 0, 0, 0, 0,
  0, 8, 0, 0, 0, 7, 0, 0, 0,
  0, 0, 0, 0, 0, 0, 0, 1, 2,
  0, 0, 0, 0, 0, 0, 0, 0, 5,
  1, 0, 0, 6, 0, 0, 4, 0, 0,
  9, 6, 7, 0, 1, 0, 0, 0, 0,
];

/** Seed 16, Moderate: ran out of open cells before 8.8.0; now starts again from a complete solution. */
const JAVA_SEED_16 = cellsFromBase36(
  '000800000059007000780390000064050090000000000200080400006700800000500901003001060',
);

/** A 16×16 board (4×4 boxes), seed 0, Moderate, as the desktop game makes it (it also takes the fallback). */
const JAVA_16X16_SEED_0 = cellsFromBase36(
  '0070ea008004c009d420c090000b5800be0803026000700000g00410000000d03g0000407bf20a000006be0930a00000020000000000300e000a00070041bd00800e01000f3g0b0700090000000a6g00f0a30b06900c0058g00000cd0e000000500000640000g0807094g8000c00e0630800000e5000f00c0000a20000760000',
);

/** Row by row, one base-36 digit per cell (as core's baseline-8.7.0.txt). */
function cellsFromBase36(digits: string): number[] {
  return [...digits].map((d) => parseInt(d, 36));
}

describe.each([
  ['JavaScript', javascriptBuild],
  ['WebAssembly', webAssemblyBuild],
])('%s build', (_name, load) => {
  it('generates the same puzzle as the desktop game for seed 0', async () => {
    const engine = await load();
    const puzzle = parsePuzzle(engine.generate(0, 3, 3, 'MODERATE'), box);

    expect(puzzle.name).toBe('Generated Board #0');
    expect(puzzle.cells).toEqual(JAVA_SEED_0);
    expect(puzzle.emptyCells).toBe(59);
  });

  it('solves that puzzle completely', async () => {
    const engine = await load();
    const solution = parseSolution(engine.solve(JAVA_SEED_0.join(','), 3, 3));

    expect(solution.solved).toBe(true);
    expect(solution.cells.every((v) => v >= 1 && v <= 9)).toBe(true);
    JAVA_SEED_0.forEach((given, i) => {
      if (given !== 0) {
        expect(solution.cells[i]).toBe(given);
      }
    });
  });

  it('makes a puzzle for a seed that ran out of open cells before 8.8.0, the same as the desktop game', async () => {
    const engine = await load();
    const puzzle = parsePuzzle(engine.generate(16, 3, 3, 'MODERATE'), box);

    expect(puzzle.cells).toEqual(JAVA_SEED_16);
  });

  it('makes the same 16×16 puzzle as the desktop game', async () => {
    const engine = await load();
    const puzzle = parsePuzzle(engine.generate(0, 4, 4, 'MODERATE'), { width: 4, height: 4 });

    expect(puzzle.cells).toEqual(JAVA_16X16_SEED_0);
  }, 60_000);
});
