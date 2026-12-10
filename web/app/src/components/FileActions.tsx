import { useRef } from 'react';
import type { GameState } from '../game/game';

/**
 * Open a board (.xml) or game (.gxml), from the desktop game or saved here, and save the one on
 * screen as either.
 */
export function FileActions({ state, onOpen, onSaveBoard, onSaveGame, onMyGames }: {
  state: GameState;
  onOpen: (file: File) => void;
  onSaveBoard: () => void;
  onSaveGame: () => void;
  /** Absent when the browser cannot keep games (storage turned off). */
  onMyGames?: () => void;
}) {
  const input = useRef<HTMLInputElement>(null);
  const canSave = state.puzzle !== null && !state.busy;

  return (
    <div className="actions files">
      <button type="button" className="secondary" disabled={state.busy} onClick={() => input.current?.click()}>
        Open file…
      </button>
      <button type="button" className="secondary" disabled={!canSave} onClick={onSaveBoard}>
        Save board
      </button>
      <button type="button" className="secondary" disabled={!canSave} onClick={onSaveGame}>
        Save game
      </button>
      {onMyGames && (
        <button type="button" className="secondary" disabled={state.busy} onClick={onMyGames}>
          My games…
        </button>
      )}
      <input
        ref={input}
        type="file"
        accept=".xml,.gxml,application/xml,text/xml"
        hidden
        onChange={(event) => {
          const file = event.target.files?.[0];
          event.target.value = ''; // so the same file can be opened again
          if (file) onOpen(file);
        }}
      />
    </div>
  );
}
