import { describe, expect, it } from 'vitest';
import { canClearInitial, canRedo, canResume, canUndo, canSetInitial, emptyNotes, gameReducer, hasGivens, hasUnsavedChanges, initialState, isEditable, snapshot, solvedByYou, toggleNote, typeDigit, visibleNotes } from './game';
import type { GameState } from './game';
import type { Puzzle } from '../engine/types';

// A 4×4 board (2×2 boxes), row by row. 0 = empty.
const puzzle: Puzzle = {
  name: 'Test',
  box: { width: 2, height: 2 },
  cells: [
    1, 0, 0, 4,
    0, 0, 1, 0,
    0, 1, 0, 0,
    4, 0, 0, 1,
  ],
  emptyCells: 10,
  millis: 0,
};
const solution = [
  1, 2, 3, 4,
  3, 4, 1, 2,
  2, 1, 4, 3,
  4, 3, 2, 1,
];

function started(): GameState {
  let s = gameReducer(initialState, { type: 'generated', puzzle });
  s = gameReducer(s, { type: 'solutionFound', name: 'Test', solution: { solved: true, complexity: 'Easy', cells: solution, millis: 0 } });
  return s;
}

function play(s: GameState, ...actions: Parameters<typeof gameReducer>[1][]): GameState {
  return actions.reduce(gameReducer, s);
}

describe('a new puzzle', () => {
  it('shows the given cells and says how many are empty', () => {
    const s = started();
    expect(s.values).toEqual(puzzle.cells);
    expect(s.status).toBe("'Test' is shown. Empty cells: 10");
    expect(s.solution).toEqual(solution);
  });

  it('ignores a solution for another puzzle', () => {
    const s = gameReducer(gameReducer(initialState, { type: 'generated', puzzle }), {
      type: 'solutionFound', name: 'Other', solution: { solved: true, complexity: 'Easy', cells: solution, millis: 0 },
    });
    expect(s.solution).toBeNull();
  });
});

describe('entering digits', () => {
  it('fills the selected empty cell', () => {
    const s = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 });
    expect(s.values[1]).toBe(2);
  });

  it('leaves given cells alone', () => {
    const s = play(started(), { type: 'select', index: 0 }, { type: 'input', digit: 3 }, { type: 'erase' });
    expect(s.values[0]).toBe(1);
  });

  it('refuses digits that do not fit the board', () => {
    const s = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 5 });
    expect(s.values[1]).toBe(0);
  });

  it('erases an entry', () => {
    const s = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'erase' });
    expect(s.values[1]).toBe(0);
  });
});

describe('moving the selection', () => {
  it('starts at the top-left cell and stops at the edges', () => {
    let s = play(started(), { type: 'move', dx: 1, dy: 0 });
    expect(s.selected).toBe(0);
    s = play(s, { type: 'move', dx: -1, dy: -1 });
    expect(s.selected).toBe(0);
    s = play(s, { type: 'move', dx: 1, dy: 0 }, { type: 'move', dx: 0, dy: 1 });
    expect(s.selected).toBe(5);
    s = play(s, { type: 'move', dx: 9, dy: 9 });
    expect(s.selected).toBe(15);
  });
});

