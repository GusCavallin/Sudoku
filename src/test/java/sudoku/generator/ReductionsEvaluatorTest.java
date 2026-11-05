package sudoku.generator;

import sudoku.io.SudokuXmlFormat;
import sudoku.generator.ReductionsEvaluator;
import sudoku.model.AbstractBoard;
import sudoku.model.Board;
import sudoku.model.BoardComplexity;
import sudoku.model.breadthfirst.TreeNode;
import sudoku.model.exceptions.InconsistentBoardException;
import sudoku.model.exceptions.InvalidValueOnCellException;
import sudoku.model.exceptions.SudokuException;
import sudoku.solver.Solver;
import sudoku.solver.exceptions.SolverException;
import sudoku.utils.Log;
import sudoku.utils.RandomGenerator;

import java.awt.*;
import java.io.File;
import java.io.IOException;

/**
 * In this test the ReductionsEvaluator actually works as a board generator.
 * Given a full board it removes cells until it reached the minimum set of cells required to reach to a solution.
 * This shows that from a single solution board there can be several initial boards.
 *
 * @author Gustavo Cavallin
 * Date: May 19, 2009
 * Time: 1:16:32 PM
 */
public class ReductionsEvaluatorTest
{
    private static AbstractBoard reducedBoard;
    private static final Log log = Log.generateLog();

    /**
      4 1 3 | 5 7 2 | 6 8 9
      7 6 2 | 3 8 9 | 5 1 4
      9 5 8 | 4 6 1 | 3 7 2
     -------+-------+-------
      3 4 6 | 7 1 8 | 9 2 5
      2 7 9 | 6 5 4 | 1 3 8
      5 8 1 | 2 9 3 | 4 6 7
     -------+-------+-------
      8 3 7 | 9 4 6 | 2 5 1
      6 9 5 | 1 2 7 | 8 4 3
      1 2 4 | 8 3 5 | 7 9 6
     */
    private static Board testBoard()
    {
        Board board = new Board("Automorphic", new Dimension(3, 3));
        try {
            board.setCell(0, 0, 4);
            board.setCell(0, 1, 1);
            board.setCell(0, 2, 3);
            board.setCell(0, 3, 5);
            board.setCell(0, 4, 7);
            board.setCell(0, 5, 2);
            board.setCell(0, 6, 6);
            board.setCell(0, 7, 8);
            board.setCell(0, 8, 9);

            board.setCell(1, 0, 7);
            board.setCell(1, 1, 6);
            board.setCell(1, 2, 2);
            board.setCell(1, 3, 3);
            board.setCell(1, 4, 8);
            board.setCell(1, 5, 9);
            board.setCell(1, 6, 5);
            board.setCell(1, 7, 1);
            board.setCell(1, 8, 4);

            board.setCell(2, 0, 9);
            board.setCell(2, 1, 5);
            board.setCell(2, 2, 8);
            board.setCell(2, 3, 4);
            board.setCell(2, 4, 6);
            board.setCell(2, 5, 1);
            board.setCell(2, 6, 3);
            board.setCell(2, 7, 7);
            board.setCell(2, 8, 2);

            board.setCell(3, 0, 3);
            board.setCell(3, 1, 4);
            board.setCell(3, 2, 6);
            board.setCell(3, 3, 7);
            board.setCell(3, 4, 1);
            board.setCell(3, 5, 8);
            board.setCell(3, 6, 9);
            board.setCell(3, 7, 2);
            board.setCell(3, 8, 5);

            board.setCell(4, 0, 2);
            board.setCell(4, 1, 7);
            board.setCell(4, 2, 9);
            board.setCell(4, 3, 6);
            board.setCell(4, 4, 5);
            board.setCell(4, 5, 4);
            board.setCell(4, 6, 1);
            board.setCell(4, 7, 3);
            board.setCell(4, 8, 8);

            board.setCell(5, 0, 5);
            board.setCell(5, 1, 8);
            board.setCell(5, 2, 1);
            board.setCell(5, 3, 2);
            board.setCell(5, 4, 9);
            board.setCell(5, 5, 3);
            board.setCell(5, 6, 4);
            board.setCell(5, 7, 6);
            board.setCell(5, 8, 7);

            board.setCell(6, 0, 8);
            board.setCell(6, 1, 3);
            board.setCell(6, 2, 7);
            board.setCell(6, 3, 9);
            board.setCell(6, 4, 4);
            board.setCell(6, 5, 6);
            board.setCell(6, 6, 2);
            board.setCell(6, 7, 5);
            board.setCell(6, 8, 1);

            board.setCell(7, 0, 6);
            board.setCell(7, 1, 9);
            board.setCell(7, 2, 5);
            board.setCell(7, 3, 1);
            board.setCell(7, 4, 2);
            board.setCell(7, 5, 7);
            board.setCell(7, 6, 8);
            board.setCell(7, 7, 4);
            board.setCell(7, 8, 3);

            board.setCell(8, 0, 1);
            board.setCell(8, 1, 2);
            board.setCell(8, 2, 4);
            board.setCell(8, 3, 8);
            board.setCell(8, 4, 3);
            board.setCell(8, 5, 5);
            board.setCell(8, 6, 7);
            board.setCell(8, 7, 9);
            board.setCell(8, 8, 6);

            System.out.println("*** Solution Board: " + board);
            SudokuXmlFormat.writeBoard(board, new File("out\\boards\\" + board.getName() + "_Solved.xml"));
        } catch (InvalidValueOnCellException | IOException exc) {
            exc.printStackTrace();
        }
        return board;
    }

