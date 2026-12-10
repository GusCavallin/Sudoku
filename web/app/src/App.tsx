import { useCallback, useEffect, useReducer, useRef } from 'react';
import { FileActions } from './components/FileActions';
import { GameActions } from './components/GameActions';
import { Grid } from './components/Grid';
import { NewPuzzle } from './components/NewPuzzle';
import type { PuzzleRequest } from './components/NewPuzzle';
import { NumberPad } from './components/NumberPad';
import { useEngine } from './engine/useEngine';
import type { Puzzle } from './engine/types';
import { EngineError } from './engine/types';
import { boardFileName, gameFileName, loadFile, toBoardFile, toGameFile } from './files/gameFiles';
import { saveFile } from './files/saveFile';
import { writeBoard, writeGame } from './files/sudokuFiles';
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

  /** Finds the solution in the background, for Check progress and Show solution. */
  const solveInBackground = useCallback(
    async (puzzle: Puzzle, values: number[]) => {
      if (!engine) return;
      // A board typed in without givens is solved from what is on it.
      const cells = puzzle.cells.some((c) => c !== 0) ? puzzle.cells : values;
      try {
        const solution = await engine.solve(cells, puzzle.box);
        if (solution.solved) dispatch({ type: 'solutionFound', name: puzzle.name, solution });
        else dispatch({ type: 'solutionFailed', name: puzzle.name, message: `'${puzzle.name}' has no solution.` });
      } catch (e) {
        const reason = (e as Error).message.includes('violates the game restrictions')
          ? 'a number appears twice in a row, column or box.'
          : (e as Error).message.split('\n')[0];
        dispatch({ type: 'solutionFailed', name: puzzle.name, message: `'${puzzle.name}' cannot be solved: ${reason}` });
      }
    },
    [engine],
  );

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
          await solveInBackground(puzzle, puzzle.cells);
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
    [engine, solveInBackground],
  );

  const open = useCallback(
    async (file: File) => {
      try {
        const action = loadFile(file.name, await file.text());
        generation.current++; // a puzzle still being generated no longer replaces this one
        dispatch(action);
        await solveInBackground(action.puzzle, action.values);
      } catch (e) {
        dispatch({ type: 'failed', message: `The file you selected (${file.name}) is not a valid Sudoku board or game: ${(e as Error).message}` });
      }
    },
    [solveInBackground],
  );

  const save = useCallback(
    async (kind: 'board' | 'game') => {
      const name = state.puzzle?.name;
      const [fileName, xml, description] = kind === 'board'
        ? [boardFileName(state), writeBoard(toBoardFile(state)), 'Sudoku boards']
        : [gameFileName(state), writeGame(toGameFile(state)), 'Sudoku games in progress'];
      try {
        const result = await saveFile(fileName, xml, description);
        if (result.saved === 'picked') dispatch({ type: 'status', status: `'${name}' ${kind} saved.` });
        if (result.saved === 'downloaded') dispatch({ type: 'status', status: `'${name}' ${kind} saved to your downloads as ${result.name}.` });
      } catch (e) {
        dispatch({ type: 'status', status: `The ${kind} could not be saved: ${(e as Error).message}` });
      }
    },
    [state],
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
      <FileActions state={state} onOpen={open} onSaveBoard={() => save('board')} onSaveGame={() => save('game')} />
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
