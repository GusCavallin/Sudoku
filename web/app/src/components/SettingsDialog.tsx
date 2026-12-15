import type { Difficulty } from '../engine/types';
import type { CheckProgress, Settings } from '../storage/settings';
import { DEFAULT_SETTINGS } from '../storage/settings';
import { Modal } from './Modal';

const SIDES = [2, 3, 4, 5];

/** The web version of the desktop game's conf/sudoku.config. Changes apply and are kept at once. */
export function SettingsDialog({ open, settings, onChange, onClose }: {
  open: boolean;
  settings: Settings;
  onChange: (settings: Settings) => void;
  onClose: () => void;
}) {
  const confirm = (key: keyof Settings['confirm'], value: boolean) => onChange({ ...settings, confirm: { ...settings.confirm, [key]: value } });

  return (
    <Modal open={open} title="Settings" className="settings" onClose={onClose}>
      <fieldset>
        <legend>New puzzles</legend>
        <label className="row">
          Box size
          <span className="box-size">
            <select aria-label="Default box width" value={settings.box.width}
              onChange={(e) => onChange({ ...settings, box: { ...settings.box, width: Number(e.target.value) } })}>
              {SIDES.map((s) => <option key={s}>{s}</option>)}
            </select>
            ×
            <select aria-label="Default box height" value={settings.box.height}
              onChange={(e) => onChange({ ...settings, box: { ...settings.box, height: Number(e.target.value) } })}>
              {SIDES.map((s) => <option key={s}>{s}</option>)}
            </select>
          </span>
        </label>
        <label className="row">
          Difficulty
          <select value={settings.difficulty} onChange={(e) => onChange({ ...settings, difficulty: e.target.value as Difficulty })}>
            <option value="EASY">Easy</option>
            <option value="MODERATE">Moderate</option>
            <option value="DIFFICULT">Difficult (slow)</option>
          </select>
        </label>
        <label className="check">
          <input type="checkbox" checked={settings.generateOnStartUp}
            onChange={(e) => onChange({ ...settings, generateOnStartUp: e.target.checked })} />
          Generate a puzzle when the page opens (if there is no game from last time)
        </label>
        <label className="check">
          <input type="checkbox" checked={settings.retryOnGenerationError}
            onChange={(e) => onChange({ ...settings, retryOnGenerationError: e.target.checked })} />
          Try another seed when a random puzzle cannot be generated
        </label>
      </fieldset>

      <fieldset>
        <legend>Playing</legend>
        <label className="row">
          Check progress
          <select value={settings.checkProgress}
            onChange={(e) => onChange({ ...settings, checkProgress: e.target.value as CheckProgress })}>
            <option value="mistakes">Shows the mistakes</option>
            <option value="whether">Only says if there are mistakes</option>
            <option value="off">Off: no checking</option>
          </select>
        </label>
      </fieldset>

      <fieldset>
        <legend>Ask before losing unsaved changes when you…</legend>
        {([
          ['newGame', 'generate, create or open another game'],
          ['restart', 'restart the game'],
          ['showSolution', 'show the solution'],
          ['clearInitialBoard', 'clear the initial board'],
          ['leave', 'leave or reload the page (the game comes back anyway)'],
        ] as const).map(([key, label]) => (
          <label key={key} className="check">
            <input type="checkbox" checked={settings.confirm[key]} onChange={(e) => confirm(key, e.target.checked)} />
            {label}
          </label>
        ))}
      </fieldset>

      <form method="dialog" className="dialog-buttons">
        <button type="button" className="secondary" onClick={() => onChange(DEFAULT_SETTINGS)}>Defaults</button>
        <button type="submit">Close</button>
      </form>
    </Modal>
  );
}
