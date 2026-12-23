# Sudoku

A Sudoku game for the desktop (Java Swing) and the browser, with its own logic solver
and puzzle generator. Written by Gustavo L. Cavallin, from 2006 to today.

**Play it in your browser: <https://guscavallin.github.io/Sudoku/>**. You can install it
as an app, and it works offline.

- **Play** puzzles of many sizes: boxes from 2×2 to 5×5, so boards from 4×4 to 25×25,
  including 6×6 with 2×3 boxes.
- **Generate** new puzzles from a seed. The same seed always gives the same puzzle.
- **Solve** any puzzle, or check your progress as you go. Mistakes are highlighted.
- **Pencil marks:** three small cells beside every cell for your notes.
- **Save and resume** a game in progress, including the pencil marks.
- **Step-by-step solutions:** save every step the solver takes as its own board file.

## Requirements

- Java 21 or later
- Maven 3.9 or later, to build
- Node.js 22.12 or later, only for the browser version (`web/app`)

## Build and run

```bash
mvn clean package
```

```bash
java -jar swing/target/sudoku-8.12.0.jar
```

On Windows, after building once, you can also double-click `Sudoku.bat`. It starts the
game without a console window, from any folder, and explains what's wrong if Java 21+
or the jar is missing. It uses `JAVA_HOME` if set, otherwise the `java` on your PATH.

Or run it straight from the sources, without building the jar:

```bash
mvn compile exec:java
```

Run it from the project folder, so the game finds `conf/sudoku.config`.
Without that file it starts with built-in defaults.

`mvn clean package` also runs the tests. To run only the tests:

```bash
mvn test
```

## How to play

| Menu | Item | Shortcut | What it does |
|------|------|----------|--------------|
| Puzzle | New game... | Alt+N | Empty board of a size you choose |
| | Open game in progress... | Alt+O | Opens a saved game (`.gxml`) |
| | Open board... | Alt+B | Opens a puzzle (`.xml`) |
| | Generate board... | Alt+G | New puzzle from a seed you enter |
| | Generate random board | Alt+R | New puzzle from a random seed |
| | Save game in progress as... | Alt+S | Saves board and pencil marks (`.gxml`) |
| | Save board as... | Alt+A | Saves only the board (`.xml`) |
| Play | Restart game | Alt+E | Back to the starting puzzle |
| | Resume game | Alt+C | Back to your game after Restart or Show solution |
| | Set as initial board | Alt+I | Turns the board you typed into a puzzle |
| | Clear initial board | Alt+L | Makes every cell editable again |
| | Check progress | Alt+P | Highlights mistakes |
| | Show solution | Alt+X | Shows the solved board |
| | Save step-by-step solution | Alt+H | Writes one board per solving step |

## Settings

`conf/sudoku.config` is a standard Java properties file. Every setting is optional.

| Setting | Default | Meaning |
|---------|---------|---------|
| `sudoku.default_game_path` | the folder the game runs from | Where the open and save dialogs start |
| `sudoku.font_size` | `24` | Font size for the whole window (30 suits 2048×1152, 42 suits 4K) |
| `sudoku.quadrant_dimension.width` | `3` | Box width for new and generated boards |
| `sudoku.quadrant_dimension.height` | `3` | Box height for new and generated boards |
| `sudoku.generate_on_start_up` | `true` | Generate a random puzzle when the game starts |
| `sudoku.retry_on_generation_error` | `true` | Try another seed if generation fails |
| `sudoku.generator_difficulty_level` | `MODERATE` | `EASY`, `MODERATE` or `DIFFICULT` (`DIFFICULT` is very slow) |
| `sudoku.confirm_quit` | `true` | Ask before quitting |
| `sudoku.confirm_overwrite` | `true` | Ask before overwriting a file |
| `sudoku.confirm_generate_random` | `true` | Ask before replacing the board with a random one |
| `sudoku.confirm_clear_initial_board` | `true` | Ask before clearing the initial board |
| `sudoku.confirm_restart_game` | `false` | Ask before restarting |
| `sudoku.confirm_show_solution` | `false` | Ask before showing the solution |

## How it works

The solver keeps a 3-D matrix of candidates: one layer per digit, and in each layer
every cell is open, blocked or filled. It applies logic rules (one spot left in a
box, row or column; pairs that line up; cells sharing the same two candidates) until
nothing changes. If the puzzle still isn't solved, it tries each 50/50 guess and
searches breadth-first. Puzzles are rated **Easy** (basic rules), **Moderate**
(the box pair rule needed) or **Difficult** (search needed).

![How the solver classes work together](docs/solver-classes.svg)

The generator adds random clues until the board can be solved within the target
difficulty. Then it removes clues, one at a time in random order, as long as the
puzzle still solves to the same board.

![How the generator classes work together](docs/generator-classes.svg)

## Project layout

The build has three Maven modules:

