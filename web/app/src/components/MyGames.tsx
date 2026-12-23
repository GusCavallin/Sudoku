import { useEffect, useRef, useState, type ReactNode } from 'react';
import type { SavedGame } from '../storage/browserStorage';
import { Modal } from './Modal';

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
 * The saved games, one row each. When the list is long enough to scroll, a box above it
 * narrows it to the names with what you type.
 */
function GameList({ open, games, children }: {
  open: boolean;
  games: SavedGame[];
  /** What a game's row shows. */
  children: (game: SavedGame) => ReactNode;
}) {
  const list = useRef<HTMLUListElement>(null);
  const [filter, setFilter] = useState('');
  // Whether the whole list needs a scroll bar. Measured only while it is not filtered, so the
  // box stays while it has text, even when the games it finds fit without scrolling.
  const [scrolls, setScrolls] = useState(false);

  useEffect(() => {
    if (open) setFilter('');
  }, [open]);

  useEffect(() => {
    const element = list.current;
    if (!open || !element || filter !== '') return;
    const measure = () => setScrolls(element.scrollHeight > element.clientHeight + 1);
    measure();
    const observer = new ResizeObserver(measure);
    observer.observe(element);
    return () => observer.disconnect();
  }, [open, games, filter]);

  if (games.length === 0) return <p className="hint">No games saved yet.</p>;
  const shown = filterGames(games, filter);
  const showFilter = scrolls || filter !== '';
  return (
    <>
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
      {/* With the box, the list keeps the height it has when it scrolls, so the dialog keeps
          its size (and place) as you type. */}
      <div className={showFilter ? 'game-results fixed' : 'game-results'}>
        {shown.length === 0 && <p className="hint">No game name has “{filter.trim()}”.</p>}
        {shown.length > 0 && (
          <ul className="game-list" ref={list}>
            {shown.map((game) => <li key={game.name}>{children(game)}</li>)}
          </ul>
        )}
      </div>
    </>
  );
}

/** When a game was saved, and whether it is the one on screen. */
function SavedAt({ game, playing }: { game: SavedGame; playing: boolean }) {
  return (
    <span className="saved-at">
      <time dateTime={game.savedAt}>{new Date(game.savedAt).toLocaleString()}</time>
      {playing && <span className="playing-now"> · playing now</span>}
    </span>
  );
}

/**
 * Open game: click a game to open it, or use its icons to rename or delete it. Rename
 * edits a name in place: Enter (or Rename, once the name has changed) keeps it, Escape leaves
 * it as it was.
 */
export function OpenMyGames({ open, games, playing, onOpen, onRename, onDelete, onClose }: {
  open: boolean;
  games: SavedGame[];
  /** The name of the saved game being played, if any. */
  playing: string | null;
  onOpen: (game: SavedGame) => void;
  /** False when another game already has the new name. */
  onRename: (from: string, to: string) => boolean;
  onDelete: (name: string) => void;
  onClose: () => void;
}) {
  const [confirmDelete, setConfirmDelete] = useState<string | null>(null);
  // The game whose name is being edited, the name typed so far, and whether it is taken.
  const [renaming, setRenaming] = useState<string | null>(null);
  const [newName, setNewName] = useState('');
  const [taken, setTaken] = useState(false);

  useEffect(() => {
    if (!open) return;
    setConfirmDelete(null);
    setRenaming(null);
  }, [open]);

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
    <Modal open={open} title="Open game" className="my-games" onClose={onClose}>
      <p className="hint">Click a game to open it. Games are kept in this browser only: to move one to another device or to the desktop game, open it, then use Puzzle ▸ Save game to a file.</p>
      <GameList open={open} games={games}>
        {(game) => (renaming === game.name ? (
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
              : <SavedAt game={game} playing={game.name === playing} />}
            <span className="game-buttons">
              <button type="submit" form="rename-game" disabled={!changed}>Rename</button>
              <button type="button" className="secondary" onClick={() => setRenaming(null)}>Cancel</button>
            </span>
          </>
        ) : (
          <>
            <button type="button" className="game-pick" title={`Open ${game.name}`} onClick={() => onOpen(game)}>
              <span className="game-name">{game.name}</span>
              <SavedAt game={game} playing={game.name === playing} />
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
        ))}
      </GameList>
      <form method="dialog" className="dialog-buttons">
        <button type="submit" className="secondary">Close</button>
      </form>
    </Modal>
  );
}

/**
 * Save game: keeps the game on screen in this browser, under a name. Clicking a saved game puts its name in the
 * box, to replace it. Replacing a game other than the one being played asks first.
 */
export function SaveMyGame({ open, games, playing, puzzleName, onSave, onClose }: {
  open: boolean;
  games: SavedGame[];
  /** The name of the saved game being played, if any: the name to save it under again. */
  playing: string | null;
  /** The name to start with for a game not saved yet. */
  puzzleName: string;
  onSave: (name: string) => void;
  onClose: () => void;
}) {
  const save = useRef<HTMLButtonElement>(null);
  const [name, setName] = useState('');
  /** The button asks "Really replace?". */
  const [asking, setAsking] = useState(false);

  const change = (to: string) => {
    setName(to);
    setAsking(false);
  };
  useEffect(() => {
    if (open) change(playing ?? puzzleName);
    // Only when it opens: what you typed stays while it is open.
  }, [open]);

  const trimmed = name.trim();
  const replaces = games.some((g) => g.name === trimmed);

  return (
    <Modal open={open} title="Save game" className="my-games" onClose={onClose}>
      <form
        className="save-here"
        onSubmit={(event) => {
          event.preventDefault();
          if (!trimmed) return;
          if (replaces && trimmed !== playing && !asking) setAsking(true);
          else onSave(trimmed);
        }}
      >
        <label>
          Save the game on screen as
          <input value={name} maxLength={80} onChange={(e) => change(e.target.value)} />
        </label>
        <button type="submit" ref={save} className={asking ? 'danger' : undefined} disabled={!trimmed}>
          {asking ? 'Really replace?' : replaces ? 'Replace' : 'Save'}
        </button>
      </form>
      {games.length > 0 && <p className="hint">Or click a game to replace it:</p>}
      <GameList open={open} games={games}>
        {(game) => (
          <button
            type="button"
            className="game-pick"
            title={`Replace ${game.name}`}
            aria-pressed={game.name === trimmed}
            onClick={() => {
              change(game.name);
              save.current?.focus(); // so Enter goes on
            }}
          >
            <span className="game-name">{game.name}</span>
            <SavedAt game={game} playing={game.name === playing} />
          </button>
        )}
      </GameList>
      <form method="dialog" className="dialog-buttons">
        <button type="submit" className="secondary">Cancel</button>
      </form>
    </Modal>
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
