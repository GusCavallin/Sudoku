import { useCallback, useEffect, useMemo, useReducer, useRef, useState } from 'react';
import { AboutDialog } from './components/AboutDialog';
import type { Question } from './components/ConfirmDialog';
import { ConfirmDialog } from './components/ConfirmDialog';
import { Confetti } from './components/Confetti';
import { GameActions, gameMenuItems } from './components/GameActions';
import { Menu } from './components/Menu';
import { SettingsDialog } from './components/SettingsDialog';
import { SolvedDialog } from './components/SolvedDialog';
import { OpenMyGames, SaveMyGame } from './components/MyGames';
import { Grid } from './components/Grid';
import { NewPuzzleDialog } from './components/NewPuzzle';
import type { PuzzleRequest } from './components/NewPuzzle';
import { NumberPad } from './components/NumberPad';
import { EngineStoppedError } from './engine/engine';
import { useEngine } from './engine/useEngine';
import type { Puzzle } from './engine/types';
import { EngineError } from './engine/types';
import { boardFileName, gameFileName, loadFile, toBoardFile, toGameFile } from './files/gameFiles';
import { saveFile } from './files/saveFile';
import { writeBoard, writeGame } from './files/sudokuFiles';
import type { GameAction, GameState } from './game/game';
import { gameReducer, hasUnsavedChanges, initialState, noSingleSolution, snapshot, solvedByYou } from './game/game';
import type { SavedGame } from './storage/browserStorage';
import { browserStorage, deleteGame, listGames, loadSnapshot, renameGame, saveGame, saveSnapshot } from './storage/browserStorage';
import { registerServiceWorker } from './pwa/serviceWorker';
import type { Settings } from './storage/settings';
import { loadSettings, saveSettings } from './storage/settings';

const DIFFICULTY_NAMES = { EASY: 'Easy', MODERATE: 'Moderate', DIFFICULT: 'Difficult' } as const;

/**
 * A random board that fails tries another seed, as the desktop game does. Since 8.8.0 the
 * generator no longer runs out of open cells, so this is only a safety net.
 */
