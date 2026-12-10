import { useCallback, useEffect, useMemo, useReducer, useRef, useState } from 'react';
import { FileActions } from './components/FileActions';
import { GameActions } from './components/GameActions';
import { MyGames } from './components/MyGames';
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
import type { GameState } from './game/game';
import { gameReducer, initialState, noSingleSolution, snapshot } from './game/game';
import type { SavedGame } from './storage/browserStorage';
import { browserStorage, deleteGame, listGames, loadSnapshot, saveGame, saveSnapshot } from './storage/browserStorage';

/** Some seeds run out of open cells; a random board just tries another seed, as the desktop game does. */
const RANDOM_ATTEMPTS = 25;

function randomSeed(): number {
  return Math.floor(Math.random() * 2 ** 31);
}

/** The engine's reason a board cannot be solved, in the game's terms. */
function whyUnsolvable(e: Error): string {
  return e.message.includes('violates the game restrictions')
    ? 'a number appears twice in a row, column or box.'
    : e.message.split('\n')[0];
}

/** The game from last time, if the browser kept one. */
function restoredState(storage: Storage | null): GameState {
  const kept = storage && loadSnapshot(storage);
  return kept ? gameReducer(initialState, { type: 'restored', snapshot: kept }) : initialState;
}

export function App() {
  const { engine, kind, error } = useEngine();
  const storage = useMemo(browserStorage, []);
  const [state, dispatch] = useReducer(gameReducer, storage, restoredState);
  const [games, setGames] = useState(() => (storage ? listGames(storage) : []));
  const [showGames, setShowGames] = useState(false);
  const generation = useRef(0);
  const restored = useRef(state.puzzle !== null);

  /** Finds the solution in the background, for Check progress and Show solution. */
  const solveInBackground = useCallback(
    async (puzzle: Puzzle) => {
      // A board without givens has nothing to solve yet: Set as initial board solves it.
      if (!engine || puzzle.cells.every((c) => c === 0)) return;
      try {
        const solution = await engine.solve(puzzle.cells, puzzle.box);
        if (solution.solved) dispatch({ type: 'solutionFound', name: puzzle.name, solution });
        else dispatch({ type: 'solutionFailed', name: puzzle.name, message: noSingleSolution(puzzle.name) });
      } catch (e) {
        dispatch({ type: 'solutionFailed', name: puzzle.name, message: `'${puzzle.name}' cannot be solved: ${whyUnsolvable(e as Error)}` });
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
          await solveInBackground(puzzle);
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

  const openXml = useCallback(
    async (fileName: string, xml: string, what: string) => {
      try {
        const action = loadFile(fileName, xml);
        generation.current++; // a puzzle still being generated no longer replaces this one
        dispatch(action);
        await solveInBackground(action.puzzle);
      } catch (e) {
        dispatch({ type: 'failed', message: `${what} is not a valid Sudoku board or game: ${(e as Error).message}` });
      }
    },
    [solveInBackground],
  );

  const open = useCallback(
    async (file: File) => openXml(file.name, await file.text(), `The file you selected (${file.name})`),
    [openXml],
  );

  /* -- A puzzle typed in -- */

  const emptyBoard = (box: Puzzle['box']) => {
    const n = box.width * box.height;
    const cells = new Array<number>(n * n).fill(0);
    const name = 'New Empty Board';
    generation.current++; // a puzzle still being generated no longer replaces this one
    dispatch({
      type: 'loaded',
      puzzle: { name, box, cells, emptyCells: cells.length, millis: 0 },
      values: cells,
      notes: Array.from({ length: cells.length }, () => [0, 0, 0]),
      status: `'${name}' has been created.`,
    });
  };

  /**
   * Locks the digits on the board as the puzzle's givens. As in the desktop game, the engine
   * first tries to solve it, and a board that breaks the rules is refused.
   */
  const setInitial = async () => {
    if (!engine || !state.puzzle) return;
    const { puzzle, values } = state;
    dispatch({ type: 'status', status: 'Checking the board…' });
    try {
      const solution = await engine.solve(values, puzzle.box);
      dispatch({ type: 'setInitial', solution: solution.solved ? solution.cells : null });
    } catch (e) {
      dispatch({ type: 'status', status: `'${puzzle.name}' cannot be the initial board: ${whyUnsolvable(e as Error)}` });
    }
  };

  /* -- My games, kept in this browser -- */

  const keepGame = (name: string) => {
    try {
      setGames(saveGame(storage!, name, writeGame(toGameFile(state))));
      dispatch({ type: 'status', status: `'${name}' saved in this browser.` });
      setShowGames(false);
    } catch (e) {
      dispatch({ type: 'status', status: `The game could not be saved in this browser: ${(e as Error).message}` });
    }
  };

  const openKept = (game: SavedGame) => {
    setShowGames(false);
    openXml(`${game.name}.gxml`, game.gxml, `The saved game '${game.name}'`);
  };

  const forgetGame = (name: string) => {
    try {
      setGames(deleteGame(storage!, name));
      dispatch({ type: 'status', status: `'${name}' deleted from this browser.` });
    } catch (e) {
      dispatch({ type: 'status', status: `'${name}' could not be deleted: ${(e as Error).message}` });
    }
  };

  // The game on screen is kept as you play, to bring it back next time.
  useEffect(() => {
    const kept = snapshot(state);
    if (!storage || !kept || state.busy) return;
    const timer = setTimeout(() => {
      try {
        saveSnapshot(storage, kept);
      } catch {
        // Storage full or turned off: the game just will not come back next time.
      }
    }, 300);
    return () => clearTimeout(timer);
  }, [storage, state]);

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

  // When the page opens: the game from last time, or else a random 9×9 puzzle, as the desktop
  // game generates one at start-up.
  useEffect(() => {
    if (!engine) return;
    if (restored.current) {
      solveInBackground(state.puzzle!);
    } else {
      generate({ seed: null, box: { width: 3, height: 3 }, difficulty: 'MODERATE' });
    }
    // Only once the engine is there; later changes to the game do not start this again.
  }, [engine]);

  return (
    <main className="app">
      <header>
        <h1>Sudoku</h1>
      </header>
      <NewPuzzle busy={state.busy || !engine} onGenerate={generate} onEmpty={emptyBoard} />
      <Grid state={state} dispatch={dispatch} />
      <NumberPad state={state} dispatch={dispatch} />
      <GameActions state={state} dispatch={dispatch} onSetInitial={setInitial} />
      <FileActions
        state={state}
        onOpen={open}
        onSaveBoard={() => save('board')}
        onSaveGame={() => save('game')}
        onMyGames={storage ? () => setShowGames(true) : undefined}
      />
      <MyGames
        open={showGames}
        games={games}
        suggestedName={state.puzzle?.name ?? ''}
        canSave={state.puzzle !== null && !state.busy}
        onSave={keepGame}
        onOpen={openKept}
        onDelete={forgetGame}
        onClose={() => setShowGames(false)}
      />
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
