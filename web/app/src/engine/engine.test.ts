/**
 * The engine the app runs must give exactly what the desktop game gives.
 * Loads both TeaVM builds from public/engine (copied by `npm run engine`) directly in Node.
 */
import { fileURLToPath, pathToFileURL } from 'node:url';
import { describe, expect, it } from 'vitest';
import { EngineError, parsePuzzle, parseSolution } from './types';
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

  it('reports a seed that cannot be generated, as the desktop game does', async () => {
    const engine = await load();

    expect(() => parsePuzzle(engine.generate(16, 3, 3, 'MODERATE'), box)).toThrowError(EngineError);
    try {
      parsePuzzle(engine.generate(16, 3, 3, 'MODERATE'), box);
    } catch (e) {
      expect((e as EngineError).kind).toBe('NoMoreOpenCellsException');
    }
  });
});
