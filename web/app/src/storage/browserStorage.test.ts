import { describe, expect, it } from 'vitest';
import type { Snapshot } from '../game/game';
import { deleteGame, listGames, loadSnapshot, renameGame, saveGame, saveSnapshot } from './browserStorage';

/** The part of the browser's Storage these functions use. */
function memoryStorage(): Storage {
  const items = new Map<string, string>();
  return {
    getItem: (key: string) => items.get(key) ?? null,
    setItem: (key: string, value: string) => void items.set(key, value),
    removeItem: (key: string) => void items.delete(key),
    clear: () => items.clear(),
    key: (i: number) => [...items.keys()][i] ?? null,
    get length() {
      return items.size;
    },
  };
}

const snapshot: Snapshot = {
  puzzle: { name: 'Tiny', box: { width: 2, height: 2 }, cells: [1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0], emptyCells: 15, millis: 0 },
  values: [1, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
  notes: Array.from({ length: 16 }, () => [0, 0, 0]),
  backup: null,
  solutionShown: false,
  pencil: true,
};

describe('the game on screen', () => {
  it('comes back as it was saved', () => {
    const storage = memoryStorage();
    const saved = { cells: snapshot.puzzle.cells, values: snapshot.puzzle.cells, notes: snapshot.notes };
    saveSnapshot(storage, { ...snapshot, saved });
    expect(loadSnapshot(storage)).toEqual({ version: 1, ...snapshot, saved });
  });

  it('forgets what was last saved when it is missing or makes no sense', () => {
    const storage = memoryStorage();
    saveSnapshot(storage, snapshot);
    expect(loadSnapshot(storage)!.saved).toBeNull();
    saveSnapshot(storage, { ...snapshot, saved: { cells: [1], values: [], notes: [] } });
    expect(loadSnapshot(storage)!.saved).toBeNull();
  });

  it('is nothing when nothing was saved', () => {
    expect(loadSnapshot(memoryStorage())).toBeNull();
  });

  it.each([
    ['not JSON', 'not json'],
    ['another version', JSON.stringify({ ...snapshot, version: 2 })],
    ['a value too large', JSON.stringify({ version: 1, ...snapshot, values: snapshot.values.map(() => 9) })],
    ['missing notes', JSON.stringify({ version: 1, ...snapshot, notes: [] })],
    ['a box too big', JSON.stringify({ version: 1, ...snapshot, puzzle: { ...snapshot.puzzle, box: { width: 9, height: 9 } } })],
  ])('is ignored when it is %s', (_, stored) => {
    const storage = memoryStorage();
    storage.setItem('sudoku.current', stored);
    expect(loadSnapshot(storage)).toBeNull();
  });
});

describe('my games', () => {
  it('lists saved games, the most recent first', () => {
    const storage = memoryStorage();
    saveGame(storage, 'Morning', '<a/>', new Date('2026-12-01T08:00:00Z'));
    saveGame(storage, 'Evening', '<b/>', new Date('2026-12-01T20:00:00Z'));
    expect(listGames(storage).map((g) => g.name)).toEqual(['Evening', 'Morning']);
  });

  it('replaces a game saved under the same name', () => {
    const storage = memoryStorage();
    saveGame(storage, 'Mine', '<old/>', new Date('2026-12-01T08:00:00Z'));
    saveGame(storage, 'Mine', '<new/>', new Date('2026-12-02T08:00:00Z'));
    expect(listGames(storage)).toEqual([{ name: 'Mine', savedAt: '2026-12-02T08:00:00.000Z', gxml: '<new/>' }]);
  });

  it('deletes a game', () => {
    const storage = memoryStorage();
    saveGame(storage, 'Keep', '<a/>');
    saveGame(storage, 'Drop', '<b/>');
    expect(deleteGame(storage, 'Drop').map((g) => g.name)).toEqual(['Keep']);
    expect(listGames(storage).map((g) => g.name)).toEqual(['Keep']);
  });

  it('renames a game, keeping its place, date and contents', () => {
    const storage = memoryStorage();
    saveGame(storage, 'Older', '<a/>', new Date('2026-12-01T08:00:00Z'));
    saveGame(storage, 'Newer', '<b/>', new Date('2026-12-02T08:00:00Z'));
    renameGame(storage, 'Older', 'Sunday');
    expect(listGames(storage)).toEqual([
      { name: 'Newer', savedAt: '2026-12-02T08:00:00.000Z', gxml: '<b/>' },
      { name: 'Sunday', savedAt: '2026-12-01T08:00:00.000Z', gxml: '<a/>' },
    ]);
  });

  it('does not rename a game to a name another game has', () => {
    const storage = memoryStorage();
    saveGame(storage, 'One', '<a/>');
    saveGame(storage, 'Two', '<b/>');
    expect(renameGame(storage, 'One', 'Two')).toBeNull();
    expect(listGames(storage).map((g) => g.name).sort()).toEqual(['One', 'Two']);
    expect(renameGame(storage, 'One', 'One')?.map((g) => g.name).sort()).toEqual(['One', 'Two']);
  });

  it('skips entries that make no sense', () => {
    const storage = memoryStorage();
    storage.setItem('sudoku.games', JSON.stringify([{ name: 'Good', savedAt: '2026-12-01T08:00:00Z', gxml: '<a/>' }, { name: 3 }, null]));
    expect(listGames(storage).map((g) => g.name)).toEqual(['Good']);
  });
});
