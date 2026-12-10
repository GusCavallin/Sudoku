/**
 * Reads and writes the desktop game's board (.xml) and game (.gxml) files, a TypeScript port
 * of sudoku.io.SudokuXmlFormat. Files move both ways: what the desktop game saves opens here,
 * and what this saves is byte for byte what the desktop game would save.
 *
 * The format is the one XStream 1.1.2 wrote:
 *   <sudoku.model.Board>
 *     <board>                    one <int-array> per column (x), one <int> per row (y), 0 = empty
 *     <quadrantDimension>        <width> and <height> of a box
 *     <name>                     optional
 *     <hashCode>                 optional; recalculated on read
 * A game (<sudoku.ui.Game>) holds <initialBoard> and <currentBoard> (each a board with
 * class="sudoku.model.Board") and optional <auxiliaryCells>: pencil marks, one
 * <int-array-array> per column, one <int-array> per row, one <int> per note slot.
 * Any element may instead carry reference="../path" to an earlier element with the same content.
 *
 * Here, cells are row by row (index = y * size + x), as in the rest of the app.
 */
import type { Box } from '../engine/types';
import { boardSize } from '../engine/types';
import { parseXml, XmlError, type XmlElement } from './xml';

export interface BoardFile {
  name: string | null;
  box: Box;
  /** Row by row, 0 = empty. */
  cells: number[];
}

export interface GameFile {
  initial: BoardFile | null;
  current: BoardFile | null;
  /** Pencil marks as the file keeps them: [x][y][slot]. */
  auxiliaryCells: number[][][] | null;
}

export class FileFormatError extends Error {}

export const BOARD_EXTENSION = 'xml';
export const GAME_EXTENSION = 'gxml';

const BOARD_ROOT = 'sudoku.model.Board';
const LEGACY_BOARD_ROOT = 'sudokusolver.model.Board';
const GAME_ROOT = 'sudoku.ui.Game';

/** What a file holds, by its root element. */
export function fileKind(xml: string): 'board' | 'game' | null {
  const root = parse(xml);
  if (root.tag === BOARD_ROOT || root.tag === LEGACY_BOARD_ROOT) return 'board';
  return root.tag === GAME_ROOT ? 'game' : null;
}

/* -- Reading -- */

export function readBoard(xml: string): BoardFile {
  const root = parse(xml);
  if (root.tag !== BOARD_ROOT && root.tag !== LEGACY_BOARD_ROOT) {
    throw new FileFormatError(`Not a Sudoku board: root element is <${root.tag}>`);
  }
  return readBoardElement(root);
}

export function readGame(xml: string): GameFile {
  const root = parse(xml);
  if (root.tag !== GAME_ROOT) {
    throw new FileFormatError(`Not a Sudoku game: root element is <${root.tag}>`);
  }
  const initial = child(root, 'initialBoard');
  const current = child(root, 'currentBoard');
  const auxiliary = child(root, 'auxiliaryCells');
  return {
    initial: initial ? readBoardElement(initial) : null,
    current: current ? readBoardElement(current) : null,
    auxiliaryCells: auxiliary ? readAuxiliaryCells(auxiliary) : null,
  };
}

function readBoardElement(element: XmlElement): BoardFile {
  element = resolve(element);
  const dimension = required(element, 'quadrantDimension');
  const box = readBox(dimension);
  const nameElement = child(element, 'name');
  const name = nameElement ? nameElement.text : null;
  const n = boardSize(box);

  const columns = children(required(element, 'board'), 'int-array');
  if (columns.length !== n) {
    throw new FileFormatError(`Board '${name}' should have ${n} columns but has ${columns.length}`);
  }
  const cells = new Array<number>(n * n).fill(0);
  columns.forEach((column, x) => {
    const values = children(resolve(column), 'int');
    if (values.length !== n) {
      throw new FileFormatError(`Board '${name}' column ${x} should have ${n} cells but has ${values.length}`);
    }
    values.forEach((cell, y) => {
      const value = parseInt(cell);
      if (value < 0 || value > n) {
        throw new FileFormatError(`Board '${name}': ${value} does not fit in cell (${x}, ${y}) of a ${n}×${n} board`);
      }
      cells[y * n + x] = value;
    });
  });
  return { name, box, cells };
}

function readBox(element: XmlElement): Box {
  element = resolve(element);
  const width = parseInt(required(element, 'width'));
  const height = parseInt(required(element, 'height'));
  if (width < 1 || height < 1) {
    throw new FileFormatError(`A box must be at least 1×1 cells, not ${width}×${height}.`);
  }
  return { width, height };
}

function readAuxiliaryCells(element: XmlElement): number[][][] {
  return children(resolve(element), 'int-array-array').map((column) =>
    children(resolve(column), 'int-array').map((cell) => children(resolve(cell), 'int').map(parseInt)));
}

/* -- Writing -- */

export function writeBoard(board: BoardFile): string {
  const out = new XmlWriter();
  out.start(BOARD_ROOT);
  writeBoardContent(out, board);
  out.end(BOARD_ROOT);
  return out.toString();
}

