import { Modal } from './Modal';

/**
 * Congratulations, the first time a puzzle is solved: what to play next, and a quiet word
 * about supporting the game. No button has the focus when it opens, so a key pressed right
 * after the last number does not start another puzzle.
 */
export function SolvedDialog({ open, name, canGenerate, onRandom, onNewPuzzle, onClose }: {
  open: boolean;
  /** The puzzle's name. */
  name: string;
  canGenerate: boolean;
  onRandom: () => void;
  onNewPuzzle: () => void;
  onClose: () => void;
}) {
  return (
    <Modal open={open} title="Congratulations! 🎉" className="solved-dialog" focusDialog onClose={onClose}>
      <p>You solved “{name}”.</p>
      <div className="next">
        <button type="button" onClick={onRandom} disabled={!canGenerate}>New random puzzle</button>
        <button type="button" className="secondary" onClick={onNewPuzzle} disabled={!canGenerate}>New puzzle…</button>
      </div>
      <p className="support">
        Enjoying the game? You can{' '}
        <a href="https://ko-fi.com/gustavocavallin" target="_blank" rel="noopener noreferrer">support it on Ko-fi&nbsp;❤️</a>
      </p>
    </Modal>
  );
}
