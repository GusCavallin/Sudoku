import { Modal } from './Modal';

/** What to ask: the desktop game's "Are you sure you want to <action> (and ignore current changes)?" */
export interface Question {
  /** e.g. "restart the game" */
  action: string;
  answer: (yes: boolean) => void;
}

export function ConfirmDialog({ question }: { question: Question | null }) {
  const title = question ? question.action[0].toUpperCase() + question.action.slice(1) : '';
  return (
    <Modal open={question !== null} title={title} className="confirm" onClose={() => question?.answer(false)}>
      <p>Are you sure you want to {question?.action} (and ignore current changes)?</p>
      <form method="dialog" className="dialog-buttons">
        {/* The dialog's close event answers "No" unless "Yes" answered first. */}
        <button type="submit" className="secondary" autoFocus>No</button>
        <button type="button" onClick={() => question?.answer(true)}>Yes</button>
      </form>
    </Modal>
  );
}
