/**
 * The game's Java engine, running in a Web Worker, behind promises.
 *
 *   const engine = new Engine();
 *   const puzzle = await engine.generate(0, { width: 3, height: 3 }, 'MODERATE');
 *   const solution = await engine.solve(puzzle.cells, puzzle.box);
 */
import type { EngineRequest, EngineResponse } from './engine.worker';
import { parsePuzzle, parseSolution } from './types';
import type { Box, Difficulty, EngineKind, Puzzle, Solution } from './types';

type Pending = { resolve: (json: string) => void; reject: (error: Error) => void };

/** A call that was still running when the engine was stopped (Stop, or the page closing). */
export class EngineStoppedError extends Error {
  constructor() {
    super('The Sudoku engine was stopped.');
    this.name = 'EngineStoppedError';
  }
}

export class Engine {
  /** Which build loaded: 'wasm' or 'js'. Rejects if neither could load. */
  readonly ready: Promise<EngineKind>;

  private readonly worker: Worker;
  private readonly pending = new Map<number, Pending>();
  private nextId = 1;

  constructor() {
    this.worker = new Worker(new URL('./engine.worker.ts', import.meta.url), { type: 'module' });
    let markReady!: (kind: EngineKind) => void;
    let markFailed!: (error: Error) => void;
    this.ready = new Promise((resolve, reject) => {
      markReady = resolve;
      markFailed = reject;
    });

    this.worker.onmessage = (event: MessageEvent<EngineResponse>) => {
      const message = event.data;
      switch (message.type) {
        case 'ready':
          markReady(message.engine);
          break;
        case 'failed':
          markFailed(new Error(`The Sudoku engine could not load: ${message.message}`));
          break;
        case 'result':
          this.settle(message.id, (p) => p.resolve(message.json));
          break;
        case 'crash':
          this.settle(message.id, (p) => p.reject(new Error(message.message)));
          break;
      }
    };
  }

  /** A new puzzle, exactly as the desktop game's "Generate board..." makes it for the same seed. */
  async generate(seed: number, box: Box, difficulty: Difficulty): Promise<Puzzle> {
    const json = await this.call({ op: 'generate', args: [seed, box.width, box.height, difficulty] });
    return parsePuzzle(json, box);
  }

  /** The solution of a board, exactly as the desktop game's "Show solution" finds it. */
  async solve(cells: number[], box: Box): Promise<Solution> {
    const json = await this.call({ op: 'solve', args: [cells.join(','), box.width, box.height] });
    return parseSolution(json);
  }

  terminate(): void {
    this.worker.terminate();
    for (const p of this.pending.values()) {
      p.reject(new EngineStoppedError());
    }
    this.pending.clear();
  }

  private call(request: Omit<EngineRequest, 'id'>): Promise<string> {
    const id = this.nextId++;
    return new Promise((resolve, reject) => {
      this.pending.set(id, { resolve, reject });
      this.worker.postMessage({ ...request, id } as EngineRequest);
    });
  }

  private settle(id: number, action: (p: Pending) => void): void {
    const p = this.pending.get(id);
    if (p) {
      this.pending.delete(id);
      action(p);
    }
  }
}
