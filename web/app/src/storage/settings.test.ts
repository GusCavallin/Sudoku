import { describe, expect, it } from 'vitest';
import { DEFAULT_SETTINGS, loadSettings, saveSettings } from './settings';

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

describe('settings', () => {
  it('start as the desktop game\'s conf/sudoku.config', () => {
    expect(loadSettings(memoryStorage())).toEqual(DEFAULT_SETTINGS);
    expect(loadSettings(null)).toEqual(DEFAULT_SETTINGS);
    expect(DEFAULT_SETTINGS.confirm).toEqual({ newGame: true, restart: false, showSolution: false, clearInitialBoard: true, leave: false });
  });

  it('come back as saved', () => {
    const storage = memoryStorage();
    const changed = { ...DEFAULT_SETTINGS, box: { width: 2, height: 3 }, difficulty: 'EASY' as const, confirm: { ...DEFAULT_SETTINGS.confirm, restart: true } };
    saveSettings(storage, changed);
    expect(loadSettings(storage)).toEqual(changed);
  });

  it('take the default for anything missing or out of range', () => {
    const storage = memoryStorage();
    storage.setItem('sudoku.settings', JSON.stringify({ box: { width: 9, height: 2 }, difficulty: 'IMPOSSIBLE', confirm: { leave: true, restart: 'yes' } }));
    const settings = loadSettings(storage);
    expect(settings.box).toEqual({ width: 3, height: 2 });
    expect(settings.difficulty).toBe('MODERATE');
    expect(settings.confirm.leave).toBe(true);
    expect(settings.confirm.restart).toBe(false);
  });

  it('check progress says only whether there are mistakes unless changed', () => {
    const storage = memoryStorage();
    storage.setItem('sudoku.settings', JSON.stringify({ difficulty: 'EASY' }));
    expect(loadSettings(storage).checkProgress).toBe('whether');
    for (const choice of ['mistakes', 'whether', 'off'] as const) {
      saveSettings(storage, { ...DEFAULT_SETTINGS, checkProgress: choice });
      expect(loadSettings(storage).checkProgress).toBe(choice);
    }
    storage.setItem('sudoku.settings', JSON.stringify({ checkProgress: 'loads' }));
    expect(loadSettings(storage).checkProgress).toBe('whether');
  });

  it('check progress keeps the choice of the 8.10.0 checkbox', () => {
    const storage = memoryStorage();
    storage.setItem('sudoku.settings', JSON.stringify({ showMistakes: true }));
    expect(loadSettings(storage).checkProgress).toBe('mistakes');
    storage.setItem('sudoku.settings', JSON.stringify({ showMistakes: false }));
    expect(loadSettings(storage).checkProgress).toBe('whether');
  });

  it('take the defaults when unreadable', () => {
    const storage = memoryStorage();
    storage.setItem('sudoku.settings', 'not json');
    expect(loadSettings(storage)).toEqual(DEFAULT_SETTINGS);
  });
});
