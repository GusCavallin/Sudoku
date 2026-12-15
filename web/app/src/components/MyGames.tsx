import { useEffect, useRef, useState } from 'react';
import type { SavedGame } from '../storage/browserStorage';
import { CloseButton, useOverBoard } from './Modal';

/** The games whose name has every word of the text, in any order, ignoring case. */
export function filterGames(games: SavedGame[], text: string): SavedGame[] {
  const words = text.toLocaleLowerCase().split(/\s+/).filter(Boolean);
  if (words.length === 0) return games;
  return games.filter((g) => {
    const name = g.name.toLocaleLowerCase();
    return words.every((word) => name.includes(word));
  });
}

/**
 * Games kept in this browser: save the one on screen under a name; click a game to open it, or
 * use its icons to rename or delete it.
 * Saving under a name already in the list replaces that game. When the list is long enough
 * to scroll, a box above it narrows it to the names with what you type. Rename edits a name in
 * place: Enter (or Rename, once the name has changed) keeps it, Escape leaves it as it was.
 */
export function MyGames({ open, games, suggestedName, canSave, onSave, onOpen, onRename, onDelete, onClose }: {
  open: boolean;
  games: SavedGame[];
  suggestedName: string;
  canSave: boolean;
  onSave: (name: string) => void;
  onOpen: (game: SavedGame) => void;
  /** False when another game already has the new name. */
  onRename: (from: string, to: string) => boolean;
  onDelete: (name: string) => void;
  onClose: () => void;
}) {
  const dialog = useRef<HTMLDialogElement>(null);
  const list = useRef<HTMLUListElement>(null);
  const [name, setName] = useState(suggestedName);
  const [confirmDelete, setConfirmDelete] = useState<string | null>(null);
  const [filter, setFilter] = useState('');
  // The game whose name is being edited, the name typed so far, and whether it is taken.
  const [renaming, setRenaming] = useState<string | null>(null);
  const [newName, setNewName] = useState('');
  const [taken, setTaken] = useState(false);
  // Whether the whole list needs a scroll bar. Measured only while it is not filtered, so the
  // box stays while it has text, even when the games it finds fit without scrolling.
  const [scrolls, setScrolls] = useState(false);

  useEffect(() => {
    const element = dialog.current;
    if (!element) return;
    if (open && !element.open) {
      setName(suggestedName);
      setConfirmDelete(null);
      setFilter('');
      setRenaming(null);
      element.showModal();
    } else if (!open && element.open) {
      element.close();
    }
  }, [open, suggestedName]);
  useOverBoard(dialog, open);

  useEffect(() => {
    const element = list.current;
    if (!open || !element || filter !== '') return;
    const measure = () => setScrolls(element.scrollHeight > element.clientHeight + 1);
    measure();
    const observer = new ResizeObserver(measure);
    observer.observe(element);
    return () => observer.disconnect();
  }, [open, games, filter]);

  const trimmed = name.trim();
  const replaces = games.some((g) => g.name === trimmed);
  const shown = filterGames(games, filter);
  const showFilter = games.length > 0 && (scrolls || filter !== '');

  const startRename = (game: SavedGame) => {
    setRenaming(game.name);
    setNewName(game.name);
    setTaken(false);
    setConfirmDelete(null);
  };
  // Rename is enabled only once the typed name differs from the current one (and is not empty).
  const changed = renaming !== null && newName.trim() !== '' && newName.trim() !== renaming;
  const finishRename = () => {
    const to = newName.trim();
    if (renaming === null) return;
    if (to && to !== renaming && !onRename(renaming, to)) {
      setTaken(true);
      return;
    }
    setRenaming(null);
  };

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

      {showFilter && (
        <input
          type="search"
          className="game-filter"
          value={filter}
          placeholder={`Find a game (${games.length})`}
          aria-label="Find a game by name"
          onChange={(e) => setFilter(e.target.value)}
          onKeyDown={(e) => {
            // Escape clears the text first; with none, it closes the dialog as usual.
            if (e.key === 'Escape' && filter !== '') {
              e.preventDefault();
              setFilter('');
            }
          }}
        />
      )}

      {games.length === 0 && <p className="hint">No games saved yet.</p>}
      {/* With the box, the list keeps the height it has when it scrolls, so the dialog keeps
          its size (and place) as you type. */}
      {games.length > 0 && <div className={showFilter ? 'game-results fixed' : 'game-results'}>
        {shown.length === 0 && <p className="hint">No game name has “{filter.trim()}”.</p>}
        {shown.length > 0 && (
          <ul className="game-list" ref={list}>
            {shown.map((game) => (
              <li key={game.name}>
                {renaming === game.name ? (
                  <>
                    <form
                      id="rename-game"
                      className="rename-game"
                      onSubmit={(event) => {
                        event.preventDefault();
                        finishRename();
                      }}
                    >
                      <input
                        value={newName}
                        maxLength={80}
                        autoFocus
                        onFocus={(e) => e.target.select()}
                        aria-label={`New name for ${game.name}`}
                        aria-invalid={taken}
                        onChange={(e) => { setNewName(e.target.value); setTaken(false); }}
                        onKeyDown={(e) => {
                          // Escape leaves the name as it was, without closing the dialog.
                          if (e.key === 'Escape') {
                            e.preventDefault();
                            setRenaming(null);
                          }
                        }}
                      />
                    </form>
                    {taken
                      ? <span className="rename-taken" role="alert">Another game is called “{newName.trim()}”.</span>
                      : <time dateTime={game.savedAt}>{new Date(game.savedAt).toLocaleString()}</time>}
                    <span className="game-buttons">
                      <button type="submit" form="rename-game" disabled={!changed}>Rename</button>
                      <button type="button" className="secondary" onClick={() => setRenaming(null)}>Cancel</button>
                    </span>
                  </>
                ) : (
                  <>
                    <button type="button" className="game-open" title={`Open ${game.name}`} onClick={() => onOpen(game)}>
                      <span className="game-name">{game.name}</span>
                      <time dateTime={game.savedAt}>{new Date(game.savedAt).toLocaleString()}</time>
                    </button>
                    <span className="game-buttons">
                      <button type="button" className="icon-button" title="Rename" aria-label={`Rename ${game.name}`} onClick={() => startRename(game)}>
                        <PencilIcon />
                      </button>
                      {confirmDelete === game.name ? (
                        <button type="button" className="danger" onClick={() => { onDelete(game.name); setConfirmDelete(null); }}>
                          Really delete?
                        </button>
                      ) : (
                        <button type="button" className="icon-button delete" title="Delete" aria-label={`Delete ${game.name}`} onClick={() => { setConfirmDelete(game.name); setRenaming(null); }}>
                          <TrashIcon />
                        </button>
                      )}
                    </span>
                  </>
                )}
              </li>
            ))}
          </ul>
        )}
      </div>}

      <form method="dialog" className="dialog-buttons">
        <button type="submit" className="secondary">Close</button>
      </form>
      <CloseButton dialog={dialog} />
    </dialog>
  );
}

const PencilIcon = () => (
  <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
    <path d="M12 20h9" />
    <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z" />
  </svg>
);

const TrashIcon = () => (
  <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
    <path d="M3 6h18" />
    <path d="M8 6V4h8v2" />
    <path d="M19 6l-1 14H6L5 6" />
    <path d="M10 11v6M14 11v6" />
  </svg>
);
