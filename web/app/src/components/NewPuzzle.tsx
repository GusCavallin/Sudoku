import { useEffect, useState } from 'react';
import type { Box, Difficulty } from '../engine/types';
import { Modal } from './Modal';

export interface PuzzleRequest {
  /** null = a random seed */
  seed: number | null;
  box: Box;
  difficulty: Difficulty;
}

const SIDES = [2, 3, 4, 5];
const MAX_SEED = 2 ** 31 - 1;

/**
 * Puzzle ▸ New puzzle…: the desktop game's "Generate board..." and "Generate random board" in one,
 * with its New Board choice of box width and height (2 to 5 each). Generate uses the seed typed,
 * or a random one when the seed is empty; Empty board starts an empty board of the chosen size.
 */
export function NewPuzzleDialog({ open, onClose, busy, defaults, onGenerate, onEmpty }: {
  open: boolean;
  onClose: () => void;
  busy: boolean;
  /** The box size and difficulty to start with: the last ones chosen. */
  defaults: Pick<PuzzleRequest, 'box' | 'difficulty'>;
  onGenerate: (request: PuzzleRequest) => void;
  /** An empty board of the chosen size, to type in a puzzle from elsewhere. */
  onEmpty: (box: Box) => void;
}) {
  const [seed, setSeed] = useState('');
  const [width, setWidth] = useState(defaults.box.width);
  const [height, setHeight] = useState(defaults.box.height);
  const [difficulty, setDifficulty] = useState<Difficulty>(defaults.difficulty);

  // Each time it opens: the last size and difficulty, and no seed (so Generate is random).
  useEffect(() => {
    if (!open) return;
    setSeed('');
    setWidth(defaults.box.width);
    setHeight(defaults.box.height);
    setDifficulty(defaults.difficulty);
  }, [open, defaults.box.width, defaults.box.height, defaults.difficulty]);

  const typed = seed.trim();
  const seedNumber = /^\d+$/.test(typed) && Number(typed) <= MAX_SEED ? Number(typed) : null;
  const seedValid = typed === '' || seedNumber !== null;

  return (
    <Modal open={open} title="New puzzle" className="new-puzzle-dialog" onClose={onClose}>
      <form
        className="new-puzzle"
        onSubmit={(e) => {
          e.preventDefault();
          if (busy || !seedValid) return;
          onClose();
          onGenerate({ seed: seedNumber, box: { width, height }, difficulty });
        }}
      >
        <label className="row">
          Box size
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
        <label className="row">
          Difficulty
          <select value={difficulty} onChange={(e) => setDifficulty(e.target.value as Difficulty)}>
            <option value="EASY">Easy</option>
            <option value="MODERATE">Moderate</option>
            <option value="DIFFICULT">Difficult (slow)</option>
          </select>
        </label>
        <label className="row">
          Seed
          <input
            className="seed"
            inputMode="numeric"
            placeholder="random"
            aria-describedby="new-puzzle-seed-hint"
            aria-invalid={!seedValid}
            value={seed}
            onChange={(e) => setSeed(e.target.value)}
          />
        </label>
        <p id="new-puzzle-seed-hint" className={seedValid ? 'hint' : 'hint invalid'}>
          {seedValid
            ? 'Leave it empty for a random puzzle. The same seed always gives the same puzzle.'
            : `A seed is a whole number from 0 to ${MAX_SEED}.`}
        </p>
        <div className="dialog-buttons">
          <button
            type="button"
            className="secondary empty"
            disabled={busy}
            onClick={() => {
              onClose();
              onEmpty({ width, height });
            }}
            title="Start an empty board of this size, to type in a puzzle from elsewhere"
          >
            Empty board
          </button>
          <button type="button" className="secondary" onClick={onClose}>Cancel</button>
          <button type="submit" disabled={busy || !seedValid} title="Generate the puzzle for the seed, or for a random seed when it is empty">
            Generate
          </button>
        </div>
      </form>
    </Modal>
  );
}