describe('check progress', () => {
  it('highlights wrong entries and counts what is left', () => {
    const s = play(started(),
      { type: 'select', index: 1 }, { type: 'input', digit: 2 }, // right
      { type: 'select', index: 2 }, { type: 'input', digit: 4 }, // wrong (3)
      { type: 'check' });
    expect([...s.mistakes]).toEqual([2]);
    expect(s.status).toBe('Mistakes are highlighted. You have 9 to go!');
  });

  it('says so when there are no mistakes', () => {
    const s = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'check' });
    expect(s.mistakes.size).toBe(0);
    expect(s.status).toBe('No mistakes here. You have 9 to go!');
  });

  it('says there is nothing to check yet when only the givens are on the board', () => {
    const s = play(started(), { type: 'check' });
    expect(s.mistakes.size).toBe(0);
    expect(s.status).toBe('Nothing to check yet. You have 10 to go!');
  });

  it('counts pencil notes as nothing to check', () => {
    const s = play(started(), { type: 'togglePencil' }, { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'check' });
    expect(s.status).toBe('Nothing to check yet. You have 10 to go!');
  });

  it('congratulates a solved board', () => {
    let s = started();
    solution.forEach((v, i) => {
      s = play(s, { type: 'select', index: i }, { type: 'input', digit: v });
    });
    s = play(s, { type: 'check' });
    expect(s.status).toBe('Congratulations! You have solved the game!');
  });

  it('only says there are mistakes when they are not to be shown', () => {
    const s = play(started(),
      { type: 'select', index: 1 }, { type: 'input', digit: 2 }, // right
      { type: 'select', index: 2 }, { type: 'input', digit: 4 }, // wrong (3)
      { type: 'check', showMistakes: false });
    expect(s.mistakes.size).toBe(0);
    expect(s.status).toBe('Some numbers are wrong. Keep looking!');
  });

  it('says the same as always when there are no mistakes to hide', () => {
    const s = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'check', showMistakes: false });
    expect(s.status).toBe('No mistakes here. You have 9 to go!');
  });

  it('unmarks a cell as soon as it changes', () => {
    const s = play(started(),
      { type: 'select', index: 2 }, { type: 'input', digit: 4 }, { type: 'check' },
      { type: 'input', digit: 3 });
    expect(s.mistakes.size).toBe(0);
  });

  it('waits for the solution if the engine is still working', () => {
    const s = play(gameReducer(initialState, { type: 'generated', puzzle }), { type: 'check' });
    expect(s.status).toBe("'Test' is still being solved. Try again in a moment.");
  });
});

/** Every empty cell filled in with `digit(i)`: the solution unless it says otherwise. */
function fillIn(s: GameState, digit: (i: number) => number = (i) => solution[i]): GameState {
  puzzle.cells.forEach((given, i) => {
    if (given === 0) s = play(s, { type: 'select', index: i }, { type: 'input', digit: digit(i) });
  });
  return s;
}

describe('the last number', () => {
  it('congratulates you and sets off the confetti, without Check progress', () => {
    const before = fillIn(started(), (i) => (i === 14 ? 0 : solution[i]));
    expect(solvedByYou(before)).toBe(false);
    expect(before.celebrations).toBe(0);
    const s = play(before, { type: 'select', index: 14 }, { type: 'input', digit: solution[14] });
    expect(solvedByYou(s)).toBe(true);
    expect(s.status).toBe('Congratulations! You have solved the game!');
    expect(s.celebrations).toBe(1);
  });

  it('says nothing when the board is full but wrong', () => {
    const s = fillIn(started(), (i) => (i === 1 ? 3 : solution[i]));
    expect(solvedByYou(s)).toBe(false);
    expect(s.celebrations).toBe(0);
    expect(s.status).not.toContain('Congratulations');
  });

  it('waits for the solution when the engine has not found it yet', () => {
    const s = fillIn(gameReducer(initialState, { type: 'generated', puzzle }));
    expect(s.celebrations).toBe(0);
    const found = play(s, { type: 'solutionFound', name: 'Test', solution: { solved: true, complexity: 'Easy', cells: solution, millis: 0 } });
    expect(found.status).toBe('Congratulations! You have solved the game!');
    expect(found.celebrations).toBe(1);
  });

  it('is not celebrated when the solution is shown', () => {
    const s = play(started(), { type: 'showSolution' });
    expect(solvedByYou(s)).toBe(false);
    expect(s.celebrations).toBe(0);
  });

  it('is not celebrated again when a solved game comes back', () => {
    const restored = gameReducer(initialState, { type: 'restored', snapshot: snapshot(fillIn(started()))! });
    const found = play(restored, { type: 'solutionFound', name: 'Test', solution: { solved: true, complexity: 'Easy', cells: solution, millis: 0 } });
    expect(solvedByYou(found)).toBe(true); // the buttons for the next puzzle are there
    expect(found.celebrations).toBe(0);
    expect(found.status).toBe(restored.status);
  });
});

