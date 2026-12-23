import { useEffect, useId, useRef, type ReactNode, type RefObject } from 'react';

/**
 * Places an open dialog over the middle of the board (still inside the window), not in the
 * middle of the window, where it can land away from the game. Again when the dialog's content
 * or the window changes size.
 */
export function useOverBoard(dialog: RefObject<HTMLDialogElement | null>, open: boolean) {
  useEffect(() => {
    const element = dialog.current;
    if (!element || !open) return;
    const place = () => {
      const board = document.querySelector('[role="grid"]')?.getBoundingClientRect();
      if (!board) return; // no board: the browser centres it in the window
      const middle = board.top + Math.min(board.height, window.innerHeight) / 2;
      const top = Math.min(middle - element.offsetHeight / 2, window.innerHeight - element.offsetHeight - 16);
      element.style.marginTop = `${Math.max(16, top)}px`;
    };
    place();
    const resized = new ResizeObserver(place);
    resized.observe(element);
    window.addEventListener('resize', place);
    return () => {
      resized.disconnect();
      window.removeEventListener('resize', place);
    };
  }, [dialog, open]);
}

/**
 * The × at the top right of a dialog: closes it without doing anything, as Cancel, Close or
 * Escape do (in a question, it answers No).
 */
export function CloseButton({ dialog }: { dialog: RefObject<HTMLDialogElement | null> }) {
  return (
    <button type="button" className="modal-close" aria-label="Close" title="Close" onClick={() => dialog.current?.close()}>
      ×
    </button>
  );
}

/**
 * A modal dialog (the browser's own <dialog>): it keeps focus inside, closes with Escape, and
 * hides the page from screen readers while open. It opens over the middle of the board, with
 * the focus on its first control, or with focusDialog on the dialog itself.
 */
export function Modal({ open, title, onClose, className, focusDialog = false, children }: {
  open: boolean;
  title: string;
  onClose: () => void;
  className?: string;
  focusDialog?: boolean;
  children: ReactNode;
}) {
  const dialog = useRef<HTMLDialogElement>(null);
  const titleId = useId();

  useEffect(() => {
    const element = dialog.current;
    if (!element) return;
    if (open && !element.open) {
      element.showModal();
      if (focusDialog) element.focus();
    } else if (!open && element.open) {
      element.close();
    }
  }, [open, focusDialog]);
  useOverBoard(dialog, open);

  return (
    <dialog ref={dialog} className={`modal ${className ?? ''}`} aria-labelledby={titleId} tabIndex={focusDialog ? -1 : undefined} onClose={onClose}>
      <h2 id={titleId}>{title}</h2>
      {children}
      {/* Last, so opening the dialog focuses its first control rather than the ×. */}
      <CloseButton dialog={dialog} />
    </dialog>
  );
}
