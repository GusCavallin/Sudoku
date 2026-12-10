import { useCallback, useEffect, useReducer, useRef } from 'react';
import { GameActions } from './components/GameActions';
import { Grid } from './components/Grid';
import { NewPuzzle } from './components/NewPuzzle';
import type { PuzzleRequest } from './components/NewPuzzle';
import { NumberPad } from './components/NumberPad';
import { useEngine } from './engine/useEngine';
import { EngineError } from './engine/types';
import { gameReducer, initialState } from './game/game';

/** Some seeds run out of open cells; a random board just tries another seed, as the desktop game does. */
const RANDOM_ATTEMPTS = 25;

function randomSeed(): number {
  return Math.floor(Math.random() * 2 ** 31);
}

export function App() {
  const { engine, kind, error } = useEngine();
  const [state, dispatch] = useReducer(gameReducer, initialState);
  const generation = useRef(0);

  const generate = useCallback(
    async (request: PuzzleRequest) => {
      if (!engine) return;
      const run = ++generation.current;
      for (let attempt = 1; attempt <= RANDOM_ATTEMPTS; attempt++) {
        const seed = request.seed ?? randomSeed();
        dispatch({ type: 'generating', seed });
        try {
          const puzzle = await engine.generate(seed, request.box, request.difficulty);
          if (run !== generation.current) return; // a newer request replaced this one
          dispatch({ type: 'generated', puzzle });
          // Find the solution in the background, for Check progress and Show solution.
          const solution = await engine.solve(puzzle.cells, puzzle.box);
          dispatch({ type: 'solutionFound', name: puzzle.name, solution });
          return;
        } catch (e) {
          if (request.seed === null && e instanceof EngineError && e.kind === 'NoMoreOpenCellsException') {
            continue;
          }
          const reason = e instanceof EngineError && e.kind === 'NoMoreOpenCellsException'
            ? 'no clue can be added (choose another seed).'
            : (e as Error).message.split('\n')[0];
          dispatch({ type: 'failed', message: `Board generation with seed ${seed} failed: ${reason}` });
          return;
        }
      }
      dispatch({ type: 'failed', message: 'Board generation failed for every seed tried. Please try again.' });
    },
    [engine],
  );

  // A random 9×9 puzzle when the page opens, as the desktop game does at start-up.
  useEffect(() => {
    generate({ seed: null, box: { width: 3, height: 3 }, difficulty: 'MODERATE' });
  }, [generate]);

  return (
    <main className="app">
      <header>
        <h1>Sudoku</h1>
      </header>
      <NewPuzzle busy={state.busy || !engine} onGenerate={generate} />
      <Grid state={state} dispatch={dispatch} />
      <NumberPad state={state} dispatch={dispatch} />
      <GameActions state={state} dispatch={dispatch} />
      <p className="status" role="status" aria-live="polite">
        {error ?? (engine ? state.status : 'Loading the Sudoku engine…')}
      </p>
      <footer>
        Puzzles and solutions by the game's own Java engine
        {kind && <> ({kind === 'wasm' ? 'WebAssembly' : 'JavaScript'})</>}.
      </footer>
    </main>
  );
}