describe('undo and redo', () => {
  it('take back numbers one at a time, selecting the cell, and put them back', () => {
    const typed = play(started(),
      { type: 'select', index: 1 }, { type: 'input', digit: 2 },
      { type: 'select', index: 2 }, { type: 'input', digit: 4 },
      { type: 'input', digit: 3 }, // 4 becomes 3
      { type: 'select', index: 5 });
    expect(canUndo(typed)).toBe(true);
    expect(canRedo(typed)).toBe(false);

    const once = play(typed, { type: 'undo' });
    expect(once.values[2]).toBe(4);
    expect(once.selected).toBe(2);
    const all = play(once, { type: 'undo' }, { type: 'undo' });
    expect(all.values).toEqual(puzzle.cells);
    expect(canUndo(all)).toBe(false);
    expect(play(all, { type: 'undo' })).toBe(all); // nothing left to undo

    const back = play(all, { type: 'redo' }, { type: 'redo' }, { type: 'redo' });
    expect(back.values).toEqual(typed.values);
    expect(canRedo(back)).toBe(false);
  });

  it('take back pencil marks and Erase', () => {
    const s = play(started(),
      { type: 'select', index: 1 }, { type: 'togglePencil' }, { type: 'input', digit: 2 }, { type: 'input', digit: 3 },
      { type: 'togglePencil' }, { type: 'input', digit: 2 }, { type: 'erase' });
    expect(s.values[1]).toBe(0);
    const undone = play(s, { type: 'undo' });
    expect(undone.values[1]).toBe(2); // the erase
    const notes = play(undone, { type: 'undo' });
    expect(notes.values[1]).toBe(0);
    expect(notes.notes[1]).toEqual([2, 3, 0]); // the number, notes kept underneath
    expect(play(notes, { type: 'undo' }, { type: 'undo' }).notes[1]).toEqual([0, 0, 0]);
  });

  it('skip what is not a move: selecting, pencil mode, check, and keys that change nothing', () => {
    const s = play(started(),
      { type: 'select', index: 0 }, { type: 'input', digit: 3 }, // a given
      { type: 'select', index: 1 }, { type: 'erase' }, // already empty
      { type: 'togglePencil' }, { type: 'check' });
    expect(canUndo(s)).toBe(false);
  });

  it('forget what was undone once you make a new move', () => {
    const s = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'undo' }, { type: 'input', digit: 3 });
    expect(canRedo(s)).toBe(false);
    expect(s.undo).toHaveLength(1);
  });

  it('start over after Restart game and Show solution, which Resume game covers', () => {
    const typed = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 });
    expect(canUndo(play(typed, { type: 'restart' }))).toBe(false);
    expect(canUndo(play(typed, { type: 'showSolution' }))).toBe(false);
    expect(canUndo(play(typed, { type: 'generated', puzzle }))).toBe(false);
  });

  it('do not celebrate a redone last number again, and an undone one no longer counts as solved', () => {
    const solved = fillIn(started());
    const undone = play(solved, { type: 'undo' });
    expect(solvedByYou(undone)).toBe(false);
    const redone = play(undone, { type: 'redo' });
    expect(solvedByYou(redone)).toBe(true);
    expect(redone.status).toBe('Congratulations! You have solved the game!');
    expect(redone.celebrations).toBe(solved.celebrations);
  });
});

describe('opening a full game', () => {
  const solutionFound = { type: 'solutionFound', name: 'Test', solution: { solved: true, complexity: 'Easy', cells: solution, millis: 0 } } as const;
  const opened = (values: number[]) => play(initialState, { type: 'loaded', puzzle, values, notes: emptyNotes(16), status: '' }, solutionFound);

  it('takes a right one as solved, still editable, without celebrating it again', () => {
    const s = opened(solution);
    expect(solvedByYou(s)).toBe(true);
    expect(isEditable(s, 1)).toBe(true);
    const again = play(s, { type: 'select', index: 1 }, { type: 'erase' }, { type: 'input', digit: solution[1] });
    expect(solvedByYou(again)).toBe(true);
    expect(again.celebrations).toBe(0);
  });

  it('leaves one with mistakes to be checked, corrected and celebrated', () => {
    const s = opened(solution.map((v, i) => (i === 1 ? 3 : v)));
    expect(solvedByYou(s)).toBe(false);
    const checked = play(s, { type: 'check' });
    expect(checked.status).toBe('Mistakes are highlighted. You have 1 to go!');
    expect([...checked.mistakes]).toEqual([1]);
    const fixed = play(checked, { type: 'select', index: 1 }, { type: 'input', digit: solution[1] });
    expect(solvedByYou(fixed)).toBe(true);
    expect(fixed.celebrations).toBe(1);
  });
});

