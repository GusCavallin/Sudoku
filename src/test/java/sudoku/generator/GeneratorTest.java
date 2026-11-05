package sudoku.generator;

import sudoku.io.SudokuXmlFormat;
import sudoku.generator.exceptions.BoardHasNoSolutionException;
import sudoku.generator.exceptions.BoardOfInterestException;
import sudoku.generator.exceptions.NoMoreOpenCellsException;
import sudoku.model.Board;
import sudoku.model.BoardComplexity;
import sudoku.model.breadthfirst.TreeNode;
import sudoku.model.exceptions.InconsistentBoardException;
import sudoku.model.exceptions.InvalidValueOnCellException;
import sudoku.solver.Solver;
import sudoku.solver.exceptions.SolverException;
import sudoku.utils.Log;
import sudoku.utils.Point;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;

import static sudoku.generator.SolverTest.INITIAL_BOARD_PATH;

/**
 * @author Gustavo Cavallin
 * Date: Jul 12, 2006
 * Time: 10:11:04 PM
 */
public class GeneratorTest
        implements Serializable
{
    /**
     * This method is configured to generate Difficult boards. This generation might take a while but the boards ARE Difficult :)
     */
    private static void runGenerator(int seed)
            throws InconsistentBoardException, SolverException, IOException, BoardHasNoSolutionException, NoMoreOpenCellsException, InvalidValueOnCellException
    {
//        BoardComplexity targetComplexity = BoardComplexity.DIFFICULT;
        BoardComplexity targetComplexity = BoardComplexity.MODERATE;
        BoardComplexity solverComplexity = BoardComplexity.MODERATE;

        BoardGenerator boardGenerator = new BoardGenerator(3, 3, seed, Log.generateLog());


        Board board;
        try {
            board = boardGenerator.generateBoardByRandomAddition(targetComplexity);
        }
        catch (BoardOfInterestException exc) {
            System.out.println("BOARD OF INTEREST captured.");
            board = exc.getBoard();
        }

        System.out.println("Initial " + board);
        System.out.println("Empty cells: " + board.countEmptyCells());
//        System.out.println("Difficulty: " + boardGenerator.getDifficulty());

        File tempFile = new File(INITIAL_BOARD_PATH, board.getName() + " (v" + Solver.VERSION + ").xml");
        if (!tempFile.exists() || UPDATE_XML) {
            SudokuXmlFormat.writeBoard(board, tempFile);
        }

        Solver solver = new Solver(board, solverComplexity, 3, Log.generateLog());

        System.out.println("\nRunning Solver:");
        solver.solve();

        System.out.print(solver);
        if (!solver.getBoard().isSolved()) {
            System.out.println(solver.getInProgressBoard());
        }

        System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------------------------------");

        List<Point> allFilledCells = board.getFilledCells();
        System.out.println("+++     Total Given Cells (" + allFilledCells.size() + "): " + allFilledCells);

        ReductionsEvaluator re = new ReductionsEvaluator(board, targetComplexity, 3, Log.generateLog());   // TODO: Depth: 1  ... This is no good. (why???)
        List<Point> redundantCells = re.getAllRedundantCellList();

        if (redundantCells != null) {
            System.out.println("!!! Redundant Cells Found (" + redundantCells.size() + "): " + redundantCells);
        }

        System.out.println("---------------------------------------------------------------------------------------------------------------------------------------------------------------------");

        TreeNode reducedMatricesTree = re.searchRandomMatrixReductions();
        System.out.println(reducedMatricesTree);
        board = (Board)re.getDeepestNode().getAbstractBoard();
        System.out.println("DeepestNode: " + board);
        System.out.println("Empty cells: " + board.countEmptyCells());
        System.out.println("DeepestNode Reductions: " + re.getDeepestNode().getKeyHierarchy());

        allFilledCells = board.getFilledCells();
        System.out.println("+++     Total Given Cells (" + allFilledCells.size() + "): " + allFilledCells);

        board.setName("Reduced " + board.getName());
        tempFile = new File(INITIAL_BOARD_PATH, board.getName() + " (v" + Solver.VERSION + ").xml");
        SudokuXmlFormat.writeBoard(board, tempFile);

        solver = new Solver(board, solverComplexity, 3, Log.generateLog());
        System.out.println("\nRunning Solver:");
        solver.solve();
        System.out.print(solver);
    }

    public static void main(String[] args)
    {
        try {
            runGenerator(0); // 22 cells specified. Empty: 59. 2022-02-01
//            runGenerator(9); // 22 cells specified. Empty: 59. 2022-02-01
//            runGenerator(11); // 24 cells specified. Empty: 57. 2022-02-01  // 11 -> 58 empty!          When did this happen??? 2022-02-01
//            runGenerator(13); // 24 cells specified. Empty: 57. 2022-02-01  // 13 -> Only 21 cells !!!  When did this happen??? 2022-02-01
//            runGenerator(15); // FAILS! Does not loop forever. 2022-02-01
//            runGenerator(16); // FAILS!       // 16: BoardGenerator returned only 1 redundant cell  :)  When did this happen??? 2022-02-01
//            runGenerator(17); // 23 cells specified. Empty: 58. 2022-02-01
//            runGenerator(18); // FAILS! Does not loop forever. 2022-02-01
//            runGenerator(1738980085); // Works. 2022-02-01
//            runGenerator(1356640512); // 1356640512 -> Fixed!
//            runGenerator(1671068102); // FAILS!  Solutions using latest ReductionsEvaluator stored for 6 and following

            // TODO: Generally the solution after the reduction is different than the original solution...   How can this be???
        } catch (Exception exc) {
            exc.printStackTrace();
            Log.closeAll();
        }
    }

    private static final boolean UPDATE_XML = false;
}
