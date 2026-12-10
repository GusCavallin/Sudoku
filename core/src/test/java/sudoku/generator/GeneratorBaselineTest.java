package sudoku.generator;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import sudoku.model.Board;
import sudoku.model.BoardComplexity;
import sudoku.model.exceptions.SudokuException;
import sudoku.solver.Solver;
import sudoku.utils.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The generator before and after its fallback for boards that run out of open cells: every
 * seed that made a puzzle in 8.7.0 still makes exactly that puzzle (baseline-8.7.0.txt), and
 * the seeds that failed now make one with a single solution.
 */
class GeneratorBaselineTest
{
    record Case(int width, int height, BoardComplexity difficulty, long seed, String expected)
    {
        @Override
        public String toString()
        {
            return width + "x" + height + " " + difficulty + " seed " + seed;
        }
    }

    private static List<Case> baseline() throws IOException
    {
        List<Case> cases = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(
                GeneratorBaselineTest.class.getResourceAsStream("/sudoku/generator/baseline-8.7.0.txt")), StandardCharsets.UTF_8))) {
            for (String line; (line = reader.readLine()) != null; ) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] f = line.trim().split(" ");
                cases.add(new Case(Integer.parseInt(f[0]), Integer.parseInt(f[1]), BoardComplexity.valueOf(f[2]), Long.parseLong(f[3]), f[4]));
            }
        }
        return cases;
    }

    static Stream<Arguments> generatedIn870() throws IOException
    {
        return baseline().stream().filter(c -> !c.expected().startsWith("FAILS")).map(Arguments::of);
    }

    /** Failed in 8.7.0, on boards small enough to generate quickly (the large ones are below). */
    static Stream<Arguments> failedIn870() throws IOException
    {
        return baseline().stream().filter(c -> c.expected().startsWith("FAILS") && c.width() * c.height() <= 12).map(Arguments::of);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("generatedIn870")
    void seedsThatMadeAPuzzleMakeTheSamePuzzle(Case c) throws SudokuException
    {
        Board puzzle = new BoardGenerator(c.width(), c.height(), c.seed(), Log.ignoreLog()).generateBoard(c.difficulty());
        assertEquals(c.expected(), cells(puzzle));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("failedIn870")
    void seedsThatFailedNowMakeAPuzzle(Case c) throws SudokuException
    {
        assertGeneratesSolvablePuzzle(c.width(), c.height(), c.difficulty(), c.seed());
    }

    /** 16×16 and 20×20, which almost always failed; a few seconds each. */
    @ParameterizedTest(name = "{0}x{1} {2} seed {3}")
    @CsvSource({
            "4, 4, MODERATE, 0",
            "4, 4, MODERATE, 2",
            "4, 5, EASY,     0",
    })
    void largeBoardsGenerate(int width, int height, BoardComplexity difficulty, long seed) throws SudokuException
    {
        assertGeneratesSolvablePuzzle(width, height, difficulty, seed, false);
    }

    /** Up to two minutes each: mvn test -pl core -DexcludedGroups= -Dgroups=slow */
    @Tag("slow")
    @ParameterizedTest(name = "{0}x{1} {2} seed {3}")
    @CsvSource({
            "5, 4, MODERATE, 1",
            "5, 5, EASY,     0",
    })
    void largestBoardsGenerate(int width, int height, BoardComplexity difficulty, long seed) throws SudokuException
    {
        assertGeneratesSolvablePuzzle(width, height, difficulty, seed, false);
    }

    private static void assertGeneratesSolvablePuzzle(int width, int height, BoardComplexity difficulty, long seed)
            throws SudokuException
    {
        assertGeneratesSolvablePuzzle(width, height, difficulty, seed, true);
    }

    private static void assertGeneratesSolvablePuzzle(int width, int height, BoardComplexity difficulty, long seed,
                                                      boolean checkSameAgain)
            throws SudokuException
    {
        Board puzzle = new BoardGenerator(width, height, seed, Log.ignoreLog()).generateBoard(difficulty);
        assertEquals("Generated Board #" + seed, puzzle.getName());
        assertTrue(puzzle.countEmptyCells() > 0, "the puzzle should have empty cells");

        Solver solver = new Solver(puzzle);
        solver.solve();
        Board solution = solver.getBoard();
        assertTrue(solution.isSolved(), "the puzzle should be solvable");
        int n = width * height;
        for (int x = 0; x < n; x++) {
            for (int y = 0; y < n; y++) {
                if (puzzle.getCell(x, y) != 0) {
                    assertEquals(puzzle.getCell(x, y), solution.getCell(x, y), "a clue changed in the solution");
                }
            }
        }
        if (checkSameAgain) {
            assertEquals(puzzle, new BoardGenerator(width, height, seed, Log.ignoreLog()).generateBoard(difficulty),
                    "the same seed should make the same puzzle");
        }
    }

    /** Row by row, one base-36 digit per cell, as baseline-8.7.0.txt. */
    private static String cells(Board board)
    {
        int n = board.getDimension();
        StringBuilder s = new StringBuilder();
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                s.append(Character.forDigit(board.getCell(x, y), 36));
            }
        }
        return s.toString();
    }
}