export function writeGame(game: GameFile): string {
  const out = new XmlWriter();
  out.start(GAME_ROOT);
  for (const [tag, board] of [['initialBoard', game.initial], ['currentBoard', game.current]] as const) {
    if (board) {
      out.start(tag, `class="${BOARD_ROOT}"`);
      writeBoardContent(out, board);
      out.end(tag);
    }
  }
  if (game.auxiliaryCells) {
    out.start('auxiliaryCells');
    for (const column of game.auxiliaryCells) {
      out.start('int-array-array');
      for (const cell of column) {
        out.start('int-array');
        for (const value of cell) out.text('int', String(value));
        out.end('int-array');
      }
      out.end('int-array-array');
    }
    out.end('auxiliaryCells');
  }
  out.end(GAME_ROOT);
  return out.toString();
}

function writeBoardContent(out: XmlWriter, board: BoardFile) {
  const n = boardSize(board.box);
  out.start('board');
  for (let x = 0; x < n; x++) {
    out.start('int-array');
    for (let y = 0; y < n; y++) out.text('int', String(board.cells[y * n + x]));
    out.end('int-array');
  }
  out.end('board');
  out.start('quadrantDimension');
  out.text('width', String(board.box.width));
  out.text('height', String(board.box.height));
  out.end('quadrantDimension');
  if (board.name !== null) out.text('name', board.name);
  out.text('hashCode', String(boardHashCode(board)));
}

/**
 * The hash the desktop game saves with a board (AbstractBoard.getCellHashCode, summed the way
 * Board.setCell keeps it), with Java's 32-bit int arithmetic. In Java,
 * value * n ^ 3 * (x + y * n ^ 2) means (value * n) ^ (3 * ((x + y * n) ^ 2)).
 */
export function boardHashCode(board: BoardFile): number {
  const n = boardSize(board.box);
  const cellHash = (x: number, y: number, value: number) => Math.imul(value, n) ^ Math.imul(3, (x + Math.imul(y, n)) ^ 2);
  let hash = 0;
  for (let x = 0; x < n; x++) {
    for (let y = 0; y < n; y++) {
      hash = (hash - cellHash(x, y, 0) + cellHash(x, y, board.cells[y * n + x])) | 0;
    }
  }
  return hash;
}

/** XStream's pretty printer: two-space indent, "\n" line breaks, no declaration, no final line break. */
class XmlWriter {
  private readonly lines: string[] = [];
  private depth = 0;

  start(tag: string, attributes?: string) {
    this.line(`<${tag}${attributes ? ' ' + attributes : ''}>`);
    this.depth++;
  }

  end(tag: string) {
    this.depth--;
    this.line(`</${tag}>`);
  }

  text(tag: string, value: string) {
    this.line(`<${tag}>${escape(value)}</${tag}>`);
  }

  private line(content: string) {
    this.lines.push('  '.repeat(this.depth) + content);
  }

  toString() {
    return this.lines.join('\n');
  }
}

function escape(text: string): string {
  return text.replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&apos;' })[c]!);
}

/* -- XML helpers -- */

function parse(xml: string): XmlElement {
  try {
    return parseXml(xml);
  } catch (e) {
    if (e instanceof XmlError) throw new FileFormatError(`Not a valid XML file: ${e.message}`);
    throw e;
  }
}

/** Follows XStream's relative reference attribute, e.g. "../../initialBoard/quadrantDimension" or "../int[2]". */
function resolve(element: XmlElement, depth = 0): XmlElement {
  const reference = element.attributes.reference;
  if (reference === undefined) return element;
  if (depth > 100) throw new FileFormatError(`Reference loop at "${reference}" in <${element.tag}>`);
  let node: XmlElement | null = element;
  for (const step of reference.split('/')) {
    if (!node) break;
    if (step === '..') {
      node = node.parent;
    } else {
      const match = /^([^[]+)(?:\[(\d+)\])?$/.exec(step);
      node = match ? children(node, match[1])[Number(match[2] ?? 1) - 1] ?? null : null;
    }
  }
  if (!node) throw new FileFormatError(`Broken reference "${reference}" in <${element.tag}>`);
  return resolve(node, depth + 1);
}

function children(parent: XmlElement, tag: string): XmlElement[] {
  return parent.children.filter((c) => c.tag === tag);
}

function child(parent: XmlElement, tag: string): XmlElement | null {
  return children(parent, tag)[0] ?? null;
}

function required(parent: XmlElement, tag: string): XmlElement {
  const element = child(parent, tag);
  if (!element) throw new FileFormatError(`Missing <${tag}> in <${parent.tag}>`);
  return element;
}

function parseInt(element: XmlElement): number {
  const text = element.text.trim();
  if (!/^[-+]?\d+$/.test(text) || Math.abs(Number(text)) > 2 ** 31) {
    throw new FileFormatError(`Expected a number in <${element.tag}> but found "${text}"`);
  }
  return Number(text);
}

export { XmlError };
