package sudoku.generator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import sudoku.model.Board;
import sudoku.model.BoardComplexity;
import sudoku.model.exceptions.SudokuException;
import sudoku.solver.Solver;
import sudoku.utils.Log;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Board generation is deterministic for a given seed, so these tests pin the results
 * for the seeds noted in the original test program (2022-02-01).
 *
 * @author Gustavo L. Cavallin
 * Date: Jul 12, 2006
 */
class BoardGeneratorTest
{
    /** The difficulty the game uses by default (sudoku.generator_difficulty_level). */
    private static final BoardComplexity TARGET = BoardComplexity.MODERATE;

    private static BoardGenerator generator(long seed)
    {
        return new BoardGenerator(3, 3, seed, Log.ignoreLog());
    }

    @ParameterizedTest(name = "seed {0} -> {1} empty cells")
    @CsvSource({
            "0,          59",
            "9,          59",
            "11,         57",
            "13,         57",
            "15,         57",
            "17,         58",
            "18,         56",
            "1356640512, 58",
            "1738980085, 58",
    })
    void generatesSolvablePuzzle(long seed, int expectedEmptyCells) throws SudokuException
    {
        Board puzzle = generator(seed).generateBoard(TARGET);

        Solver solver = new Solver(puzzle);
        solver.solve();

        assertTrue(solver.getBoard().isSolved(), "the generated puzzle should be solvable");
        assertEquals(expectedEmptyCells, puzzle.countEmptyCells());
        assertEquals("Generated Board #" + seed, puzzle.getName());
    }

    @Test
    void sameSeedGivesSamePuzzle() throws SudokuException
    {
        assertEquals(generator(9).generateBoard(TARGET), generator(9).generateBoard(TARGET));
    }

    @Test
    void differentSeedsGiveDifferentPuzzles() throws SudokuException
    {
        assertNotEquals(generator(9).generateBoard(TARGET), generator(11).generateBoard(TARGET));
    }

    @Test
    void randomAdditionStopsAsSoonAsTheBoardIsSolvable() throws SudokuException
    {
        BoardGenerator generator = generator(0);
        Board board = generator.generateBoardByRandomAddition(TARGET);

        assertEquals(56, board.countEmptyCells());
        assertEquals(BoardComplexity.EASY, generator.getComplexity());

        Solver solver = new Solver(board, TARGET, 3, Log.ignoreLog());
        solver.solve();
        assertTrue(solver.getBoard().isSolved());
    }

    @Test
    void reducedPuzzleKeepsTheSameSolution() throws SudokuException
    {
        Board full = generator(0).generateBoardByRandomAddition(TARGET);
        Board reduced = generator(0).generateBoard(TARGET);

        Solver fullSolver = new Solver(full);
        fullSolver.solve();
        Solver reducedSolver = new Solver(reduced);
        reducedSolver.solve();

        assertTrue(reduced.countEmptyCells() > full.countEmptyCells(), "reduction should remove clues");
        assertEquals(fullSolver.getBoard(), reducedSolver.getBoard());
    }

    /**
     * These seeds used to run out of candidate cells and give up (before 8.8.0). The generator
     * now starts again from a random complete solution, so they make a puzzle too.
     */
    @ParameterizedTest(name = "seed {0}")
    @ValueSource(longs = {16, 1671068102})
    void seedsThatRanOutOfOpenCellsMakeAPuzzle(long seed) throws SudokuException
    {
        Board puzzle = generator(seed).generateBoard(TARGET);

        Solver solver = new Solver(puzzle);
        solver.solve();
        assertTrue(solver.getBoard().isSolved());
        assertEquals(puzzle, generator(seed).generateBoard(TARGET), "the same seed should make the same puzzle");
    }
}
