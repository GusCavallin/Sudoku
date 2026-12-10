package sudoku.generator;

import sudoku.generator.exceptions.BoardHasNoSolutionException;
import sudoku.generator.exceptions.BoardOfInterestException;
import sudoku.generator.exceptions.NoMoreOpenCellsException;
import sudoku.model.Board;
import sudoku.model.BoardComplexity;
import sudoku.model.Matrix;
import sudoku.model.breadthfirst.MatrixTreeNode;
import sudoku.model.QuadrantDimension;
import sudoku.model.exceptions.InvalidValueOnCellException;
import sudoku.model.exceptions.SudokuException;
import sudoku.solver.BreadthFirst;
import sudoku.solver.MatrixSimplifier;
import sudoku.solver.ModificationTracker;
import sudoku.solver.Solver;
import sudoku.solver.exceptions.AlternativeSolutionFoundException;
import sudoku.solver.exceptions.SolverException;
import sudoku.utils.Log;
import sudoku.utils.Point3D;
import sudoku.utils.RandomGenerator;
import sudoku.utils.StopWatch;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 21, 2006
 * Time: 1:58:35 PM
 */
public class BoardGenerator
        implements Serializable
{
    private final QuadrantDimension quadrantDimension;
    private final RandomGenerator random;
    private final String boardName;
    private final Log log;
    private Matrix matrix;
    private Board generatedBoard;
    private BoardComplexity complexity;

    /*
    public BoardGenerator(int quadrantWidth, int quadrantHeight)
    {
        this(quadrantWidth, quadrantHeight, DEFAULT_SEED, Log.ignoreLog);
    } /* */

    public BoardGenerator(int quadrantWidth, int quadrantHeight, long seed, Log log)
    {
        quadrantDimension = new QuadrantDimension(quadrantWidth, quadrantHeight);
        random = new RandomGenerator(seed);
        boardName = "Generated Board #" + random.getRandomSeed();
        this.log = log;
    }

    public Board generateBoard(BoardComplexity maximumComplexity)
            throws BoardHasNoSolutionException, AlternativeSolutionFoundException, NoMoreOpenCellsException, InvalidValueOnCellException, BoardOfInterestException
    {
        StopWatch stopWatch = new StopWatch();
        Board board = generateBoardByRandomAddition(maximumComplexity);

        ReductionsEvaluator be = new ReductionsEvaluator(board, maximumComplexity, 2, log);   // TODO: Maximum depth: 1  -->  Increasing the depth does not help... (I forgot why)

        //TreeNode reducedMatricesTree =
        be.searchRandomMatrixReductions();
        Board reducedBoard = (Board)be.getDeepestNode().getAbstractBoard();

        try {
            log.println("* Non-reduced board (empty cells: " + board.countEmptyCells() + "): " + board);
            Solver solver = new Solver(board);
            solver.solve();
            Board solutionBoard = solver.getBoard();
            log.println("* Reduced board (empty cells: " + reducedBoard.countEmptyCells() + "): " + reducedBoard);
            solver = new Solver(reducedBoard);
            solver.solve();
            Board solutionReducedBoard = solver.getBoard();

            if (!solutionBoard.equals(solutionReducedBoard)) {
                log.println("*** SOLUTIONS for non-reduced and reduced board ARE DIFFERENT.");
                log.println("* Non-reduced board solution: " + solutionBoard);
                log.println("* Reduced board solution: " + solutionReducedBoard);
            }
            log.println("Board generation complete. Total elapsed time: " + stopWatch.getElapsedTime() + ".\n");
        } catch (SudokuException exc) {
            log.println("UNEXPECTED EXCEPTION: ", exc);
        }

        return reducedBoard;  // Returns reduced board
    }

    /**
     * This method generates a board by adding a number in a cell at a time
     * from the available possibilities (given by openCells) until a solution can be found.
     * <p>
     * A number can look possible and still leave the board with no solution; every number
     * added after it then fails, until no possibility is left (common on large boards). In
     * that case the board is generated again, adding only numbers from a random complete
     * solution, so it cannot get stuck. Seeds that never get stuck make the same board as
     * before this fallback existed.
     */
    public Board generateBoardByRandomAddition(BoardComplexity maximumComplexity)
            throws NoMoreOpenCellsException, InvalidValueOnCellException, BoardOfInterestException
    {
        StopWatch stopWatch = new StopWatch();
        matrix = new Matrix(boardName, quadrantDimension);
        generatedBoard = new Board(boardName, quadrantDimension);
        log.println("Board generation started...");

        try {
            complexity = addCells(maximumComplexity, null);
        } catch (NoMoreOpenCellsException exc) {
            log.println("No more open cells (empty cells: " + generatedBoard.countEmptyCells() + "). Generating again from a complete solution...");
            int[][] solution = new RandomSolution(quadrantDimension, random).fill();
            matrix = new Matrix(boardName, quadrantDimension);
            generatedBoard = new Board(boardName, quadrantDimension);
            complexity = addCells(maximumComplexity, solution);
        }
        // while (addCells(maximumComplexity) == Solver.SOLUTION_NOT_FOUND) {}

        log.println("Generation complete. Complexity: " + complexity + ". Elapsed time: " + stopWatch.getElapsedTime() + ".\n");
        return generatedBoard;
    }

    public BoardComplexity getComplexity() {
        return complexity;
    }

    /**
     * Adds numbers until the board can be solved. With a solution, only its numbers are
     * candidates; without one (null), any number still possible is.
     */
    private BoardComplexity addCells(BoardComplexity maximumComplexity, int[][] solution)
            throws NoMoreOpenCellsException, InvalidValueOnCellException, BoardOfInterestException
    {
        BoardComplexity complexity = BoardComplexity.SOLUTION_NOT_FOUND;
        int step = 0;
        List<Point3D> openCells = openCells(solution);
        List<Point3D> skippedCells  = new ArrayList<>();
        do {
            Point3D nextCell = null;
            try {
                nextCell = getNextCell(openCells);
                log.println("*** Cell " + nextCell + " will be set (value: " + (nextCell.z + 1) + ", step: " + (step + 1) + ") ***");

                Matrix analysisMatrix = new Matrix(matrix, new ModificationTracker(quadrantDimension)); // Copies previous matrix to try a new cell.
                analysisMatrix.setCellAsFull3D(nextCell);

                MatrixSimplifier ms = new MatrixSimplifier(analysisMatrix, Log.ignoreLog());
                analysisMatrix = ms.simplify();

                // If no exception has been thrown, the board is updated to include the new cell.
                generatedBoard.setCell(nextCell);
                matrix = analysisMatrix;
                openCells = openCells(solution);

                if (analysisMatrix.isSolved()) {
                    complexity = ms.getComplexity();
                } else {
                    // complexity = BoardComplexity.SOLUTION_NOT_FOUND;   // complexity remains unchanged.
                    if (maximumComplexity == BoardComplexity.DIFFICULT) {
                        // Attempts to resolve the puzzle by using the BreadthFirst algorithm
                        BreadthFirst breadthFirst = new BreadthFirst(analysisMatrix, 3, Log.ignoreLog()); // TODO: Maximum depth: 1  -->  Increasing the depth does not help...
                        List<MatrixTreeNode> solutions = breadthFirst.searchSolutionNode();
                        if (!solutions.isEmpty()) {
                            complexity = BoardComplexity.DIFFICULT;
                        }
                    }
                }

                step++;
                log.println("   Initial " + generatedBoard);
                if (complexity == BoardComplexity.SOLUTION_NOT_FOUND) {
                    log.println("   Solution Not Found at step " + step + ". Empty cells: " + generatedBoard.countEmptyCells());
                    log.println("   " + matrix.getInProgressBoard());
                } else {
                    log.println("   Solution FOUND: " + complexity + " (Step: " + step + ", Nbr of Steps: " + matrix.getNumberOfSteps() + ", Skipped cells: " + skippedCells.size() + ", Empty cells: " + generatedBoard.countEmptyCells() + ").");
                }

                if (CAPTURE_BOARD_FOR_DEBUGGING &&
                        (random.getRandomSeed() == 1356640512 && step == 23
                        || random.getRandomSeed() == 1671068102 && step == 29)
                        ) {
                    throw new BoardOfInterestException(generatedBoard);
                }

            } catch (AlternativeSolutionFoundException exc) {
                // Acknowledging solver exception: Another cell must be chosen.
                printTempBoard(nextCell);
                log.println("   EXCEPTION: Board with ALTERNATIVE solutions.");
                // log.flush(); // TODO Debugging
            } catch (SolverException exc) {
                // Acknowledging solver exception: Another cell must be chosen.
                printTempBoard(nextCell);
                log.println("   EXCEPTION: The board is INCONSISTENT. (Problem found: " + exc.getMessage() + ")");
                // log.flush(); // TODO Debugging
                // We remove the cell from the openCells to avoid choosing it again in the next immediate iteration (and not afterwards).
                openCells.remove(nextCell);
                skippedCells.add(nextCell);
            }
        } while (complexity == BoardComplexity.SOLUTION_NOT_FOUND);

        return complexity;
    }

    private void printTempBoard(Point3D nextCell)
    {
        try {
            Board tempBoard = new Board(generatedBoard);
            tempBoard.setCell(nextCell);
            log.println("   (Temporary) Initial " + tempBoard);
        }
        catch (SudokuException e) {
            log.println("   EXCEPTION: " + e.getMessage());
        }
    }

    /** The numbers that can still be added: every open one, or only the solution's. */
    private List<Point3D> openCells(int[][] solution)
    {
        List<Point3D> openCells = matrix.getOpenCells();
        if (solution != null) {
            openCells.removeIf(cell -> cell.z != Matrix.valueToZ(solution[cell.x][cell.y]));
        }
        return openCells;
    }

    private Point3D getNextCell(List<Point3D> openCells)
            throws NoMoreOpenCellsException
    {
        if (openCells.size() == 0) {
            throw new NoMoreOpenCellsException(generatedBoard, random.getRandomSeed());
        }
        return openCells.get(random.nextInt(openCells.size()));
    }

    private final static boolean CAPTURE_BOARD_FOR_DEBUGGING = false;
}