| Module | Contents |
|--------|----------|
| `core` | The engine: `model` (boards and the solver's candidate matrix), `solver` (logic rules and breadth-first search), `generator` (puzzle generator and clue reduction), `utils`. No Swing and no files, so it also runs in the browser |
| `swing` | The desktop game: `ui` (the Swing window) and `io` (board and game files). Builds the runnable jar, with `core` inside |
| `web` | `core` compiled by [TeaVM](https://teavm.org) to WebAssembly and JavaScript, plus `web/app`, the game in the browser |

Each module keeps its code in `src/main/java` and its JUnit 5 tests in
`src/test/java`, with the test puzzles in `src/test/resources`. The `swing`
module's tests also include three Swing dialog demos to run by hand.

## Play in the browser

Open <https://guscavallin.github.io/Sudoku/>. `web/app` is a React + TypeScript version of the game. Its puzzles and solutions
come from the same Java engine, compiled to WebAssembly (or JavaScript in older
browsers) and run in a background worker, so a seed gives the same puzzle as in the
desktop game. It does what the desktop game does:

- generate puzzles of any size (Puzzle ▸ New random puzzle, or New puzzle… for the size,
  difficulty and seed), or type in your own and set it as the initial board;
- play with the keyboard or the on-screen number pad, with pencil marks: switch with the
  Pencil key, P or Space, or right-click (or press and hold) a cell;
- check your progress, show the solution, restart and resume;
- open and save the desktop game's board (`.xml`) and game (`.gxml`) files, both ways;
- keep games in the browser (Puzzle ▸ Open game, and Save game or Ctrl+S); the game on
  screen comes back when you return;
- settings like `conf/sudoku.config`'s, and the same "ignore current changes?"
  questions, asked only when there are unsaved changes.

It also has a few things the desktop game does not have yet: undo and redo (Ctrl+Z,
Ctrl+Shift+Z or Ctrl+Y, or the Undo and Redo buttons), confetti when you solve a
puzzle, with buttons for the next one, a choice of how much Check progress helps (show
the mistakes, only say there are some, or no checking at all), and renaming and finding
the games you keep.

Your browser can install it as an app, with its own icon and window ("Install" or "Add
to Home Screen"). After the first visit it works offline, generating puzzles included,
and when a new version is out it offers to reload. Games stay in the browser of each
device; use Puzzle ▸ Save game to a file and Open from a file to move one between
devices.

It needs [Node.js](https://nodejs.org) 22.12 or later. Build the engine once, then
start the app:

```bash
mvn -pl web -am package
```

```bash
cd web/app && npm install && npm run dev
```

Then open <http://localhost:5173>. `npm test` runs its tests, including a check
that the engine in the browser makes exactly the desktop game's puzzles, and
`npm run build` makes a static site in `web/app/dist`. Set `BASE_PATH` when it is
served from a subfolder, as GitHub Pages does (`BASE_PATH=/Sudoku/ npm run build`).
`npm run preview` serves the build, with offline play, which the dev server leaves out.

Every push to `main` and every pull request is built and tested by GitHub Actions
([`.github/workflows/build.yml`](.github/workflows/build.yml)). Pushing a release tag
publishes to GitHub Pages; the tag must match the web app's version
(`git push origin v8.12.0` for 8.12.0).

There is also a bare test page for the engine alone: after `mvn clean package`,
run `jwebserver -d "$PWD/web/target/web" -p 8765` and open <http://localhost:8765>.

| Path | Contents |
|------|----------|
| `conf/sudoku.config` | Settings |
| `Sudoku.bat` | Starts the built game on Windows |
| `out/` | Saved boards and games from over the years |

## File formats

Boards (`.xml`) and games (`.gxml`) are plain XML. The format dates back to 2006,
and files from every version still open, including boards saved before the
`sudokusolver` package was renamed in 2006. See `sudoku.io.SudokuXmlFormat` for details.

## History

The project started in July 2006 as SudokuSolver. [CHANGELOG.md](CHANGELOG.md) lists
every version since then, rebuilt from the old version archives.

## License

Sudoku is licensed under the [PolyForm Noncommercial License 1.0.0](LICENSE), with the
Required Notice in the first line of `LICENSE`. This summary does not replace the license text:

- **Permitted purposes.** You may use, copy, change and distribute Sudoku, and make new
  works based on it, for any noncommercial purpose, including personal study, private
  entertainment and hobby projects, and use by charitable, educational, public research,
  public safety or health, environmental protection and government organizations.
- **Other uses**, including commercial ones, need a separate permission from the licensor.
  The license gives none.
- **Notices.** Anyone who gets a copy of any part of Sudoku from you must also get the
  license terms or their URL, and the `Required Notice:` line.
- **No warranty.** The software comes as is, without any warranty, and the licensor is not
  liable for damages, as far as the law allows.

Changes made from 2026 on were written with the help of AI tools, as their commits say.
