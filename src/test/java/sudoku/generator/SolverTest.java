package sudoku.generator;

import sudoku.io.SudokuXmlFormat;
import sudoku.model.Board;
import sudoku.model.BoardComplexity;
import sudoku.model.breadthfirst.TreeNode;
import sudoku.model.exceptions.SudokuException;
import sudoku.solver.Solver;
import sudoku.utils.Log;
import sudoku.utils.Point;
import sudoku.utils.StopWatch;

import java.io.FileFilter;
import java.io.Serializable;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * @author Gustavo Cavallin
 * Date: Jul 12, 2006
 * Time: 10:11:04 PM
 */
public class SolverTest
        implements Serializable
{
    private final File boardFile;
    private final Board board;
    private Solver solver;

    SolverTest(File boardFile) throws IOException
    {
        this.boardFile = boardFile;
        System.out.println("--- Loading: " + boardFile);
        this.board = SudokuXmlFormat.readBoard(boardFile);
        if (UPDATE_XML) {
            SudokuXmlFormat.writeBoard(board, boardFile);
        }

        System.out.println("Initial " + board);
    }

    private void solve() throws SudokuException
    {
        System.out.println("\nRunning Solver...");
        Instant start = Instant.now();
        solver = new Solver(board, BoardComplexity.DIFFICULT, 2, Log.generateLog());   // TODO: Max depth: 1
        solver.solve();
        System.out.println("--- Elapsed time: " + Duration.between(start, Instant.now()).toMillis() + " ms");
        System.out.print(solver);
        List<Point> allFilledCells = board.getFilledCells();
        System.out.println("+++     Total Given Cells (" + allFilledCells.size() + "): " + allFilledCells);
    }

    private void writeSolution(File outputFolder)
    {
        try {
            String filename;
            if (!solver.getBoard().isSolved()) {
                filename = boardFile.getName().replace(".xml", "_InProgress.xml");
            } else {
                filename = boardFile.getName().replace(".xml", "_Solved.xml");
            }
            File file = new File(outputFolder, filename);
            System.out.print("Storing result to: " + file + "... ");
            if (!file.exists() || UPDATE_XML) {
                SudokuXmlFormat.writeBoard(solver.getBoard(), file);
                System.out.println("DONE.");
            } else {
                System.out.println("File already exists.");
            }
        } catch (IOException exc) {
            exc.printStackTrace();
        }
    }

    private void testSolution() throws IOException
    {
        File solvedBoardFile = new File(boardFile.getParentFile(), boardFile.getName().replace(".xml", "_Solved.xml"));
        Board solvedBoard = SudokuXmlFormat.readBoard(solvedBoardFile);
        if (solver.getBoard().equals(solvedBoard)) {
            System.out.println("=== Solution is equal to previously found solution in '" + solvedBoardFile.getName() + "'.");
        } else {
            throw new RuntimeException("=== Solution is DIFFERENT to previously found solution in '" + solvedBoardFile.getName() + "'.");
        }
    }

    private void runReductionsEvaluator() throws SudokuException
    {
        ReductionsEvaluator re = new ReductionsEvaluator(board, BoardComplexity.DIFFICULT, 2, Log.ignoreLog());  // TODO: Max depth: 1
        List<Point> redundantCells = re.getAllRedundantCellList();
        if (redundantCells != null) {
            System.out.println("!!! Redundant Cells Found (" + redundantCells.size() + "): " + redundantCells);
            if (solver.getComplexity() == BoardComplexity.DIFFICULT || redundantCells.size() < 8) {  // TODO: Limit on redundant cells
                TreeNode reducedMatricesTree = re.searchRandomMatrixReductions();
                System.out.println(reducedMatricesTree);
            }
        } else {
            System.out.println("--- No Redundant Cells Found.");
        }
    }

    private static void runSolverOnAllFiles(File[] fileArray, File outputFolder, boolean runReductionsEvaluator, boolean testSolution)
            throws SudokuException, IOException
    {
        int count = 0;
        for (File boardFile : fileArray) {
            SolverTest solverTest = new SolverTest(boardFile);
            solverTest.solve();
            if (runReductionsEvaluator)
                solverTest.runReductionsEvaluator(); // TODO: It is a lengthy process.
            solverTest.writeSolution(outputFolder);
            if (testSolution)
                solverTest.testSolution();
            System.out.println(++count + " ---------------------------------------------------------------------------------------------------------------------------------------------------------------------");
        }
    }

    private static void solveAllBoards(File inputPath) throws Exception
    {
        solveAllBoards(inputPath, pathname -> pathname.getName().endsWith(".xml"), false);
    }

    private static void solveAllBoards(File inputPath, FileFilter fileFilter, boolean testSolution) throws Exception
    {
        System.out.println("=== Finding solutions for ALL Board files in '" + inputPath + "' ===");
        File[] files = inputPath.listFiles(fileFilter);
        File outputFolder = getOutputFolder(inputPath);
        runSolverOnAllFiles(files, outputFolder, false, testSolution);
        System.out.println("=== ALL Boards in '" + inputPath + "' have been solved and their solutions can be found at '" + OUTPUT_FOLDER + "' ===");
    }

    private static File getOutputFolder(File inputPath)
    {
        File outputFolder = new File(inputPath, OUTPUT_FOLDER);
        if (!outputFolder.exists()) {
            outputFolder.mkdirs();
        }
        return outputFolder;
    }

    private static void cleanOutputFolder(File inputPath)
    {
        File outputFolder = getOutputFolder(inputPath);
        System.out.println("\n*** Cleaning all files in folder: " + outputFolder);
        File[] allFiles = outputFolder.listFiles();
        for (File file : allFiles) {
            file.delete();
        }
    }

    public static void main(String[] args)
    {
        try {
//            runSolver(BOARD_FILES);
//            runSolver(new File[]{BOARD_FILES[0]});
//            runSolver(new File[]{INITIAL_BOARD_FILE_138});
            // -----------------------------------------------------------------------------------------------------
            cleanOutputFolder(INITIAL_BOARD_PATH);
            solveAllBoards(INITIAL_BOARD_PATH,
                    pathname -> pathname.getName().endsWith(".xml") && pathname.getName().startsWith("Sudoku") && !pathname.getName().endsWith("_InProgress.xml") && !pathname.getName().endsWith("_Solved.xml"),
                    true);
            // -----------------------------------------------------------------------------------------------------
            cleanOutputFolder(SUDOKU_RESOURCES_BOARDS_PATH);
            solveAllBoards(SUDOKU_RESOURCES_BOARDS_PATH);
            // -----------------------------------------------------------------------------------------------------
        } catch (Exception exc) {
            System.out.println("!!! TEST FAILED WITH EXCEPTION: " + exc);
            exc.printStackTrace();
            Log.closeAll();
        }
    }

    public static final File INITIAL_BOARD_PATH = new File(".\\out\\boards");
    private static final File SUDOKU_RESOURCES_BOARDS_PATH = new File("..\\Sudoku_Resources\\Boards");
    private static final String OUTPUT_FOLDER = "_solutions";
    //    private static final File INITIAL_BOARD_PATH = new File("out\\boards");
    private static final File INITIAL_BOARD_FILE_1 = new File(INITIAL_BOARD_PATH, "Sudoku_1.xml");
    private static final File INITIAL_BOARD_FILE_126 = new File(INITIAL_BOARD_PATH, "Sudoku_126.xml");
    private static final File INITIAL_BOARD_FILE_127 = new File(INITIAL_BOARD_PATH, "Sudoku_127.xml");
    private static final File INITIAL_BOARD_FILE_128 = new File(INITIAL_BOARD_PATH, "Sudoku_128.xml");
    private static final File INITIAL_BOARD_FILE_129 = new File(INITIAL_BOARD_PATH, "Sudoku_129.xml");
    private static final File INITIAL_BOARD_FILE_130 = new File(INITIAL_BOARD_PATH, "Sudoku_130.xml");
    private static final File INITIAL_BOARD_FILE_131 = new File(INITIAL_BOARD_PATH, "Sudoku_131.xml");
    private static final File INITIAL_BOARD_FILE_132 = new File(INITIAL_BOARD_PATH, "Sudoku_132.xml");
    private static final File INITIAL_BOARD_FILE_133 = new File(INITIAL_BOARD_PATH, "Sudoku_133.xml");
    private static final File INITIAL_BOARD_FILE_134 = new File(INITIAL_BOARD_PATH, "Sudoku_134.xml");
    private static final File INITIAL_BOARD_FILE_135 = new File(INITIAL_BOARD_PATH, "Sudoku_135.xml");
    private static final File INITIAL_BOARD_FILE_136 = new File(INITIAL_BOARD_PATH, "Sudoku_136.xml");
    private static final File INITIAL_BOARD_FILE_137 = new File(INITIAL_BOARD_PATH, "Sudoku_137.xml");
    private static final File INITIAL_BOARD_FILE_138 = new File(INITIAL_BOARD_PATH, "Sudoku_138.xml");
    private static final File INITIAL_BOARD_FILE_139 = new File(INITIAL_BOARD_PATH, "Sudoku_139.xml");
    private static final File INITIAL_BOARD_FILE_140 = new File(INITIAL_BOARD_PATH, "Sudoku_140.xml");
    private static final File INITIAL_BOARD_FILE_141 = new File(INITIAL_BOARD_PATH, "Sudoku_141.xml");
    private static final File INITIAL_BOARD_FILE_142 = new File(INITIAL_BOARD_PATH, "Sudoku_142.xml");
    private static final File INITIAL_BOARD_FILE_143 = new File(INITIAL_BOARD_PATH, "Sudoku_143.xml");
    private static final File INITIAL_BOARD_FILE_144 = new File(INITIAL_BOARD_PATH, "Sudoku_144.xml");
    private static final File INITIAL_BOARD_FILE_145 = new File(INITIAL_BOARD_PATH, "Sudoku_145.xml");
    private static final File INITIAL_BOARD_FILE_146 = new File(INITIAL_BOARD_PATH, "Sudoku_146.xml");
    private static final File INITIAL_BOARD_FILE_147 = new File(INITIAL_BOARD_PATH, "Sudoku_147.xml");
    private static final File INITIAL_BOARD_FILE_148 = new File(INITIAL_BOARD_PATH, "Sudoku_148.xml");
    private static final File INITIAL_BOARD_FILE_DIABOLICAL = new File(INITIAL_BOARD_PATH, "Sudoku_diabolical-aw.xml");
    private static final File INITIAL_BOARD_FILE_MODERATE = new File(INITIAL_BOARD_PATH, "Sudoku_moderate-aw.xml");
    private static final boolean UPDATE_XML = false;

    private static final File[] BOARD_FILES = {
            INITIAL_BOARD_FILE_1,
            INITIAL_BOARD_FILE_127,
            INITIAL_BOARD_FILE_129,
            INITIAL_BOARD_FILE_130,
            INITIAL_BOARD_FILE_131,
            INITIAL_BOARD_FILE_136,
            INITIAL_BOARD_FILE_137,
            INITIAL_BOARD_FILE_138,
            INITIAL_BOARD_FILE_144,
            INITIAL_BOARD_FILE_146,
            INITIAL_BOARD_FILE_147,
            INITIAL_BOARD_FILE_148,
            INITIAL_BOARD_FILE_DIABOLICAL,
//        INITIAL_BOARD_FILE_126,
//        INITIAL_BOARD_FILE_128,
//        INITIAL_BOARD_FILE_132,
//        INITIAL_BOARD_FILE_132,
//        INITIAL_BOARD_FILE_133,
//        INITIAL_BOARD_FILE_134,
//        INITIAL_BOARD_FILE_135,
//        INITIAL_BOARD_FILE_139,
//        INITIAL_BOARD_FILE_140,
//        INITIAL_BOARD_FILE_141,
//        INITIAL_BOARD_FILE_142,
//        INITIAL_BOARD_FILE_143,
//        INITIAL_BOARD_FILE_145,
//        INITIAL_BOARD_FILE_MODERATE
    };
}
