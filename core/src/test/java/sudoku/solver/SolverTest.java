package sudoku.solver;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import sudoku.TestBoards;
import sudoku.model.Board;
import sudoku.model.BoardComplexity;
import sudoku.model.exceptions.SudokuException;
import sudoku.utils.Log;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Solves the saved puzzles and compares the result with the solutions saved next to them
 * ("Sudoku_1.xml" is solved by "Sudoku_1_Solved.xml").
 *
 * @author Gustavo L. Cavallin
 * Date: Jul 12, 2006
 */
class SolverTest
{
    /** The search depth the original test program used. */
    private static final int MAX_DEPTH = 2;

    @ParameterizedTest(name = "{0} ({1})")
    @CsvSource({
            "Sudoku_1,                       EASY",
            "Sudoku_126,                     EASY",
            "Sudoku_127,                     DIFFICULT",
            "Sudoku_128,                     EASY",
            "Sudoku_129,                     MODERATE",
            "Sudoku_130,                     DIFFICULT",
            "Sudoku_131,                     DIFFICULT",
            "Sudoku_132,                     EASY",
            "Sudoku_133,                     EASY",
            "Sudoku_134,                     EASY",
            "Sudoku_135,                     EASY",
            "Sudoku_136,                     DIFFICULT",
            "Sudoku_137,                     DIFFICULT",
            "Sudoku_138,                     DIFFICULT",
            "Sudoku_139,                     EASY",
            "Sudoku_140,                     EASY",
            "Sudoku_141,                     EASY",
            "Sudoku_142,                     EASY",
            "Sudoku_143,                     EASY",
            "Sudoku_144,                     DIFFICULT",
            "Sudoku_145,                     EASY",
            "Sudoku_146,                     DIFFICULT",
            "Sudoku_147,                     DIFFICULT",
            "Sudoku_148,                     DIFFICULT",
            "Sudoku_diabolical-aw,           DIFFICULT",
            "Sudoku_diabolical-aw_2006-08-15, DIFFICULT",
            "Sudoku_diabolical-aw_2011-01-01, DIFFICULT",
            "Sudoku_moderate-aw,             EASY",
            "Sudoku_moderate-aw_2006-08-15,  EASY",
    })
    void solvesSavedPuzzleToSavedSolution(String puzzle, BoardComplexity expectedComplexity) throws SudokuException
    {
        Board board = TestBoards.board(puzzle + ".xml");
        Board savedSolution = TestBoards.board(puzzle + "_Solved.xml");

        Solver solver = new Solver(board, BoardComplexity.DIFFICULT, MAX_DEPTH, Log.ignoreLog());
        solver.solve();

        assertTrue(solver.getBoard().isSolved(), "the solver should fill every cell");
        assertEquals(savedSolution, solver.getBoard());
        assertEquals(expectedComplexity, solver.getComplexity());
    }

    @Test
    void solvingDoesNotChangeThePuzzle() throws SudokuException
    {
        Board board = TestBoards.board("Sudoku_diabolical-aw.xml");
        Board before = new Board(board);

        new Solver(board).solve();

        assertEquals(before, board);
    }

    @Test
    void reportsEachStepOfTheLogicRules() throws SudokuException
    {
        Board puzzle = TestBoards.board("Sudoku_1.xml");
        List<Board> steps = new ArrayList<>();
        List<String> counts = new ArrayList<>();

        Solver solver = new Solver(puzzle, (board, numberOfSteps) -> {
            steps.add(board);
            counts.add(numberOfSteps.toString());
        });
        solver.solve();

        assertFalse(steps.isEmpty(), "the listener should hear at least one step");
        for (int i = 1; i < steps.size(); i++) {
            assertTrue(steps.get(i).countEmptyCells() <= steps.get(i - 1).countEmptyCells(), "cells only fill up, step " + i);
            assertNotEquals(counts.get(i), counts.get(i - 1), "each step has its own count, step " + i);
        }
        assertEquals(solver.getBoard(), steps.get(steps.size() - 1), "the last step is the solution");
        assertEquals(puzzle.getName(), steps.get(0).getName());
    }

    @Test
    void solvesTheSameWithOrWithoutAStepListener() throws SudokuException
    {
        Board puzzle = TestBoards.board("Sudoku_diabolical-aw.xml");

        Solver plain = new Solver(puzzle);
        plain.solve();
        Solver listened = new Solver(puzzle, (board, steps) -> { });
        listened.solve();

        assertEquals(plain.getBoard(), listened.getBoard());
        assertEquals(plain.getComplexity(), listened.getComplexity());
    }

    @Test
    void solvedBoardIsAlreadyItsOwnSolution() throws SudokuException
    {
        Board solved = TestBoards.board("Sudoku_1_Solved.xml");

        Solver solver = new Solver(solved);
        solver.solve();

        assertEquals(solved, solver.getBoard());
        assertEquals(BoardComplexity.EASY, solver.getComplexity());
    }
}