describe('the name in My games', () => {
  const kept = () => play(started(), { type: 'keptAs', name: 'Sunday' });

  it('stays with the game as you play, restart and resume it', () => {
    const s = play(kept(), { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'restart' }, { type: 'resume' });
    expect(s.keptAs).toBe('Sunday');
  });

  it('comes from the saved game that was opened, not from a file', () => {
    const loaded = { type: 'loaded', puzzle, values: puzzle.cells, notes: emptyNotes(16), status: '' } as const;
    expect(play(started(), { ...loaded, keptAs: 'Sunday' }).keptAs).toBe('Sunday');
    expect(play(kept(), loaded).keptAs).toBeNull();
  });

  it('is forgotten with a new puzzle', () => {
    expect(play(kept(), { type: 'generated', puzzle }).keptAs).toBeNull();
  });

  it('comes back with the game from last time, if it was remembered', () => {
    const last = JSON.parse(JSON.stringify(snapshot(kept())));
    expect(play(initialState, { type: 'restored', snapshot: last }).keptAs).toBe('Sunday');
    delete last.keptAs;
    expect(play(initialState, { type: 'restored', snapshot: last }).keptAs).toBeNull();
  });
});

describe('a puzzle is celebrated once', () => {
  const solutionFound = { type: 'solutionFound', name: 'Test', solution: { solved: true, complexity: 'Easy', cells: solution, millis: 0 } } as const;
  /** Takes out the number at 14 (yours) and types it again. */
  const again = (s: GameState) => play(s, { type: 'select', index: 14 }, { type: 'erase' }, { type: 'input', digit: solution[14] });

  it('not again when a number is erased and typed again', () => {
    const s = again(fillIn(started()));
    expect(solvedByYou(s)).toBe(true);
    expect(s.celebrations).toBe(1);
  });

  it('again when it is solved from the start after Restart game', () => {
    const s = fillIn(play(fillIn(started()), { type: 'restart' }));
    expect(solvedByYou(s)).toBe(true);
    expect(s.celebrations).toBe(2);
  });

  it('not again when Resume game brings the solved game back', () => {
    const solved = fillIn(started());
    expect(again(play(solved, { type: 'restart' }, { type: 'resume' })).celebrations).toBe(1);
    const unsolved = play(solved, { type: 'undo' }, { type: 'showSolution' }, { type: 'restart' }, { type: 'resume' }, { type: 'select', index: solved.undo.at(-1)!.index });
    const s = play(unsolved, { type: 'input', digit: solution[unsolved.selected!] });
    expect(solvedByYou(s)).toBe(true);
    expect(s.celebrations).toBe(1);
  });

  it('not again after the page is opened again, solved or with a number taken out', () => {
    const solved = fillIn(started());
    for (const left of [solved, play(solved, { type: 'undo' })]) {
      const kept = JSON.parse(JSON.stringify(snapshot(left)));
      const s = again(fillIn(play(initialState, { type: 'restored', snapshot: kept }, solutionFound)));
      expect(solvedByYou(s)).toBe(true);
      expect(s.celebrations).toBe(0);
    }
  });

  it('not again for a solved game kept by a version that did not remember it', () => {
    const { celebrated: _, ...kept } = snapshot(fillIn(started()))!;
    expect(again(play(initialState, { type: 'restored', snapshot: kept }, solutionFound)).celebrations).toBe(0);
  });

  it('for each new puzzle', () => {
    const next = play(fillIn(started()), { type: 'generated', puzzle }, solutionFound);
    expect(next.celebrations).toBe(0);
    expect(fillIn(next).celebrations).toBe(1);
  });
});

