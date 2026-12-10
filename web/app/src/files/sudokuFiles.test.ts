import { readdirSync, readFileSync, statSync } from 'node:fs';
import { join, relative } from 'node:path';
import { fileURLToPath } from 'node:url';
import { describe, expect, it } from 'vitest';
import { boardHashCode, fileKind, FileFormatError, readBoard, readGame, writeBoard, writeGame } from './sudokuFiles';

/** The same files the Java tests read, from the repository (no copies). */
const repo = fileURLToPath(new URL('../../../../', import.meta.url));
const testFile = (path: string) => readFileSync(join(repo, 'swing/src/test/resources/sudoku', path), 'utf8');

function filesUnder(dir: string): string[] {
  const full = join(repo, dir);
  try {
    statSync(full);
  } catch {
    return [];
  }
  return readdirSync(full, { recursive: true, encoding: 'utf8' })
    .filter((f) => /\.g?xml$/.test(f))
    .map((f) => relative(repo, join(full, f)).replaceAll('\\', '/'));
}

/** Every board and game the repository has: the Java test boards and the saved ones in out/. */
const allFiles = ['core/src/test/resources', 'swing/src/test/resources', 'out'].flatMap(filesUnder);

describe('board files', () => {
  it('reads a board', () => {
    const board = readBoard(testFile('boards/145.xml'));
    expect(board.name).toBe('145');
    expect(board.box).toEqual({ width: 3, height: 3 });
    expect(board.cells.filter((c) => c === 0)).toHaveLength(59);
    expect(board.cells[1]).toBe(2); // x = 1, y = 0
    expect(boardHashCode(board)).toBe(44); // the hash the desktop game saved
  });

  it('writes the same bytes as the desktop game', () => {
    const original = testFile('boards/145.xml');
    expect(writeBoard(readBoard(original))).toBe(original);
  });

  it('keeps names with XML characters', () => {
    const board = { ...readBoard(testFile('boards/Sudoku_diabolical-aw.xml')), name: `Tom & Jerry's <board>` };
    const xml = writeBoard(board);
    expect(xml).toContain('<name>Tom &amp; Jerry&apos;s &lt;board&gt;</name>');
    expect(readBoard(xml)).toEqual(board);
  });

  it('writes a board without a name', () => {
    const board = { name: null, box: { width: 2, height: 3 }, cells: new Array<number>(36).fill(0) };
    const xml = writeBoard(board);
    expect(xml).not.toContain('<name>');
    expect(readBoard(xml)).toEqual(board);
  });

  it('reads boards saved before the package rename', () => {
    const xml = testFile('files/legacy-sudokusolver-board.xml');
    expect(xml.startsWith('<sudokusolver.model.Board>')).toBe(true);
    expect(fileKind(xml)).toBe('board');
    expect(readBoard(xml).cells.some((c) => c !== 0)).toBe(true);
  });
});

describe('game files', () => {
  it('reads a game with pencil marks', () => {
    const game = readGame(testFile('files/game-with-auxiliary-cells.gxml'));
    const empty = (cells: number[]) => cells.filter((c) => c === 0).length;
    expect(empty(game.current!.cells)).toBeLessThan(empty(game.initial!.cells));
    expect(game.auxiliaryCells).toHaveLength(9);
    expect(game.auxiliaryCells![0]).toHaveLength(9);
    expect(game.auxiliaryCells![0][0]).toHaveLength(3);
  });

  it('follows reference attributes', () => {
    const xml = testFile('files/game-with-reference.gxml');
    expect(xml).toContain('reference="../../initialBoard/quadrantDimension"');
    const game = readGame(xml);
    expect(game.current!.box).toEqual({ width: 3, height: 3 });
    expect(game.auxiliaryCells).toBeNull();
  });

  it('writes the same bytes as the desktop game', () => {
    const original = testFile('files/game-with-auxiliary-cells.gxml');
    expect(writeGame(readGame(original))).toBe(original);
  });
});

describe('refusing bad files', () => {
  const board145 = () => testFile('boards/145.xml');

  it.each([
    ['a game as a board', () => readBoard(testFile('files/game-with-reference.gxml')), 'Not a Sudoku board'],
    ['a board as a game', () => readGame(board145()), 'Not a Sudoku game'],
    ['a value too large', () => readBoard(board145().replace('<int>2</int>', '<int>10</int>')), 'does not fit'],
    ['a box of zero', () => readBoard(board145().replace('<width>3</width>', '<width>0</width>')), 'at least 1×1'],
    ['a missing column', () => readBoard(board145().replace(/<int-array>[\s\S]*?<\/int-array>\s*/, '')), 'should have 9 columns'],
    ['text that is not XML', () => readBoard('this is not a board'), 'Not a valid XML file'],
    ['a broken tag', () => readBoard('<sudoku.model.Board><board></sudoku.model.Board>'), 'Not a valid XML file'],
    ['a broken reference', () => readGame(testFile('files/game-with-reference.gxml').replace('../../initialBoard', '../../nowhere')), 'Broken reference'],
    ['a DOCTYPE with entities', () => readBoard('<?xml version="1.0"?>\n<!DOCTYPE b [<!ENTITY xxe SYSTEM "file:///etc/passwd">]>\n<sudoku.model.Board><name>&xxe;</name></sudoku.model.Board>'), 'DOCTYPE'],
  ])('refuses %s', (_, read, message) => {
    expect(read).toThrow(FileFormatError);
    expect(read).toThrow(message);
  });
});

describe(`every board and game in the repository (${allFiles.length} files)`, () => {
  it('finds the files', () => {
    expect(allFiles.length).toBeGreaterThan(60);
  });

  // Older files have older layouts (no <hashCode>, or one before <quadrantDimension>, reference
  // shortcuts, the pre-2006 root element), which are rewritten in today's layout, as the desktop
  // game rewrites them. So this checks content; the exact bytes are checked above.
  it.each(allFiles)('%s reads, writes and reads back the same', (path) => {
    const original = readFileSync(join(repo, path), 'utf8');
    if (fileKind(original) === 'game') {
      const game = readGame(original);
      expect(readGame(writeGame(game))).toEqual(game);
    } else {
      const board = readBoard(original);
      expect(readBoard(writeBoard(board))).toEqual(board);
    }
  });
});
