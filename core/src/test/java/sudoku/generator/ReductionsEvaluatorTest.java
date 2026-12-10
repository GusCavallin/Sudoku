package sudoku.generator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import sudoku.TestBoards;
import sudoku.model.AbstractBoard;
import sudoku.model.Board;
import sudoku.model.BoardComplexity;
import sudoku.model.exceptions.SudokuException;
import sudoku.solver.Solver;
import sudoku.utils.Log;
import sudoku.utils.Point;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Here the ReductionsEvaluator works as a board generator: given a full board, it removes cells
 * while the board still leads to the same solution. This shows that one solution board
 * can come from several initial boards.
 *
 * @author Gustavo L. Cavallin
 * Date: May 19, 2009
 */
class ReductionsEvaluatorTest
{
    /**
     * A full board from the original test program.
     */
    private static Board automorphic()
    {
        return TestBoards.fromRows("Automorphic",
                "413572689",
                "762389514",
                "958461372",
                "346718925",
                "279654138",
                "581293467",
                "837946251",
                "695127843",
                "124835796");
    }

    /**
     * Reduces a full board and checks that the result still solves back to it.
     *
     * @return the reduced board
     */
    private static AbstractBoard reduceAndCheck(Board solution, long seed) throws SudokuException
    {
        // BoardComplexity.DIFFICULT never finishes, so the original test used MODERATE.
        ReductionsEvaluator evaluator = new ReductionsEvaluator(solution, BoardComplexity.MODERATE, 2, seed, Log.ignoreLog());
        evaluator.searchRandomMatrixReductions();
        AbstractBoard reduced = evaluator.getDeepestNode().getAbstractBoard();

        Solver solver = new Solver(reduced);
        solver.solve();
        assertEquals(solution, solver.getBoard(), "the reduced board should solve back to the original solution");

        return reduced;
    }

    @Test
    void automorphicBoardMatchesSavedFile()
    {
        Board board = automorphic();

        assertTrue(board.isSolved());
        assertEquals(TestBoards.board("Automorphic_Solved.xml"), board);
    }

    /**
     * Seed 2059181683 was found by the original test after 428 random attempts:
     * it is the first one that reaches 59 or more empty cells.
     */
    @ParameterizedTest(name = "seed {0} -> {1} empty cells")
    @CsvSource({
            "0,          56",
            "2059181683, 60",
    })
    void reducesAutomorphicBoard(long seed, int expectedEmptyCells) throws SudokuException
    {
        AbstractBoard reduced = reduceAndCheck(automorphic(), seed);

        assertEquals(expectedEmptyCells, reduced.countEmptyCells());
    }

    @Test
    void reducesSolutionOfDiabolicalPuzzle() throws SudokuException
    {
        Board puzzle = TestBoards.board("Sudoku_diabolical-aw.xml");
        Solver solver = new Solver(puzzle);
        solver.solve();

        AbstractBoard reduced = reduceAndCheck(solver.getBoard(), 0);

        assertEquals(56, reduced.countEmptyCells());
    }

    @Test
    void findsRedundantCellsOfPuzzle145() throws SudokuException
    {
        Board puzzle = TestBoards.board("Sudoku_145.xml");
        ReductionsEvaluator evaluator = new ReductionsEvaluator(puzzle, BoardComplexity.DIFFICULT, 2, Log.ignoreLog());

        List<Point> redundant = evaluator.getAllRedundantCellList();

        assertEquals(List.of(new Point(0, 4), new Point(1, 6), new Point(3, 7), new Point(4, 1)), redundant);
    }
}