describe('show solution and restart', () => {
  it('shows the solution and locks the board', () => {
    const s = play(started(), { type: 'showSolution' }, { type: 'select', index: 1 }, { type: 'input', digit: 3 });
    expect(s.values).toEqual(solution);
    expect(s.solutionShown).toBe(true);
    expect(s.status).toBe("'Test' solution shown.");
    expect(play(s, { type: 'check' }).status).toBe('The game is solved.');
  });

  it('restarts with only the given cells', () => {
    const s = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'showSolution' }, { type: 'restart' });
    expect(s.values).toEqual(puzzle.cells);
    expect(s.solutionShown).toBe(false);
    expect(s.status).toBe('Game restarted. Empty cells: 10');
  });
});

describe('pencil marks', () => {
  it('toggles notes in three slots, the oldest making room', () => {
    expect(toggleNote([0, 0, 0], 2)).toEqual([2, 0, 0]);
    expect(toggleNote([2, 0, 0], 4)).toEqual([2, 4, 0]);
    expect(toggleNote([2, 4, 0], 2)).toEqual([4, 0, 0]);
    expect(toggleNote([2, 4, 3], 1)).toEqual([4, 3, 1]);
  });

  it('puts digits into the notes in pencil mode', () => {
    const s = play(started(), { type: 'togglePencil' }, { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'input', digit: 3 });
    expect(s.values[1]).toBe(0);
    expect(s.notes[1]).toEqual([2, 3, 0]);
    expect(visibleNotes(s, 1)).toEqual([2, 3]);
  });

  it('hides notes while the cell has a digit, and shows them again when it is erased', () => {
    let s = play(started(), { type: 'togglePencil' }, { type: 'select', index: 1 }, { type: 'input', digit: 2 },
      { type: 'togglePencil' }, { type: 'input', digit: 3 });
    expect(visibleNotes(s, 1)).toEqual([]);
    s = play(s, { type: 'erase' });
    expect(s.values[1]).toBe(0);
    expect(visibleNotes(s, 1)).toEqual([2]);
  });

  it('erases the notes of an empty cell', () => {
    const s = play(started(), { type: 'togglePencil' }, { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'erase' });
    expect(s.notes[1]).toEqual([0, 0, 0]);
  });

  it('keeps notes off given cells', () => {
    const s = play(started(), { type: 'togglePencil' }, { type: 'select', index: 0 }, { type: 'input', digit: 2 });
    expect(s.notes[0]).toEqual([0, 0, 0]);
    expect(s.values[0]).toBe(1);
  });

  it('replaces a number of yours with the note', () => {
    const numbered = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'togglePencil' });
    const s = play(numbered, { type: 'input', digit: 3 });
    expect(s.values[1]).toBe(0);
    expect(visibleNotes(s, 1)).toEqual([3]);
  });

  it('keeps a note the cell already had when its number gives way to it', () => {
    const s = play(started(), { type: 'select', index: 1 }, { type: 'togglePencil' }, { type: 'input', digit: 3 },
      { type: 'togglePencil' }, { type: 'input', digit: 2 }, { type: 'togglePencil' }, { type: 'input', digit: 3 });
    expect(s.values[1]).toBe(0);
    expect(visibleNotes(s, 1)).toEqual([3]);
  });

  it('clears the wrong mark of a number that gives way to a note', () => {
    const wrong = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 3 }, { type: 'check' });
    expect(wrong.mistakes.has(1)).toBe(true);
    expect(play(wrong, { type: 'togglePencil' }, { type: 'input', digit: 2 }).mistakes.has(1)).toBe(false);
  });

  it('clears notes on Restart and Show solution, as the desktop game does', () => {
    const noted = play(started(), { type: 'togglePencil' }, { type: 'select', index: 1 }, { type: 'input', digit: 2 });
    expect(play(noted, { type: 'restart' }).notes[1]).toEqual([0, 0, 0]);
    expect(play(noted, { type: 'showSolution' }).notes[1]).toEqual([0, 0, 0]);
  });
});