    private static Board loadAndSolve() throws IOException, SudokuException
    {
//            File boardFile = new File("out\\boards\\Evil Puzzle 703,621,537.xml");
        File boardFile = new File("out\\boards\\Sudoku_diabolical-aw.xml");

        AbstractBoard board = SudokuXmlFormat.readBoard(boardFile);
        log.println("*** Initial Board (empty cells: " + board.countEmptyCells() + "): " + board);
        System.out.println("*** Initial Board (empty cells: " + board.countEmptyCells() + "): " + board);

        Solver s = new Solver(board);
        s.solve();
        Board solutionBoard = s.getBoard();
        log.println("*** Solution Board: " + solutionBoard);
        log.flush();

        return solutionBoard;
    }

    private static int testReductionsEvaluator(Board solutionBoard, long randomSeed)
            throws SudokuException
    {
        // TODO: BoardComplexity.DIFFICULT never finishes!
        ReductionsEvaluator re = new ReductionsEvaluator(solutionBoard, BoardComplexity.MODERATE, 2, randomSeed, log);   // TODO: Max depth: 1
        re.searchRandomMatrixReductions();
        TreeNode tn = re.getDeepestNode();

        log.println("*** Reduced Board (empty cells: " + tn.getAbstractBoard().countEmptyCells() + "): " + tn.getAbstractBoard());
        System.out.println("*** Reduced Board (empty cells: " + tn.getAbstractBoard().countEmptyCells() + "): " + tn.getAbstractBoard());
        reducedBoard = tn.getAbstractBoard();

        Solver s = new Solver(reducedBoard);
        s.solve();
        Board solutionReducedBoard = s.getBoard();
        System.out.println("*** Solution (empty cells: " + tn.getAbstractBoard().countEmptyCells() + ", steps: " + s.getNumberOfSteps() + ").");
        log.println("*** Solution Reduced Board (empty cells: " + tn.getAbstractBoard().countEmptyCells() + ", steps: " + s.getNumberOfSteps() + "): " + solutionReducedBoard);
        log.println("*** Is Solution Reduced Board == Solution Board? " + solutionBoard.equals(solutionReducedBoard));
        return tn.getAbstractBoard().countEmptyCells();
    }

    public static void main(String[] args)
    {
        try {
            log.println("=== Test ReductionsEvaluator ===");
            Board solutionBoard = loadAndSolve();
            testReductionsEvaluator(solutionBoard, 0);

            log.println("*** Finding best initial board for Automorphic board ***");
            System.out.println("*** Finding best initial board for Automorphic board ***");

            solutionBoard = testBoard();
            int emptyCells = testReductionsEvaluator(solutionBoard, 0);
            RandomGenerator rg = new RandomGenerator(0L);
            int i = 0;
            while (emptyCells < 59) {
                // With new RandomGenerator(0L):
                // ++++++ ReductionsEvaluator Attempt: 428  -  seed: 2059181683
                int seed = rg.nextInt(Integer.MAX_VALUE);
                log.println("++++++ ReductionsEvaluator Attempt: " + ++i + "  -  seed: " + seed);
                System.out.println("++++++ ReductionsEvaluator Attempt: " + ++i + "  -  seed: " + seed);
                emptyCells = testReductionsEvaluator(solutionBoard, seed);
            }
            SudokuXmlFormat.writeBoard(reducedBoard, new File("out\\boards\\" + reducedBoard.getName() + "_" + emptyCells + "empty.xml"));

            log.println("=== Test ReductionsEvaluator COMPLETE ===");
        } catch (Exception exc) {
            exc.printStackTrace();
        } finally {
            log.close();
        }
    }
}