const RANDOM_ATTEMPTS = 10;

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
  const { engine, kind, error, restart: restartEngine } = useEngine();
  const [generating, setGenerating] = useState(false);
  const storage = useMemo(browserStorage, []);
  const [state, dispatch] = useReducer(gameReducer, storage, restoredState);
  const [games, setGames] = useState(() => (storage ? listGames(storage) : []));
  const [showOpen, setShowOpen] = useState(false);
  const [showSave, setShowSave] = useState(false);
  const [settings, setSettings] = useState(() => loadSettings(storage));
  const [showSettings, setShowSettings] = useState(false);
  const [showAbout, setShowAbout] = useState(false);
  const [showNewPuzzle, setShowNewPuzzle] = useState(false);
  // The size and difficulty last chosen in New puzzle…, for New random puzzle and Empty board.
  const [choice, setChoice] = useState(() => ({ box: settings.box, difficulty: settings.difficulty }));
  // A new default size or difficulty in Settings becomes the choice.
  useEffect(
    () => setChoice({ box: settings.box, difficulty: settings.difficulty }),
    [settings.box.width, settings.box.height, settings.difficulty],
  );
  // The last celebration whose dialog was closed.
  const [congratulated, setCongratulated] = useState(0);
  const congratulating = state.celebrations > congratulated;
  // Another puzzle starts the count over.
  useEffect(() => {
    if (state.celebrations === 0) setCongratulated(0);
  }, [state.celebrations]);
  const [question, setQuestion] = useState<Question | null>(null);
  const fileInput = useRef<HTMLInputElement>(null);
  const generation = useRef(0);
  const restored = useRef(state.puzzle !== null);
  const [applyUpdate, setApplyUpdate] = useState<(() => void) | null>(null);

  useEffect(() => registerServiceWorker((apply) => setApplyUpdate(() => apply)), []);

  /** Keep the game right now (not 300 ms later), then switch to the new version. */
  const reloadForUpdate = () => {
    const kept = snapshot(state);
    try {
      if (storage && kept) saveSnapshot(storage, kept);
    } catch {
      // Not kept: the reload still brings the new version.
    }
    applyUpdate?.();
  };

  const changeSettings = (changed: Settings) => {
    setSettings(changed);
    try {
      if (storage) saveSettings(storage, changed);
    } catch {
      // Not kept: they still apply until the page closes.
    }
  };

  /**
   * As the desktop game: when the setting is on and the game has unsaved changes, asks
   * "Are you sure you want to <action> (and ignore current changes)?". True to go ahead.
   */
  const confirmed = (ask: boolean, action: string): Promise<boolean> => {
    if (!ask || !hasUnsavedChanges(state)) return Promise.resolve(true);
    return new Promise((resolve) => {
      let answered = false;
      setQuestion({
        action,
        answer: (yes) => {
          if (answered) return;
          answered = true;
          setQuestion(null);
          resolve(yes);
        },
      });
    });
  };

  /** Game actions that can lose changes ask first, as their settings say. */
  const run = async (action: GameAction) => {
    const asks: Partial<Record<GameAction['type'], [boolean, string]>> = {
      restart: [settings.confirm.restart, 'restart the game'],
      showSolution: [settings.confirm.showSolution, 'see the solution'],
      clearInitial: [settings.confirm.clearInitialBoard, 'clear the initial board'],
    };
    const ask = asks[action.type];
    if (action.type === 'check') action = { ...action, showMistakes: settings.checkProgress === 'mistakes' };
    if (!ask || (await confirmed(...ask))) dispatch(action);
  };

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
        if (e instanceof EngineStoppedError) return; // Stop: the fresh engine looks for it again
        dispatch({ type: 'solutionFailed', name: puzzle.name, message: `'${puzzle.name}' cannot be solved: ${whyUnsolvable(e as Error)}` });
      }
    },
    [engine],
  );

  const generate = useCallback(
    async (request: PuzzleRequest, retry: boolean) => {
      if (!engine) return;
      const run = ++generation.current;
      const size = request.box.width * request.box.height;
      setGenerating(true);
      try {
        for (let attempt = 1; attempt <= RANDOM_ATTEMPTS; attempt++) {
          const seed = request.seed ?? randomSeed();
          dispatch({ type: 'generating', seed, size });
          try {
            const puzzle = await engine.generate(seed, request.box, request.difficulty);
            if (run !== generation.current) return; // a newer request replaced this one
            setGenerating(false);
            dispatch({ type: 'generated', puzzle });
            await solveInBackground(puzzle);
            return;
          } catch (e) {
            if (run !== generation.current) return; // stopped, or replaced by a newer request
            if (request.seed === null && retry && e instanceof EngineError) {
              continue;
            }
            const reason = e instanceof EngineError && e.kind === 'NoMoreOpenCellsException'
              ? 'no clue can be added (choose another seed).'
              : (e as Error).message.split('\n')[0];
            dispatch({ type: 'failed', message: `Board generation with seed ${seed} failed: ${reason}` });
            return;
          }
        }
        dispatch({ type: 'failed', message: `Board generation failed for ${RANDOM_ATTEMPTS} seeds in a row. Please try again.` });
      } finally {
        if (run === generation.current) setGenerating(false);
      }
    },
    [engine, solveInBackground],
  );

  const openXml = useCallback(
    async (fileName: string, xml: string, what: string, keptAs?: string) => {
      try {
        const action = { ...loadFile(fileName, xml), keptAs };
        generation.current++; // a puzzle still being generated no longer replaces this one
        dispatch(action);
        await solveInBackground(action.puzzle);
      } catch (e) {
        dispatch({ type: 'failed', message: `${what} is not a valid Sudoku board or game: ${(e as Error).message}` });
      }
    },
    [solveInBackground],
  );

  const open = async (file: File) => openXml(file.name, await file.text(), `The file you selected (${file.name})`);

  /** Stop: ends the engine's work (a fresh engine loads) and keeps the game on screen as it was. */
  const stopGenerating = () => {
    generation.current++;
    setGenerating(false);
    restartEngine();
    dispatch({ type: 'failed', message: 'Generation stopped. The game on screen is as it was.' });
  };

  /* -- Starting another game asks first when the game on screen has unsaved changes -- */

  const newGame = async (request: PuzzleRequest) => {
    setChoice({ box: request.box, difficulty: request.difficulty });
    const action = request.seed === null ? 'generate a random board' : 'generate a board';
    // A puzzle you solved is done with: the next one does not ask about it.
    if (solved || (await confirmed(settings.confirm.newGame, action))) generate(request, settings.retryOnGenerationError);
  };

  const chooseFile = async () => {
    if (await confirmed(settings.confirm.newGame, 'open another game')) fileInput.current?.click();
  };

  /* -- A puzzle typed in -- */

  const emptyBoard = async (box: Puzzle['box']) => {
    setChoice((c) => ({ ...c, box }));
    if (!(await confirmed(settings.confirm.newGame, 'create a new board'))) return;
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
      dispatch({ type: 'markSaved' });
      dispatch({ type: 'keptAs', name });
      dispatch({ type: 'status', status: `'${name}' saved in this browser.` });
      setShowSave(false);
    } catch (e) {
      dispatch({ type: 'status', status: `The game could not be saved in this browser: ${(e as Error).message}` });
    }
  };

  const openKept = async (game: SavedGame) => {
    setShowOpen(false);
    if (!(await confirmed(settings.confirm.newGame, 'open another game'))) return;
    openXml(`${game.name}.gxml`, game.gxml, `The saved game '${game.name}'`, game.name);
  };

  /** Renames a kept game; false (nothing changed) when another game has that name. */
  const renameKept = (from: string, to: string): boolean => {
    try {
      const renamed = renameGame(storage!, from, to);
      if (!renamed) return false;
      setGames(renamed);
      if (state.keptAs === from) dispatch({ type: 'keptAs', name: to });
      dispatch({ type: 'status', status: `'${from}' renamed to '${to}'.` });
      return true;
    } catch (e) {
      dispatch({ type: 'status', status: `'${from}' could not be renamed: ${(e as Error).message}` });
      return true;
    }
  };

  const forgetGame = (name: string) => {
    try {
      setGames(deleteGame(storage!, name));
      if (state.keptAs === name) dispatch({ type: 'keptAs', name: null });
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
        if (result.saved !== 'cancelled') dispatch({ type: 'markSaved' });
        if (result.saved === 'picked') dispatch({ type: 'status', status: `'${name}' ${kind} saved.` });
        if (result.saved === 'downloaded') dispatch({ type: 'status', status: `'${name}' ${kind} saved to your downloads as ${result.name}.` });
      } catch (e) {
        dispatch({ type: 'status', status: `The ${kind} could not be saved: ${(e as Error).message}` });
      }
    },
    [state],
  );

  // Leaving the page with unsaved changes: the browser's own "Leave site?" warning, when the
  // setting asks for it (the desktop game's confirm_quit).
  useEffect(() => {
    if (!settings.confirm.leave || !hasUnsavedChanges(state)) return;
    const warn = (event: BeforeUnloadEvent) => event.preventDefault();
    window.addEventListener('beforeunload', warn);
    return () => window.removeEventListener('beforeunload', warn);
  }, [settings.confirm.leave, state]);

  // When the page opens: the game from last time, or else a random puzzle, as the desktop game
  // generates one at start-up (when the settings say so). A fresh engine after Stop only
  // finishes looking for the solution, if Stop cut that short.
  const started = useRef(false);
  useEffect(() => {
    if (!engine) return;
    if (started.current) {
      if (state.puzzle && !state.solution && !state.solutionError) solveInBackground(state.puzzle);
      return;
    }
    started.current = true;
    if (restored.current) {
      solveInBackground(state.puzzle!);
    } else if (settings.generateOnStartUp) {
      generate({ seed: null, box: settings.box, difficulty: settings.difficulty }, settings.retryOnGenerationError);
    }
    // Only once the engine is there; later changes to the game do not start this again.
  }, [engine]);

  const solved = solvedByYou(state);
  const canSave = state.puzzle !== null && !state.busy;
  const playing = games.some((g) => g.name === state.keptAs) ? state.keptAs : null;

  // Ctrl+S (Cmd+S on a Mac): Save game, instead of the browser saving the web page.
  useEffect(() => {
    if (!storage) return;
    const listener = (event: KeyboardEvent) => {
      if (!(event.ctrlKey || event.metaKey) || event.shiftKey || event.altKey || event.key.toLowerCase() !== 's') return;
      event.preventDefault();
      if (canSave && !document.querySelector('dialog[open]')) setShowSave(true);
    };
    window.addEventListener('keydown', listener);
    return () => window.removeEventListener('keydown', listener);
  }, [storage, canSave]);

  const canGenerate = !state.busy && engine !== null;
  const choiceSize = choice.box.width * choice.box.height;
  const engineName = kind && (kind === 'wasm' ? 'WebAssembly' : 'JavaScript');

  return (
    <main className="app">
      <header>
        <h1>Sudoku</h1>
        <nav className="menu-bar" aria-label="Menu">
          <Menu
            label="Puzzle"
            items={[
              { label: 'New random puzzle', title: `A random ${choiceSize}×${choiceSize} ${DIFFICULTY_NAMES[choice.difficulty]} puzzle (New puzzle… changes the size and difficulty)`, onSelect: () => newGame({ seed: null, ...choice }), disabled: !canGenerate },
              { label: 'New puzzle…', title: 'Choose the size, the difficulty and a seed', onSelect: () => setShowNewPuzzle(true), disabled: !canGenerate },
              { label: 'Empty board', title: `An empty ${choiceSize}×${choiceSize} board, to type in a puzzle from elsewhere`, onSelect: () => emptyBoard(choice.box), disabled: state.busy },
              ...(storage ? [
                { label: 'Open game…', title: 'Open, rename or delete a game kept in this browser', onSelect: () => setShowOpen(true), disabled: state.busy, separatorBefore: true },
                { label: 'Save game…', title: 'Keep the game on screen in this browser (Ctrl+S)', onSelect: () => setShowSave(true), disabled: !canSave },
              ] : []),
              { label: 'Open from a file…', title: 'Open a board (.xml) or game (.gxml), also from the desktop game', onSelect: chooseFile, disabled: state.busy, separatorBefore: true },
              { label: 'Save board to a file', title: 'Save the board on screen as a .xml file', onSelect: () => save('board'), disabled: !canSave },
              { label: 'Save game to a file', title: 'Save the game with its entries and notes as a .gxml file', onSelect: () => save('game'), disabled: !canSave },
            ]}
          />
          <Menu label="Play" items={gameMenuItems(state, run, setInitial, settings.checkProgress !== 'off')} />
          <button type="button" className="menu-button" onClick={() => setShowSettings(true)}>Settings</button>
          <button type="button" className="menu-button" onClick={() => setShowAbout(true)}>About</button>
        </nav>
      </header>
      <Grid state={state} dispatch={dispatch} />
      <div className="status-line">
        <p className="status" role="status" aria-live="polite">
          {error ?? (engine || generating ? state.status : 'Loading the Sudoku engine…')}
        </p>
        {generating && (
          <button type="button" className="secondary" onClick={stopGenerating} title="Stop generating; the game on screen stays as it is">
            Stop
          </button>
        )}
      </div>
      <NumberPad
        state={state}
        dispatch={dispatch}
        instead={solved && (
          <div className="solved" role="group" aria-label="Play again">
            <button type="button" onClick={() => newGame({ seed: null, ...choice })} disabled={!canGenerate} title={`A random ${choiceSize}×${choiceSize} ${DIFFICULTY_NAMES[choice.difficulty]} puzzle`}>
              New random puzzle
            </button>
            <button type="button" className="secondary" onClick={() => setShowNewPuzzle(true)} disabled={!canGenerate} title="Choose the size, the difficulty and a seed">
              New puzzle…
            </button>
          </div>
        )}
      />
      <GameActions state={state} run={run} onSetInitial={setInitial} checking={settings.checkProgress !== 'off'} />
      {applyUpdate && (
        <p className="update" role="status">
          A new version is ready.
          <button type="button" onClick={reloadForUpdate} title="Switch to the new version now; your game is kept">Reload</button>
        </p>
      )}

      <input
        ref={fileInput}
        type="file"
        accept=".xml,.gxml,application/xml,text/xml"
        hidden
        onChange={(event) => {
          const file = event.target.files?.[0];
          event.target.value = ''; // so the same file can be opened again
          if (file) open(file);
        }}
      />
      <SaveMyGame
        open={showSave}
        games={games}
        playing={playing}
        puzzleName={state.puzzle?.name ?? ''}
        onSave={keepGame}
        onClose={() => setShowSave(false)}
      />
      <OpenMyGames
        open={showOpen}
        games={games}
        playing={playing}
        onOpen={openKept}
        onRename={renameKept}
        onDelete={forgetGame}
        onClose={() => setShowOpen(false)}
      />
      <SolvedDialog
        open={congratulating}
        name={state.puzzle?.name ?? ''}
        canGenerate={canGenerate}
        onRandom={() => {
          setCongratulated(state.celebrations);
          newGame({ seed: null, ...choice });
        }}
        onNewPuzzle={() => {
          setCongratulated(state.celebrations);
          setShowNewPuzzle(true);
        }}
        onClose={() => setCongratulated(state.celebrations)}
      />
      <NewPuzzleDialog
        key={JSON.stringify(choice)}
        open={showNewPuzzle}
        onClose={() => setShowNewPuzzle(false)}
        busy={!canGenerate}
        defaults={choice}
        onGenerate={newGame}
        onEmpty={emptyBoard}
      />
      <SettingsDialog open={showSettings} settings={settings} onChange={changeSettings} onClose={() => setShowSettings(false)} />
      <AboutDialog open={showAbout} engine={engineName} onClose={() => setShowAbout(false)} />
      <ConfirmDialog question={question} />
      {/* After the dialogs, so it opens after the congratulations and falls in front of them. */}
      <Confetti fire={state.celebrations} />
    </main>
  );
}