describe('typing two-digit numbers', () => {
  it('enters 1 to 9 at once on a 9×9 board', () => {
    expect(typeDigit(null, 1, 9)).toEqual({ enter: 1, pending: null });
    expect(typeDigit(null, 9, 9)).toEqual({ enter: 9, pending: null });
  });

  it('waits after a 1 on a 16×16 board', () => {
    expect(typeDigit(null, 1, 16)).toEqual({ enter: null, pending: 1 });
    expect(typeDigit(1, 6, 16)).toEqual({ enter: 16, pending: null });
    expect(typeDigit(null, 2, 16)).toEqual({ enter: 2, pending: null });
  });

  it('starts over when the two digits are not a number on the board', () => {
    expect(typeDigit(1, 7, 16)).toEqual({ enter: 7, pending: null });
    expect(typeDigit(2, 6, 25)).toEqual({ enter: 6, pending: null });
    expect(typeDigit(2, 5, 25)).toEqual({ enter: 25, pending: null });
  });

  it('ignores a lone 0', () => {
    expect(typeDigit(null, 0, 16)).toEqual({ enter: null, pending: null });
    expect(typeDigit(1, 0, 16)).toEqual({ enter: 10, pending: null });
  });
});

describe('resume game', () => {
  // Cell 1 is empty in the puzzle; its answer is 2.
  const inProgress = () => play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 },
    { type: 'select', index: 2 }, { type: 'togglePencil' }, { type: 'input', digit: 3 }, { type: 'togglePencil' });

  it('is not there before Restart or Show solution', () => {
    expect(canResume(inProgress())).toBe(false);
  });

  it('brings the game back after Restart', () => {
    const before = inProgress();
    const restarted = play(before, { type: 'restart' });
    expect(canResume(restarted)).toBe(true);
    const resumed = play(restarted, { type: 'resume' });
    expect(resumed.values).toEqual(before.values);
    expect(resumed.notes).toEqual(before.notes);
    expect(resumed.status).toBe(`The game in progress is shown. Empty cells: ${before.values.filter((v) => v === 0).length}`);
    expect(canResume(resumed)).toBe(false);
  });

  it('brings the game back after Show solution, also after a Restart in between', () => {
    const before = inProgress();
    const solved = play(before, { type: 'showSolution' });
    expect(canResume(solved)).toBe(true);
    expect(play(solved, { type: 'resume' }).values).toEqual(before.values);
    const restarted = play(solved, { type: 'restart' });
    expect(play(restarted, { type: 'resume' }).values).toEqual(before.values);
  });

  it('keeps the backup when Restart is pressed twice', () => {
    const before = inProgress();
    const twice = play(before, { type: 'restart' }, { type: 'restart' });
    expect(play(twice, { type: 'resume' }).values).toEqual(before.values);
  });

  it('is gone once you play on from the initial board', () => {
    const s = play(inProgress(), { type: 'restart' }, { type: 'select', index: 1 }, { type: 'input', digit: 2 });
    expect(canResume(s)).toBe(false);
  });

  it('is gone with a new puzzle', () => {
    const s = play(inProgress(), { type: 'restart' }, { type: 'generated', puzzle });
    expect(canResume(s)).toBe(false);
  });
});

describe('coming back to the game', () => {
  it('restores the game where you left it', () => {
    const before = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'restart' });
    const restored = gameReducer(initialState, { type: 'restored', snapshot: snapshot(before)! });
    expect(restored.values).toEqual(before.values);
    expect(restored.backup).toEqual(before.backup);
    expect(canResume(restored)).toBe(true);
    expect(restored.status).toBe("'Test' is back where you left it. Empty cells: 10");
  });
});

