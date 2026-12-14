import { useState } from 'react';
import { Modal } from './Modal';
import type { Box, Difficulty } from '../engine/types';

export interface PuzzleRequest {
  /** null = a random seed */
  seed: number | null;
  box: Box;
  difficulty: Difficulty;
}

const SIDES = [2, 3, 4, 5];

/**
 * The desktop game's "Generate board..." (your seed) and "Generate random board",
 * with its New Board choice of box width and height (2 to 5 each).
 */
export function NewPuzzle({ busy, defaults, onGenerate, onEmpty }: {
  busy: boolean;
  /** The box size and difficulty to start with, from the settings. */
  defaults: Pick<PuzzleRequest, 'box' | 'difficulty'>;
  onGenerate: (request: PuzzleRequest) => void;
  /** An empty board of the chosen size, to type in a puzzle from elsewhere. */
  onEmpty: (box: PuzzleRequest['box']) => void;
}) {
  const [seed, setSeed] = useState('');
  const [width, setWidth] = useState(defaults.box.width);
  const [height, setHeight] = useState(defaults.box.height);
  const [difficulty, setDifficulty] = useState<Difficulty>(defaults.difficulty);

  const seedNumber = /^\d+$/.test(seed.trim()) ? Number(seed.trim()) : null;
  const seedValid = seedNumber !== null && seedNumber <= 2 ** 31 - 1;
  const request = (s: number | null): PuzzleRequest => ({ seed: s, box: { width, height }, difficulty });

  return (
    <form
      className="new-puzzle"
      onSubmit={(e) => {
        e.preventDefault();
        if (seedValid) onGenerate(request(seedNumber));
      }}
    >
      <label>
        Box
        <span className="box-size">
          <select aria-label="Box width" value={width} onChange={(e) => setWidth(Number(e.target.value))}>
            {SIDES.map((s) => <option key={s}>{s}</option>)}
          </select>
          ×
          <select aria-label="Box height" value={height} onChange={(e) => setHeight(Number(e.target.value))}>
            {SIDES.map((s) => <option key={s}>{s}</option>)}
          </select>
        </span>
      </label>
      <label>
        Difficulty
        <select className="difficulty" value={difficulty} onChange={(e) => setDifficulty(e.target.value as Difficulty)}>
          <option value="EASY">Easy</option>
          <option value="MODERATE">Moderate</option>
          <option value="DIFFICULT">Difficult (slow)</option>
        </select>
      </label>
      <label>
        Seed
        <input className="seed" inputMode="numeric" placeholder="number" value={seed} onChange={(e) => setSeed(e.target.value)} />
      </label>
      <span className="new-puzzle-buttons">
        <button type="submit" disabled={busy || !seedValid} title="Generate the puzzle for the seed you typed: the same seed always gives the same puzzle">
          Generate
        </button>
        <button type="button" disabled={busy} onClick={() => onGenerate(request(null))} title="Generate a puzzle from a random seed">
          Random
        </button>
        <button
          type="button"
          className="secondary"
          disabled={busy}
          onClick={() => onEmpty({ width, height })}
          aria-label="Empty board"
          title="Start an empty board of this size, to type in a puzzle from elsewhere"
        >
          Empty
        </button>
      </span>
    </form>
  );
}

/**
 * Puzzle ▸ New puzzle…: the box size, difficulty and seed in a dialog. Generate, Random and Empty
 * close it and start the puzzle; Cancel or Escape just close it.
 */
export function NewPuzzleDialog({ open, onClose, ...props }: Parameters<typeof NewPuzzle>[0] & {
  open: boolean;
  onClose: () => void;
}) {
  return (
    <Modal open={open} title="New puzzle" className="new-puzzle-dialog" onClose={onClose}>
      <p className="hint">The same seed always gives the same puzzle. Random picks a seed for you.</p>
      {open && (
        <NewPuzzle
          {...props}
          onGenerate={(request) => {
            onClose();
            props.onGenerate(request);
          }}
          onEmpty={(box) => {
            onClose();
            props.onEmpty(box);
          }}
        />
      )}
      <form method="dialog" className="dialog-buttons">
        <button type="submit" className="secondary">Cancel</button>
      </form>
    </Modal>
  );
}
