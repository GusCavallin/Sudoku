---
title: Sudoku Changelog
author: Gustavo L. Cavallin
co-authored-by: Claude Opus 5.5 <noreply@anthropic.com>
created: 2026-11-05
covers: 1.0 (2006-07-13) to 8.13.1 (2026-12-23)
sources: _Zips version archives, VERSION constants and code comments
---

# Changelog

All notable changes to the Sudoku project (solver, board generator and Swing game).

This history was rebuilt in 2026 from the version archives in `_Zips`, the
`VERSION` / `VERSION_DATE` constants and the author's comments in the code.
Dates come from `VERSION_DATE` where it exists, otherwise from the archive's
file date. There are no archives for 1.2, 5.2 or 5.4; 8.3 has no archive
either, so its entry is reconstructed from the author's version notes and the
8.1 → 8.5 diff. Items marked *(likely)* are inferred rather than certain.
See [docs/CHANGELOG-NOTES.md](docs/CHANGELOG-NOTES.md) for sources, method
and judgement calls.

Format loosely follows [Keep a Changelog](https://keepachangelog.com/).

## [8.13.1] - 2026-12-23
A fix for opening finished games in the browser version. The desktop game is unchanged.

### Fixed
- A game with every cell filled in opened locked, as if its solution had been shown, whether it was right or not: mistakes in it could not be corrected, and Check progress said "The game is solved.". Now it is compared with the solution. A right one opens as solved, can still be edited, offers the next puzzle, and is not celebrated again; one with mistakes can be checked, corrected and solved. A full board file that breaks the rules says so on Check progress.

## [8.13.0] - 2026-12-23
A Congratulations dialog, shown once per puzzle, and separate Open game and Save game dialogs that remember which saved game you are playing, in the browser version. The desktop game is unchanged.

### Added
- When a puzzle is solved, a Congratulations dialog opens over the board along with the confetti, with New random puzzle and New puzzle… buttons and a small link to support the game on Ko-fi. Closing it goes back to the finished board. No button has the focus when it opens, so a key pressed right after the last number does not start another puzzle.
- The heart on the Ko-fi link, there and in About, beats a few times when the dialog opens, and while you point at it. It stays still for people who ask their system for less motion.
- The game remembers which saved game you are playing, also after a rename and when the page is opened again. That game is marked "playing now" in the lists, and saving suggests its name. Before, saving always suggested the puzzle's own name, so replacing a game saved under another name meant typing that name again.
- Ctrl+S (Cmd+S on a Mac) opens Save game.

### Changed
- My games is now two dialogs in the Puzzle menu. **Open game…** opens, renames and deletes the games kept in the browser. **Save game…** keeps the game on screen there: clicking a game there puts its name in the box, to replace it, and never opens it. Replacing a game other than the one you are playing asks "Really replace?".
- A puzzle is celebrated only the first time it is solved: undoing and redoing the last number, or erasing and typing it again, does not bring the confetti back, also after the page is opened again. Restart game lets it be celebrated again.

## [8.12.0] - 2026-12-15
Choose how much Check progress helps, from showing the mistakes to no checking at all, in the browser version. The desktop game is unchanged.

### Changed
- The "Check progress shows the mistakes" checkbox is now a Check progress choice in Settings ▸ Playing: **Shows the mistakes** (highlights them and counts the cells left), **Only says if there are mistakes** (the new default), or **Off: no checking**, which hides Check progress from the buttons under the board and from the Play menu. A checkbox saved by 8.10.0 or 8.11.0 carries over: ticked is Shows the mistakes, unticked is Only says if there are mistakes. Show solution and the congratulations for a solved puzzle stay in every choice.
- In Settings, a long choice goes under its label on a narrow screen instead of past the dialog's edge.

## [8.11.0] - 2026-12-15
A steadier layout while you play, and My games that is easier to use with many games, in the browser version. The desktop game is unchanged.

### Added
- My games can rename a game: its pencil icon turns the name into a text box, and Rename (enabled once the name has changed) or Enter keeps the new name, while Cancel or Escape leaves it as it was. A name another game already has is refused. The game keeps its date and its place in the list.
- When My games has more games than fit, a box above the list finds them by name: every word typed must be in the name, in any order and ignoring case ("sunday #3" finds "Sunday 25x25 #30"). Escape clears it. The dialog keeps its size and place while you type.

### Changed
- In My games, clicking a game's name or date opens it, and Rename and Delete are small pencil and trash icons with tooltips, instead of Open, Rename and Delete buttons that left little room for the name. Delete still asks "Really delete?".
- The status line is under the board, above the number pad, and always two lines tall, so the buttons below do not move when the message gets longer or shorter.
- Once a puzzle is solved, New random puzzle and New puzzle… cover only the number buttons; the Undo, Redo, Erase and Pencil row and the buttons below stay where they were.

## [8.10.0] - 2026-12-15
Undo and redo, confetti for a solved puzzle, and a choice to keep mistakes hidden, in the browser version. The desktop game is unchanged.

### Added
- Undo and redo, with Ctrl+Z and Ctrl+Shift+Z (or Ctrl+Y; Cmd on a Mac) and with Undo and Redo buttons. A move is a number typed or erased, or a pencil mark added or removed; undoing one selects its cell. Restart game, Show solution, setting or clearing the initial board, and a new or opened game start the history over (Resume game still brings a game back after Restart or Show solution).
- A row of Undo, Redo, Erase and Pencil buttons under the number buttons, for every board size. Erase and Pencil were at the end of the digits before.
- The puzzle tells you when you solve it, without Check progress: when the last number goes in and the board matches the solution, confetti falls over the page (no sound, and none for people who ask their system for less motion) and the status line says "Congratulations! You have solved the game!". Show solution is not celebrated, and neither is a solved game that comes back when the page opens again.
- Once a puzzle is solved, New random puzzle and New puzzle… buttons take the number pad's place. They do not ask about ignoring changes, since the puzzle is done.
- A setting, "Check progress shows the mistakes", on by default. When it is off, Check progress only says "Some numbers are wrong. Keep looking!": it does not highlight them or say how many are left to go, which would tell how many are wrong.

## [8.9.0] - 2026-12-14
Menus named Puzzle and Play, and a tidier browser version: the new-puzzle choices are in the Puzzle menu, and dialogs open over the board.

### Changed
- Check progress says "Nothing to check yet. You have 57 to go!" when no number has been entered besides the givens (pencil notes do not count), instead of "No mistakes here", in the desktop game and in the browser.
- The menus are named after what you do: **Puzzle** (new puzzles, my games, opening and saving; was File) and **Play** (check, show the solution, restart, resume, initial board; was Game), in the desktop game and in the browser. On the desktop, Alt+U opens Puzzle and Alt+Y opens Play.
- The browser version's new-puzzle choices are no longer above the board. Puzzle ▸ New random puzzle starts one at once, at the size and difficulty last chosen; Puzzle ▸ New puzzle… asks for the size, the difficulty and a seed (Generate picks a random seed when it is left empty, and Empty board starts an empty board of that size); Puzzle ▸ Empty board starts an empty one. The file items say what they do (Open from a file…, Save board to a file, Save game to a file).
- The browser version's dialogs open over the middle of the board, inside the window, instead of in the middle of the window, where in a tall window they landed over the bottom of the board. Each has a × at the top right that closes it without doing anything (in a question, it answers No).
- The desktop game remembers the folders where a board and a game were last opened or saved, also after it is closed (in the user's Java preferences). Before, it forgot them when it closed. A folder that no longer exists falls back to the default folder.
- GitHub Pages is published when a release tag (such as `v8.8.0`) is pushed, instead of on every push to `main`, which is still built and tested. The tag must match the web app's version.

## [8.8.0] - 2026-12-10
Boards of every size generate, up to 25×25.

### Fixed
- Generating a board could fail with "no more open cells", and on large boards it nearly always did: no 20×20 or 25×25 board could be generated, and 86% of 16×16 seeds failed (random boards retried with other seeds, mostly in vain). Adding random clues could place one that still looked possible but left the board with no solution, and every clue after it failed. When that happens, the generator now starts again and takes its clues from a random complete solution, so it cannot get stuck. Every seed that made a puzzle before still makes exactly the same puzzle; seeds that failed now make one. A 20×20 board takes about 10 seconds on the desktop and half a minute in the browser; a 25×25 board about a minute on the desktop and one or two in the browser.

### Added
- The browser version's About shows the license (PolyForm Noncommercial 1.0.0, linked) and the copyright notice.
- The browser version has a Stop button while a board is generated, and its status line says what to expect for large boards. A random board tries 10 seeds at most instead of 25.
- `RandomSolution`, a random complete solution for the generator to fall back on, and tests that pin 198 puzzles from 8.7.0 cell by cell (`baseline-8.7.0.txt`). The 20×20 and 25×25 tests are tagged `slow` and run with `mvn test -DexcludedGroups= -Dgroups=slow`.

### Changed
- The author is named Gustavo L. Cavallin throughout: the `@author` tags in the code, the license's Required Notice, the README and the Maven developer name, as the About boxes already did.
- The browser version no longer shows "Puzzles and solutions by the game's own Java engine" under the board; About still says which engine runs.

## [8.7.0] - 2026-12-10
Sudoku in the browser: <https://guscavallin.github.io/Sudoku/>, installable and offline.

### Added
- `web` module: the solver and generator compiled by TeaVM to WebAssembly and JavaScript, with a test page that generates and solves puzzles in a Web Worker. It gives exactly the same puzzles and solutions as the desktop game.
- `web/app`: the game in the browser (React + TypeScript), published at <https://guscavallin.github.io/Sudoku/>. Puzzles and solutions come from the Java engine in a Web Worker (WebAssembly, or JavaScript in older browsers). It has the desktop game's features:
  - generate puzzles of any size, or type one in on an empty board and *Set as initial board* (and *Clear initial board*);
  - play with the keyboard or an on-screen number pad, with pencil marks (three per cell, as the desktop game);
  - *Check progress*, *Show solution*, *Restart game* and *Resume game*;
  - open and save board (`.xml`) and game (`.gxml`) files, read and written exactly as the desktop game does;
  - games kept in the browser (*My games*), and the game on screen comes back when the page opens again;
  - settings like `conf/sudoku.config`'s, and its confirmations, asked only when there are unsaved changes.
- Pencil marks in the browser are quicker to use:
  - switch pencil mode with the Pencil key, P or Space, or by right-clicking (or pressing and holding) a cell; the selected cell's ring is dashed in pencil mode;
  - in pencil mode, a digit on a cell holding your number replaces the number with that note;
  - each of the three notes keeps its place in the cell (left, middle, right), so adding one does not move the others;
  - on boards up to 9×9 the digits, Erase and Pencil share one row; every button has a tooltip.
- The browser version installs as an app (manifest and icons), plays offline after the first visit, engines included, and offers to reload when a new version is out (a service worker made by the build).
- GitHub Actions builds and tests the Java game and the web app on every push and pull request, and publishes the web app to GitHub Pages when `main` changes.

### Changed
- The build is split into three Maven modules: `core` (model, solver, generator, utilities), `swing` (the desktop game and its files) and `web`. The runnable jar is now `swing/target/sudoku-<version>.jar`, still a single jar with everything inside; `Sudoku.bat` and `mvn compile exec:java` work as before.
- The box size is now `QuadrantDimension`, an immutable record in `sudoku.model`, instead of `java.awt.Dimension`. The solver, generator and model no longer depend on AWT, which also lets them compile for the browser with TeaVM. Board and game files are unchanged.
- Board generation uses `JavaRandom`, an exact copy of the JDK's `java.util.Random` algorithm, so a seed makes the same puzzle on every platform (TeaVM's `Random` gives other numbers). Every seed still makes the same puzzle as before.
- The Swing helpers moved out of `sudoku.utils`: `setDefaultFont` and `getDarkerColor` are now in `sudoku.ui.SwingUtils`, and `IntTextField` is in `sudoku.ui`. The model, solver, generator and utilities no longer use Swing or AWT at all.
- The solver no longer writes files. `Solver` and `MatrixSimplifier` take a `SolutionStepListener`, which receives the board after each round of logic rules; *Save step-by-step solution* passes `sudoku.ui.StepByStepFiles`, which writes the same `stepByStep/<name> (<steps>).xml` files as before.

### Fixed
- *Save step-by-step solution* now shows an error if a file cannot be written, instead of only printing it to the console.
- `RandomGenerator` kept its state in `static` fields shared by every instance, so two generations running at the same time could disturb each other's numbers. Each instance now has its own state.
- A board or game file with a box size below 1×1 is refused with a clear error.

## [8.6.1] - 2026-11-05
No more needless "ignore current changes" prompts.

### Fixed
- Quit, Generate random board, Clear initial board, Restart game and Show solution asked "Are you sure… (and ignore current changes)?" every time, even right after saving. They now ask only when the game on screen differs from the last one saved, opened, created or generated. The `sudoku.confirm_*` settings still turn each prompt off completely.
- After *Save board as...*, pencil marks still count as unsaved, because board files do not store them.

### Added
- `Game.hasSameContentAs()` compares initial board, current board and pencil marks, ignoring board names. 8 new tests (82 in total).

## [8.6.0] - 2026-11-05
Builds with Maven, runs on current Java versions, and has automated tests. Requires Java 21 or later.

### Added
- Maven build (`pom.xml`). `mvn clean package` produces a runnable `target/sudoku-<version>.jar` (`java -jar`), built for Java 21.
- 74 JUnit 5 tests (`mvn test`, about 4 seconds): every saved puzzle solves to its saved solution with the expected difficulty, generator and clue-reduction results for known seeds, board basics, and file format compatibility. Test boards live in `src/test/resources`.
- `README.md` with build and run instructions, the menus, all settings and how the solver works.
- `Sudoku.bat` starts the built game on Windows with a double-click, without a console window. It checks for Java 21+ and the jar first.
- `mvn compile exec:java` runs the game from the sources.
- `LICENSE`: the project is licensed under the PolyForm Noncommercial License 1.0.0.
- `sudoku.io.SudokuXmlFormat` reads and writes board (`.xml`) and game (`.gxml`) files with the JDK's built-in XML parser. It keeps the same file format, including pre-2006 `sudokusolver.model.Board` files, so all existing files open, and old versions can open new ones. DTDs and external entities are disabled when reading.
- `Game` constructor taking initial board, current board and auxiliary cells, plus getters.

### Changed
- Sources moved to Maven's layout: `src/main/java` and `src/test/java`.
- Callers use `SudokuXmlFormat` instead of `store()` / `load()` on the board and game classes.
- `AbstractBoard.quadrantDimension` and `Board.board` are now `final`.
- The test programs became JUnit tests: `SolverTest` moved to `sudoku.solver`, `GeneratorTest` became `BoardGeneratorTest`, and the three interactive Swing dialog programs became `DialogDemo`, `MyJOptionPaneDemo` and `OptionPaneMultipleDemo`.
- IntelliJ now builds the project from `pom.xml`.

### Fixed
- Saving and loading boards and games crashed on Java 17 and later, because XStream 1.1.2 reaches into private JDK classes.
- Boards saved before `hashCode` was added to the file loaded with a hash of 0. It is now calculated when the board is read.

### Removed
- XStream 1.1.2. The project has no external dependencies.
- `AbstractBoard.store()` / `load()` and `Game.store()` / `load()`.
- The hand-made build: `bin/generateSudokuJar.bat`, `bin/runSudokuClasses.bat`, `resources/manifest.mf`, and the old IntelliJ files `Sudoku.ipr`, `Sudoku.iml` and `.idea/modules.xml`.

## [8.5.1] - 2022-02-01
Cleanup to remove compiler warnings, and tests reorganized.

### Added
- `sudoku.font_size` property. The font size was hard-coded (24) before.
- Built-in defaults for `sudoku.quadrant_dimension.width/height`.
- `ReductionsEvaluator` accepts a random seed, so `GeneratorTest` can run the generator with specific seeds.
- `Solver.getNumberOfSteps()`.
- New `SolverTest` and `BoardTest`.

### Changed
- Test classes renamed to the `*Test` convention: `TestGame` → `GeneratorTest`, `TestReductionsEvaluator` → `ReductionsEvaluatorTest`, `DialogTesting` → `DialogTest`, and the `MyJOptionPane` / `OptionPaneMultiple` prototypes moved to `test/` as `*Test`.
- `BoardGenerator` no longer resets the complexity to `SOLUTION_NOT_FOUND` when a step fails; it keeps the last complexity.
- Code modernized: generics with the diamond operator, `final` fields, try-with-resources, typed `JComboBox<Integer>`.
- `Matrix` methods renamed for clarity (`setFullCell3D` → `setCellAsFull3D`, `setBlockedCell3D` → `setCell3DAsBlocked`).
- Javadoc headers unified to `@author Gustavo Cavallin` with a `Date:` line. Typos fixed ("Sodoku" → "Sudoku").

## [8.5] - 2018-10-12
Remembered folders and built-in default settings.

### Added
- The app remembers the last folder used, separately for boards and games. `sudoku.default_game_path` is used only until one is set.
- Built-in defaults for all settings, so no property file is needed.
- `sudoku.confirm_restart_game` and `sudoku.confirm_clear_initial_board` properties, and a confirmation for *Clear initial board*.
- The version is written to the log at start-up.

### Changed
- `Generator` renamed to `BoardGenerator` and `Evaluator` to `ReductionsEvaluator`. `TreeManager` result codes became the `InsertResult` enum.
- `BoardGenerator` solves both the full and the reduced board and logs a warning if their solutions differ.
- Properties renamed: `retry_on_generate_error` → `retry_on_generation_error`, `confirm_show_initial_board` → `confirm_restart_game`.
- Tests moved to a separate `test/` source folder. Java 8 syntax (lambdas, switch on strings). Font size 30 → 24. Some of this may date from 8.3.

### Fixed
- The generator's debug board capture could fire even when turned off.

## [8.3] - 2018-09-20
Menu and controller fixes. *(Reconstructed; no archive.)*

### Fixed
- *Set as initial board* after *Show solution* now shows the new initial board.
- *Restart game* no longer saves the shown solution as the game in progress.
- Conflicting menu shortcuts: Alt+S and Alt+H were each assigned twice. Restart is now Alt+E, Check progress Alt+P and Show solution Alt+X.
- *Clear initial board* is disabled on a full board.

### Changed
- Menu labels use sentence case ("Restart game", "Save game in progress as...").
- Clearer status and dialog messages, for example ones that include the file name and empty-cell count.

## [8.1] - 2016-01-19
Default game folder and Save Board.

### Added
- `sudoku.default_game_path` property: every open and save dialog starts there.
- *Save Board As...* (Alt+A) is back, for saving just the board as `.xml`.
- A notes text area at the bottom of the window (not saved).

### Changed
- Property handling moved into a new `SudokuProperties` class.
- Font size 42 → 30 (42 suits a 4K display, 30 a 2048×1152 one).

## [8.0] - 2014-11-21
Games can be saved and resumed.

### Added
- `Game` class: initial board, current board and auxiliary cells, saved as XML in `*.gxml` files.
- *Open Game...* (Alt+O) and *Save Game As...* (Alt+S).
- *Resume Game* brings back the game in progress after *Show Solution* or *Restart Game*.

### Changed
- *Show Initial Board* renamed *Restart Game*; *New Board...* renamed *New Game...*.
- *Set As Initial Board* is enabled only when there is no initial board.

### Removed
- *Save Board As...*, replaced by *Save Game As...* (restored in 8.1).

## [7.0] - 2014-11-17
The board has auxiliary cells.

### Added
- Three small auxiliary fields beside every cell for pencil marks. They are locked on the initial board's cells.
- New colours: initial cells grey-blue, wrong entries yellow, auxiliary fields slightly darker than their cell.
- `SizeChangeListener`, so the window resizes when the board size changes.

## [6.5] - 2014-11-10
Updated solver (internal solver version 5.5 → 6.0).

### Added
- New "hidden single" rule in `MatrixSimplifier`: when a value has only one open cell left in a row or column, that cell gets the value.
- `Matrix.isCell3DOpen()`, so cells that are already full are no longer counted as candidates.
- `BoardOfInterestException`, for capturing a specific generated board while debugging.

### Changed
- `Matrix.getCell3D` / `setCell3D` renamed to `getValue` / `setValue`.

## [6.1] - 2014-11-08
Larger fonts and more generator diagnostics.

### Added
- `Utils.setDefaultFont()` sets one font size for all of Swing (42 at the time).
- More detailed generator logging, including the temporary board when a step fails.

### Changed
- `BoardView` setup split into smaller methods. The test board path is now relative (`out\boards`).

## [6.0] - 2011-04-06
Model-view-controller (MVC) redesign, boards of any size, configurable difficulty.

### Added
- *New Board...* dialog with name and quadrant width/height (2–5). Opening a board of a different size resizes the grid and window.
- Config keys `generator_difficulty_level` (default MODERATE), `generate_on_start_up`, and more confirmation flags.
- Open/Save dialogs filter `*.xml`. Boards are generated on a background thread, with status shown in the status bar.

### Changed
- `Sudoku` is now a `JFrame`. Logic moved into `SudokuController`, `TextFieldMatrix` became `BoardView`, and a `StatusListener` interface was added.
- *Set As Initial Board* solves the board before accepting it. Menu items are enabled based on game state.
- App version (`Sudoku.VERSION`) is now separate from the solver version (`Solver.VERSION`, still 5.5).

## [5.5] - 2011-03-21
Config file, jar packaging and non-square quadrants.

### Added
- `conf/sudoku.config` for confirmation dialogs, retry on generation error and quadrant size.
- A random board is generated at start-up; failed seeds are retried.
- Jar packaging: `bin/generateSudokuJar.bat`, a manifest with `Main-Class: sudoku.ui.Sudoku`, and `dist/sudoku.jar`.
- `VERSION_DATE`, shown in the About dialog.

### Changed
- *Save Board* is now *Save Board As...*. Logs go to `log/`.
- `IntTextField` accepts only values from 1 to the board dimension.

### Fixed
- Width and height were swapped in the quadrant layout, which broke non-square quadrants (for example 2×3).

## [5.3.1] - 2009-05-20
Tools for evaluating board difficulty.

### Added
- `RandomGenerator` wrapper for seeds. `StopWatch` prints readable times ("1m 5s 200ms").
- `Log` types (ignore, file, stdout). New `TestEvaluator` harness.

## [5.3.0] - 2009-05-18
Step-by-step solutions.

### Added
- *Save Step-by-Step Solution*: writes one XML board per solving step into `stepByStep/`.
- `NumberOfSteps` counts solver passes. Step and empty-cell counts appear in the logs and status bar.
- `StopWatch` utility and a `bin/runSudoku.bat` launcher.

### Changed
- `BoardEvaluator` renamed to `Evaluator`.
- A cell marked wrong turns white again as soon as you edit it.

## [5.1] - 2009-02-22
Polish and robustness.

### Added
- `InvalidValueOnCellException`: `Board.setCell` rejects values out of range.
- Errors such as a failed save or generation are shown in dialogs.

### Changed
- Menu labels: *New/Open/Save Board*, *Check Progress*. Larger cell font.

## [5.0] - 2009-02-21
Menus, and a generator that no longer gets stuck.

### Added
- Menu bar: **File**, **Game** and **About**, with Alt-key shortcuts.
- `NoMoreOpenCellsException`: generation stops cleanly when no candidate cell works, and asks for another seed.

### Changed
- The generator picks from a shrinking list of open cells instead of picking at random again and again, which could loop forever.
- Grid code moved into `TextFieldMatrix`. A completely blocked cell now throws `CellCompletelyBlockedException`. Axis numbers became the `DimensionAxis` enum.

### Removed
- The button panels, replaced by the menus.

## [4.0] - 2009-02-21
A playable board.

### Added
- `IntTextField` for number-only input. The grid is laid out as quadrant panels.
- Given cells are bold, grey and read-only. Wrong entries are highlighted.
- *Check Solution* reports mistakes or "You have N to go!".
- Status line, buttons enabled by game state, and a confirmation before discarding entries.
- Timestamped log files *(likely why the archive says "remove large log files!")*.

### Changed
- `EmptyQuadrantException` renamed to `NoRoomInQuadrantException`.

## [3.0] - 2009-02-19
First graphical game, after a two-and-a-half-year gap. Moved to Java 5.

### Added
- `sudoku.ui.Sudoku` Swing window: New, Open, Save, Generate, Generate Random, Show / Set As / Clear Initial Board, Show Solution. *Check Solution* is still a placeholder.
- `BoardComplexity` enum (Easy, Moderate, Difficult, Solution Not Found).
- `SudokuException` base class for all exceptions.
- Generation in two steps: add random clues, then remove redundant ones.

### Changed
- The generator picks a random empty cell and one of its possible values.
- Tree classes moved to `sudoku.model.breadthfirst`. `RunGame` became `TestGame`.
- Java 5 generics, enums and for-each loops.

## [2.2] - 2006-08-29
Detects puzzles with more than one solution.

### Added
- `AlternativeSolutionFoundException`: breadth-first search collects all solutions and fails when two differ.
- Configurable search depth (`maxDepth`), default 1.
- `BreadthFirst` skips duplicate positions using `TreeManager`.

## [2.1] - 2006-08-28
Clue removal keeps the original solution.

### Added
- Tree nodes store their solution. `TreeManager.insertInto()` reports duplicates and different solutions.
- `maxComplexity` for `Solver` and `BoardEvaluator`, to keep reduced puzzles at a target difficulty.

### Fixed
- A removed clue that changes the board's solution is now rejected.
- Redundant cells are found from the current board, not always the original one.

## [2.0] - 2006-08-24
The generator removes clues to make smaller puzzles.

### Added
- Random clue removal, keeping the deepest reduction found. Results saved as `Reduced Generated Board #N.xml`.
- `TreeManager` with a set of visited boards. `Board.equals` / `hashCode`.

### Removed
- The exhaustive reduction search (the author called the random approach "not a very good" way to find a minimal board).

## [1.8] - 2006-08-23
Searching every way a board can be reduced.

### Added
- `BoardEvaluator.searchMatrixReductions()` builds a tree of clue removals.
- Tree classes: `TreeNode`, `MatrixTreeNode`, `BoardTreeNode`.

### Changed
- `Matrix` extends `AbstractBoard`; its 3-D methods gained a `3D` suffix.
- XML save/load moved up to `AbstractBoard`.

### Removed
- `BreadthFirstNode`, replaced by `MatrixTreeNode`.

## [1.7] - 2006-08-22
Finding redundant clues.

### Added
- Shared board methods in `AbstractBoard`: `isSolved()`, `getFilledCells()`.
- `BoardEvaluator.searchAllRedundantCells()` lists clues that can be removed.
- An XStream alias so old `sudokusolver.model.Board` files still load.

### Changed
- Breadth-first search capped at depth 1.

### Fixed
- The redundant-cell scan skipped cells when moving to a new row.

## [1.6] - 2006-08-22
Renamed to Sudoku, with a puzzle generator.

### Added
- `Generator`: builds a board from a random seed by adding cells until it is solvable within a maximum difficulty.
- `BoardEvaluator`: finds clues that can be removed with the board still solvable.
- Depth limit for `BreadthFirst`. `Solver.getStepsToSolution()`.
- `Log` utility and `InconsistentBoardException`.

### Changed
- Package `sudokusolver` renamed to `sudoku`; `control` split into `solver` and `generator`.
- Copying a `Matrix` is faster.

## [1.5] - 2006-08-17
Solver pipeline and difficulty rating.

### Added
- `MatrixSimplifier`: the logic-only solving loop, moved out of `Solver`.
- Difficulty: Easy, Moderate (pair rules needed), Difficult (search needed).
- `SolverException` base class. Sample puzzles in `boards/`.

### Changed
- `Solver.solve()` simplifies first, then falls back to `BreadthFirst`.

### Removed
- `ImprovedSolver`.

## [1.4] - 2006-08-16
Trial-and-error search for puzzles logic alone can't solve.

### Added
- `SimpleBreadthFirst`: tries each 50/50 candidate on a copy of the matrix and re-runs the solver.
- Checked exceptions (`EmptyQuadrantException`, `AlreadyFilledCellException`) to detect contradictions.
- Solved boards saved as `*_Solved.xml`.

## [1.3] - 2006-08-16
Matrix extracted from the solver.

### Added
- `Matrix` model class with the 3-D representation.
- `ModificationTracker` / `ModificationListener` to track which quadrants and values changed.

### Changed
- The test driver runs a batch of boards, including a "diabolical" one.

## [1.1] - 2006-07-19
A working solver with XML board files.

### Added
- `Solver`: quadrant, row and column deduction, plus pair techniques.
- `AbstractBoard` and `InProgressBoard` (candidates per cell).
- XML save/load with XStream.
- `Point3D` and `Utils` helpers.

### Changed
- `Representation` replaced by `Solver`. `setCell` arguments changed to `(x, y, value)`.

## [1.0] - 2006-07-13
First prototype, named SudokuSolver.

### Added
- `Board`: a grid with any quadrant size, printed as text.
- `Representation`: a 3-D matrix where each depth is one value. Placing a value blocks its row, column, quadrant and cell.
- Quadrant evaluation: a value with only one open spot in a quadrant is filled.
- `RunGame` test driver with a sample puzzle.