describe('a puzzle typed in', () => {
  const empty = () => gameReducer(initialState, {
    type: 'loaded',
    puzzle: { name: 'New Empty Board', box: { width: 2, height: 2 }, cells: new Array(16).fill(0), emptyCells: 16, millis: 0 },
    values: new Array(16).fill(0),
    notes: Array.from({ length: 16 }, () => [0, 0, 0]),
    status: "'New Empty Board' has been created.",
  });
  // The test puzzle's givens, typed in by hand.
  const typed = () => play(empty(), ...puzzle.cells.flatMap((v, index) =>
    v ? [{ type: 'select' as const, index }, { type: 'input' as const, digit: v }] : []));

  it('starts with every cell editable and nothing to check', () => {
    const s = empty();
    expect(isEditable(s, 0)).toBe(true);
    expect(hasGivens(s)).toBe(false);
    expect(canSetInitial(s)).toBe(false); // nothing typed yet
    expect(play(s, { type: 'check' })).toBe(s);
    expect(play(s, { type: 'restart' })).toBe(s);
  });

  it('becomes the puzzle with Set as initial board', () => {
    const s = typed();
    expect(canSetInitial(s)).toBe(true);
    const set = play(s, { type: 'setInitial', solution });
    expect(set.puzzle!.cells).toEqual(puzzle.cells);
    expect(isEditable(set, 0)).toBe(false);
    expect(set.solution).toEqual(solution);
    expect(set.status).toBe('The initial board has been set. Empty cells: 10');
    expect(canSetInitial(set)).toBe(false);
    expect(canClearInitial(set)).toBe(true);
  });

  it('gives its cells back with Clear initial board, keeping the digits', () => {
    const set = play(typed(), { type: 'setInitial', solution }, { type: 'select', index: 1 }, { type: 'input', digit: 2 });
    const cleared = play(set, { type: 'clearInitial' });
    expect(cleared.values).toEqual(set.values);
    expect(hasGivens(cleared)).toBe(false);
    expect(isEditable(cleared, 0)).toBe(true);
    expect(cleared.solution).toBeNull();
    expect(cleared.status).toBe('The initial board has been cleared.');
  });

  it('takes a board the solver cannot finish, and says so on Check progress', () => {
    const set = play(typed(), { type: 'setInitial', solution: null });
    expect(hasGivens(set)).toBe(true);
    expect(play(set, { type: 'check' }).status).toBe("'New Empty Board' has no single solution the solver can find.");
  });

  it('cannot clear the initial board of a full board', () => {
    expect(canClearInitial(play(started(), { type: 'showSolution' }))).toBe(false);
  });
});

describe('unsaved changes', () => {
  it('has none right after a puzzle is generated or opened', () => {
    expect(hasUnsavedChanges(started())).toBe(false);
    expect(hasUnsavedChanges(initialState)).toBe(false);
  });

  it('has some after an entry or a note, and none once that is undone', () => {
    const entered = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 });
    expect(hasUnsavedChanges(entered)).toBe(true);
    expect(hasUnsavedChanges(play(entered, { type: 'erase' }))).toBe(false);
    const noted = play(started(), { type: 'select', index: 1 }, { type: 'togglePencil' }, { type: 'input', digit: 2 });
    expect(hasUnsavedChanges(noted)).toBe(true);
  });

  it('has none once saved', () => {
    const entered = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'markSaved' });
    expect(hasUnsavedChanges(entered)).toBe(false);
  });

  it('counts the game kept for Resume after Restart', () => {
    const entered = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 });
    expect(hasUnsavedChanges(play(entered, { type: 'restart' }))).toBe(true);
    expect(hasUnsavedChanges(play(entered, { type: 'showSolution' }, { type: 'restart' }))).toBe(true);
  });

  it('has none after Restart of a game without progress, or of a saved one', () => {
    expect(hasUnsavedChanges(play(started(), { type: 'restart' }))).toBe(false);
    const saved = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 }, { type: 'markSaved' });
    const restarted = play(saved, { type: 'restart' });
    expect(hasUnsavedChanges(restarted)).toBe(true); // the screen differs from the saved game
    expect(hasUnsavedChanges(play(restarted, { type: 'resume' }))).toBe(false);
  });

  it('counts showing the solution as a change, as the desktop game does', () => {
    expect(hasUnsavedChanges(play(started(), { type: 'showSolution' }))).toBe(true);
  });

  it('comes back with the game from last time', () => {
    const entered = play(started(), { type: 'select', index: 1 }, { type: 'input', digit: 2 });
    const restored = gameReducer(initialState, { type: 'restored', snapshot: snapshot(entered)! });
    expect(hasUnsavedChanges(restored)).toBe(true);
    const savedThenRestored = gameReducer(initialState, { type: 'restored', snapshot: snapshot(play(entered, { type: 'markSaved' }))! });
    expect(hasUnsavedChanges(savedThenRestored)).toBe(false);
  });
});
