---
title: How the Sudoku Changelog Was Built
author: Gustavo L. Cavallin
co-authored-by: Claude Opus 5.5 <noreply@anthropic.com>
created: 2026-11-05
related: ../CHANGELOG.md
---

# How the Changelog Was Built

[CHANGELOG.md](../CHANGELOG.md) was written in November 2026, long after the
code, from old archives and the code itself. These notes record the sources,
the method and the judgement calls, so the history can be checked or redone.

## Sources

1. **Version archives** in the author's `_Zips` folder, next to the project folder
   (not part of this repository):
   25 Sudoku archives (24 `.zip`, 1 `.rar`), from `SudokuSolver.zip`
   (2006-07-13) to `Sudoku_v8.5.zip` (zipped 2022-02-10).
2. **Version constants** in the code: `VERSION` in the runner/solver
   (1.1–5.5), then `Sudoku.VERSION` and `Sudoku.VERSION_DATE` (5.5 on).
   `Solver.VERSION` is a separate solver version from 6.0 on (5.5, then 6.0
   in app version 6.5).
3. **The author's version history**, kept as commented-out `VERSION_DATE`
   lines in `Sudoku.java` (6.0 through 8.5.1).
4. **`Date:` lines in each class's Javadoc header**, used for the class list
   in the first git commit.
5. **The current code** (8.5.1), compared against the 8.5 archive.

## Method

1. Extracted each archive into its own temporary folder.
2. Collected each version's Java sources into one tree per version. The
   package `sudokusolver` (1.0–1.5) was mapped to `sudoku` so the 1.6 rename
   didn't show up as every file changing.
3. Diffed consecutive versions, ignoring whitespace.
4. Read the diffs (split across four parallel reviewers by era) and wrote
   notes per version: Added / Changed / Fixed / Removed, focused on what the
   program could do and notable design changes, not small refactors.
5. Merged everything into `CHANGELOG.md`, newest first, loosely following
   [Keep a Changelog](https://keepachangelog.com/).

## Dates

- Where the code has a `VERSION_DATE`, that date is used (5.5 and later).
- Otherwise the archive's file date is used (1.0–5.3.1).
- The 8.1 archive was zipped in 2019 and the 8.5 one in 2022, but the code's
  own dates (2016-01-19 and 2018-10-12) are used.
- 6.1's code says 2014-11-08; its archive is dated a day later.

## Gaps and judgement calls

- **No archives for 1.2, 5.2, 5.4 or 8.3.** The changelog skips 1.2, 5.2 and
  5.4. 8.3 is reconstructed: the 8.1 → 8.5 diff was split using the author's
  8.3 note, so some items under 8.5 may really be from 8.3.
- **The 8.5 archive** also contains a copy of version 3.0 under
  `Sudoku_Resources/`. It was left out of the comparison.
- **Run scripts and config in the 8.5 archive** (JDK 1.8.0_231 path,
  `dist/runSudoku.bat`, Tahoma/antialiasing flags) may date from after 8.5,
  since it was zipped in 2022. They were left out of the changelog.
- **Two jars inside the 3.0 and 5.0 archives** couldn't be extracted (an
  unsupported compression method). Only compiled output, so nothing was lost.
- **`Sudoku_Output.zip`** (2008) holds only two Word documents of solver
  output, no code, so it isn't a version.
- **4.0 and 5.0** share the same date (2009-02-21).
- **Scratch Swing classes** (`DialogTesting`, `MyJOptionPane`,
  `OptionPaneMultiple`) first appear in 6.0 and look like prototypes for the
  New Board dialog. They were left out until 8.5.1, where they became tests.
- Items marked *(likely)* in the changelog are inferences, not certainties.

## Undated classes

`InsertResult` and `BoardTest` have no `Date:` line in their header.
`InsertResult` first appears in 8.5 (as the enum that replaced `TreeManager`'s
result codes); `BoardTest` first appears in 8.5.1.

## Redoing it

To check an entry, extract the two archives around it and diff their `src`
folders, for example:

```bash
diff -ruN -w "Sudoku_v8.0/Sudoku/src" "Sudoku_v8.1/Sudoku/src"
```

For versions before 1.6, rename the `sudokusolver` package folder to `sudoku`
first.
