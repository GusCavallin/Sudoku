import { useEffect, useRef, useState } from 'react';
import type { SavedGame } from '../storage/browserStorage';
import { CloseButton, useOverBoard } from './Modal';

/**
 * Games kept in this browser: save the one on screen under a name, open one, or delete one.
 * Saving under a name already in the list replaces that game.
 */
export function MyGames({ open, games, suggestedName, canSave, onSave, onOpen, onDelete, onClose }: {
  open: boolean;
  games: SavedGame[];
  suggestedName: string;
  canSave: boolean;
  onSave: (name: string) => void;
  onOpen: (game: SavedGame) => void;
  onDelete: (name: string) => void;
  onClose: () => void;
}) {
  const dialog = useRef<HTMLDialogElement>(null);
  const [name, setName] = useState(suggestedName);
  const [confirmDelete, setConfirmDelete] = useState<string | null>(null);

  useEffect(() => {
    const element = dialog.current;
    if (!element) return;
    if (open && !element.open) {
      setName(suggestedName);
      setConfirmDelete(null);
      element.showModal();
    } else if (!open && element.open) {
      element.close();
    }
  }, [open, suggestedName]);
  useOverBoard(dialog, open);

  const trimmed = name.trim();
  const replaces = games.some((g) => g.name === trimmed);

  return (
    <dialog ref={dialog} className="modal my-games" aria-labelledby="my-games-title" onClose={onClose}>
      <h2 id="my-games-title">My games</h2>
      <p className="hint">Kept in this browser only. To move a game to another device or to the desktop game, use Puzzle ▸ Save game to a file.</p>

      <form
        className="save-here"
        onSubmit={(event) => {
          event.preventDefault();
          if (trimmed) onSave(trimmed);
        }}
      >
        <label>
          Save the game on screen as
          <input value={name} maxLength={80} disabled={!canSave} onChange={(e) => setName(e.target.value)} />
        </label>
        <button type="submit" disabled={!canSave || !trimmed}>
          {replaces ? 'Replace' : 'Save'}
        </button>
      </form>

      {games.length === 0 ? (
        <p className="hint">No games saved yet.</p>
      ) : (
        <ul className="game-list">
          {games.map((game) => (
            <li key={game.name}>
              <span className="game-name">{game.name}</span>
              <time dateTime={game.savedAt}>{new Date(game.savedAt).toLocaleString()}</time>
              <span className="game-buttons">
                <button type="button" onClick={() => onOpen(game)}>Open</button>
                {confirmDelete === game.name ? (
                  <button type="button" className="danger" onClick={() => { onDelete(game.name); setConfirmDelete(null); }}>
                    Really delete?
                  </button>
                ) : (
                  <button type="button" className="secondary" aria-label={`Delete ${game.name}`} onClick={() => setConfirmDelete(game.name)}>
                    Delete
                  </button>
                )}
              </span>
            </li>
          ))}
        </ul>
      )}

      <form method="dialog" className="dialog-buttons">
        <button type="submit" className="secondary">Close</button>
      </form>
      <CloseButton dialog={dialog} />
    </dialog>
  );
}
