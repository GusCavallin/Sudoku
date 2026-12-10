import { Modal } from './Modal';

/** The desktop game's Help > About, with links to the project. */
export function AboutDialog({ open, engine, onClose }: { open: boolean; engine: string | null; onClose: () => void }) {
  return (
    <Modal open={open} title="Sudoku Game" className="about" onClose={onClose}>
      <dl>
        <dt>Programmed by</dt>
        <dd>Gustavo L. Cavallin</dd>
        <dt>Version</dt>
        <dd>{__APP_VERSION__} (browser)</dd>
        <dt>Engine</dt>
        <dd>The game's own Java solver and generator{engine && <>, running as {engine}</>}</dd>
      </dl>
      <p>
        <a href="https://github.com/GusCavallin/Sudoku" target="_blank" rel="noopener noreferrer">Source code on GitHub</a>
        {' · '}
        <a href="https://ko-fi.com/gustavocavallin" target="_blank" rel="noopener noreferrer">Support it on Ko-fi ❤️</a>
      </p>
      <form method="dialog" className="dialog-buttons">
        <button type="submit">Close</button>
      </form>
    </Modal>
  );
}
