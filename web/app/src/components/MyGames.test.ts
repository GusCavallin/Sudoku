import { describe, expect, it } from 'vitest';
import { filterGames } from './MyGames';

const game = (name: string) => ({ name, savedAt: '2026-12-15T12:00:00.000Z', gxml: '' });
const games = [game('Generated Board #16'), game('Sunday 25x25'), game('generated board #2034465357')];

describe('finding a game in My games', () => {
  it('keeps the names with the text, ignoring case, in the same order', () => {
    expect(filterGames(games, 'board').map((g) => g.name)).toEqual(['Generated Board #16', 'generated board #2034465357']);
    expect(filterGames(games, 'SUNDAY').map((g) => g.name)).toEqual(['Sunday 25x25']);
  });

  it('takes each word on its own, in any order', () => {
    expect(filterGames(games, 'sunday 25').map((g) => g.name)).toEqual(['Sunday 25x25']);
    expect(filterGames(games, '#16   generated').map((g) => g.name)).toEqual(['Generated Board #16']);
    expect(filterGames(games, 'sunday board')).toEqual([]);
  });

  it('shows them all for no text, or only spaces', () => {
    expect(filterGames(games, '')).toBe(games);
    expect(filterGames(games, '   ')).toBe(games);
  });

  it('finds nothing when no name has it', () => {
    expect(filterGames(games, '9x9')).toEqual([]);
  });
});
