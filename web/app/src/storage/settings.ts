/**
 * The web version of the desktop game's conf/sudoku.config, kept in the browser.
 *
 * Left out, as the browser takes care of them: the font size (the browser zooms), the default
 * folder (its file dialogs remember the last one) and confirm_overwrite (its Save dialog asks).
 */
import type { Box, Difficulty } from '../engine/types';

export interface Settings {
  /** sudoku.quadrant_dimension.width / height */
  box: Box;
  /** sudoku.generator_difficulty_level */
  difficulty: Difficulty;
  /** sudoku.generate_on_start_up: when there is no game from last time. */
  generateOnStartUp: boolean;
  /** sudoku.retry_on_generation_error: a random seed that fails is replaced by another. */
  retryOnGenerationError: boolean;
  /**
   * Check progress highlights the mistakes and counts what is left. When off, it only says
   * there are some. (The web version's own.)
   */
  showMistakes: boolean;
  /** Ask before a change would replace a game with unsaved changes. */
  confirm: {
    /** sudoku.confirm_generate_random, also for Generate, Empty board and opening a game. */
    newGame: boolean;
    /** sudoku.confirm_restart_game */
    restart: boolean;
    /** sudoku.confirm_show_solution */
    showSolution: boolean;
    /** sudoku.confirm_clear_initial_board */
    clearInitialBoard: boolean;
    /**
     * sudoku.confirm_quit, as the browser's "Leave site?" warning. Off by default: the game on
     * screen comes back when the page opens again, so leaving loses nothing.
     */
    leave: boolean;
  };
}

/** The desktop game's defaults (conf/sudoku.config), except for leaving, see above. */
export const DEFAULT_SETTINGS: Settings = {
  box: { width: 3, height: 3 },
  difficulty: 'MODERATE',
  generateOnStartUp: true,
  retryOnGenerationError: true,
  showMistakes: true,
  confirm: { newGame: true, restart: false, showSolution: false, clearInitialBoard: true, leave: false },
};

const KEY = 'sudoku.settings';
const DIFFICULTIES: Difficulty[] = ['EASY', 'MODERATE', 'DIFFICULT'];

/** The saved settings; anything missing or out of range takes its default. */
export function loadSettings(storage: Storage | null): Settings {
  let saved: Partial<Settings> & { confirm?: Partial<Settings['confirm']> } = {};
  try {
    const data = JSON.parse(storage?.getItem(KEY) ?? '{}');
    if (data && typeof data === 'object') saved = data;
  } catch {
    // Unreadable: the defaults.
  }
  const side = (v: unknown, fallback: number) => (Number.isInteger(v) && (v as number) >= 2 && (v as number) <= 5 ? (v as number) : fallback);
  const flag = (v: unknown, fallback: boolean) => (typeof v === 'boolean' ? v : fallback);
  const d = DEFAULT_SETTINGS;
  return {
    box: { width: side(saved.box?.width, d.box.width), height: side(saved.box?.height, d.box.height) },
    difficulty: DIFFICULTIES.includes(saved.difficulty as Difficulty) ? (saved.difficulty as Difficulty) : d.difficulty,
    generateOnStartUp: flag(saved.generateOnStartUp, d.generateOnStartUp),
    retryOnGenerationError: flag(saved.retryOnGenerationError, d.retryOnGenerationError),
    showMistakes: flag(saved.showMistakes, d.showMistakes),
    confirm: {
      newGame: flag(saved.confirm?.newGame, d.confirm.newGame),
      restart: flag(saved.confirm?.restart, d.confirm.restart),
      showSolution: flag(saved.confirm?.showSolution, d.confirm.showSolution),
      clearInitialBoard: flag(saved.confirm?.clearInitialBoard, d.confirm.clearInitialBoard),
      leave: flag(saved.confirm?.leave, d.confirm.leave),
    },
  };
}

export function saveSettings(storage: Storage, settings: Settings) {
  storage.setItem(KEY, JSON.stringify(settings));
}
