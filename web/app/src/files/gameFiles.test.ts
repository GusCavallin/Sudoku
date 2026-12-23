import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { describe, expect, it } from 'vitest';
import type { GameAction } from '../game/game';
import { gameReducer, initialState, isGiven } from '../game/game';
import { boardFileName, gameFileName, loadFile, toBoardFile, toGameFile } from './gameFiles';
import { FileFormatError, writeBoard, writeGame } from './sudokuFiles';

const repo = fileURLToPath(new URL('../../../../', import.meta.url));
const testFile = (path: string) => readFileSync(join(repo, 'swing/src/test/resources/sudoku', path), 'utf8');
const open = (name: string, xml: string) => gameReducer(initialState, loadFile(name, xml));

describe('opening files', () => {
  it('opens a board as the puzzle, its digits the givens', () => {
    const state = open('145.xml', testFile('boards/145.xml'));
    expect(state.puzzle!.name).toBe('145');
    expect(state.status).toBe("'145' board loaded. Empty cells: 59");
    expect(isGiven(state, 1)).toBe(true);
    expect(state.values).toEqual(state.puzzle!.cells);
  });

  it('opens a game with its entries and pencil marks', () => {
    const state = open('game.gxml', testFile('files/game-with-auxiliary-cells.gxml'));
    const entries = state.values.filter((v, i) => v !== 0 && !isGiven(state, i));
    expect(entries.length).toBeGreaterThan(0);
    expect(state.status).toMatch(/^'.+' game loaded\. Empty cells: \d+$/);
    expect(state.notes).toHaveLength(81);
    expect(state.notes.every((cell) => cell.length === 3)).toBe(true);
  });

  it('names a board without a name after its file', () => {
    const xml = testFile('boards/145.xml').replace('<name>145</name>\n  ', '');
    expect(open('My puzzle.xml', xml).puzzle!.name).toBe('My puzzle');
  });

  it('leaves it to the solution to say whether a full board is solved', () => {
    const state = open('solved.xml', readFileSync(join(repo, 'core/src/test/resources/sudoku/boards/Sudoku_1_Solved.xml'), 'utf8'));
    expect(state.values).not.toContain(0);
    expect(state.solutionShown).toBe(false);
  });

  it('refuses a file that is neither', () => {
    expect(() => loadFile('notes.xml', '<shopping><item>milk</item></shopping>')).toThrow(FileFormatError);
  });
});

describe('saving files', () => {
  it('saves a game exactly as the desktop game saved it', () => {
    const original = testFile('files/game-with-auxiliary-cells.gxml');
    expect(writeGame(toGameFile(open('game.gxml', original)))).toBe(original);
  });

  it('saves a board exactly as the desktop game saved it', () => {
    const original = testFile('boards/145.xml');
    expect(writeBoard(toBoardFile(open('145.xml', original)))).toBe(original);
  });

  it('saves your entries and notes, and opens them again', () => {
    const play = (...actions: GameAction[]) => actions.reduce(gameReducer, open('145.xml', testFile('boards/145.xml')));
    const state = play(
      { type: 'select', index: 0 }, { type: 'input', digit: 5 },
      { type: 'select', index: 2 }, { type: 'togglePencil' }, { type: 'input', digit: 4 }, { type: 'input', digit: 7 },
    );
    const reopened = open(gameFileName(state), writeGame(toGameFile(state)));
    expect(reopened.values).toEqual(state.values);
    expect(reopened.notes).toEqual(state.notes);
    expect(reopened.puzzle!.cells).toEqual(state.puzzle!.cells);
    expect(isGiven(reopened, 0)).toBe(false);
    expect(gameFileName(state)).toBe('145.gxml');
    expect(boardFileName(state)).toBe('145.xml');
  });
});
