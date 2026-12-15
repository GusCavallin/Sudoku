/**
 * What the browser keeps between visits, in its local storage:
 * - the game on screen, saved as you play, to bring it back when the page opens again;
 * - "My games": games you saved under a name, kept as .gxml text (the desktop game's format).
 *
 * Every function takes the storage to use, so tests can pass their own. Storage can fail
 * (private browsing, full, turned off): reading then gives nothing, writing throws.
 */
import { boardSize } from '../engine/types';
import type { Snapshot } from '../game/game';
import { NOTE_SLOTS } from '../game/game';

export interface SavedGame {
  name: string;
  /** When it was saved, as an ISO date-time. */
  savedAt: string;
  /** The game as a .gxml file. */
  gxml: string;
}

const CURRENT_KEY = 'sudoku.current';
const GAMES_KEY = 'sudoku.games';

export function browserStorage(): Storage | null {
  try {
    return window.localStorage;
  } catch {
    return null;
  }
}

/* -- The game on screen -- */

export function saveSnapshot(storage: Storage, snapshot: Snapshot) {
  storage.setItem(CURRENT_KEY, JSON.stringify({ version: 1, ...snapshot }));
}

/** The game kept from last time, or null when there is none or it does not make sense. */
export function loadSnapshot(storage: Storage): Snapshot | null {
  try {
    const data = JSON.parse(storage.getItem(CURRENT_KEY) ?? 'null');
    if (data?.version !== 1 || !isSnapshot(data)) return null;
    // What was last saved only decides whether to ask before replacing the game: if it does
    // not make sense, forget it, and the game asks.
    const n = boardSize(data.puzzle.box);
    if (!(cellsOf(n)(data.saved?.cells) && cellsOf(n)(data.saved?.values) && notesOf(n)(data.saved?.notes))) data.saved = null;
    return data;
  } catch {
    return null;
  }
}

function isSnapshot(data: Snapshot): boolean {
  const { puzzle } = data;
  const box = puzzle?.box;
  if (typeof puzzle?.name !== 'string' || !(box?.width >= 1 && box?.width <= 5 && box?.height >= 1 && box?.height <= 5)) {
    return false;
  }
  const n = boardSize(box);
  const cells = cellsOf(n);
  const notes = notesOf(n);
  const backupOk = data.backup === null || (cells(data.backup?.values) && notes(data.backup?.notes));
  return cells(puzzle.cells) && cells(data.values) && notes(data.notes) && backupOk
    && typeof data.solutionShown === 'boolean' && typeof data.pencil === 'boolean';
}

const cellsOf = (n: number) => (values: unknown) => Array.isArray(values) && values.length === n * n
  && values.every((v) => Number.isInteger(v) && v >= 0 && v <= n);

const notesOf = (n: number) => (value: unknown) => Array.isArray(value) && value.length === n * n
  && value.every((cell) => Array.isArray(cell) && cell.length === NOTE_SLOTS && cell.every((v) => Number.isInteger(v) && v >= 0 && v <= n));

/* -- My games -- */

/** Saved games, the most recent first. */
export function listGames(storage: Storage): SavedGame[] {
  try {
    const games = JSON.parse(storage.getItem(GAMES_KEY) ?? '[]');
    if (!Array.isArray(games)) return [];
    return games
      .filter((g): g is SavedGame => typeof g?.name === 'string' && typeof g?.savedAt === 'string' && typeof g?.gxml === 'string')
      .sort((a, b) => b.savedAt.localeCompare(a.savedAt));
  } catch {
    return [];
  }
}

/** Saves a game under a name, replacing any game saved under the same name. */
export function saveGame(storage: Storage, name: string, gxml: string, now = new Date()): SavedGame[] {
  const games = [{ name, savedAt: now.toISOString(), gxml }, ...listGames(storage).filter((g) => g.name !== name)];
  storage.setItem(GAMES_KEY, JSON.stringify(games));
  return games;
}

/**
 * Gives a saved game another name, keeping its place in the list. Returns null, and changes
 * nothing, when another game already has that name.
 */
export function renameGame(storage: Storage, from: string, to: string): SavedGame[] | null {
  const games = listGames(storage);
  if (to !== from && games.some((g) => g.name === to)) return null;
  const renamed = games.map((g) => (g.name === from ? { ...g, name: to } : g));
  storage.setItem(GAMES_KEY, JSON.stringify(renamed));
  return renamed;
}

export function deleteGame(storage: Storage, name: string): SavedGame[] {
  const games = listGames(storage).filter((g) => g.name !== name);
  storage.setItem(GAMES_KEY, JSON.stringify(games));
  return games;
}
