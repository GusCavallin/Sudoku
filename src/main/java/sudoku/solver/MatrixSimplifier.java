package sudoku.solver;

import sudoku.io.SudokuXmlFormat;
import sudoku.model.*;
import sudoku.model.exceptions.InconsistentBoardException;
import sudoku.solver.exceptions.AlreadyFilledCellException;
import sudoku.solver.exceptions.AlreadyFilledQuadrantException;
import sudoku.solver.exceptions.CellCompletelyBlockedException;
import sudoku.solver.exceptions.NoRoomInQuadrantException;
import sudoku.utils.Log;
import sudoku.utils.Point;
import sudoku.utils.Point3D;
import sudoku.utils.Utils;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.*;

import static sudoku.model.DimensionAxis.X;
import static sudoku.model.DimensionAxis.Y;

/**
 * This class has the main logic to simplify or solve the Sudoku puzzle.<br>
 * It does so by reiterative evaluation of opened and blocked cells across rows, columns, quadrants and depths.
 *
 * @author Gustavo Cavallin
 * Date: Aug 16, 2006
 * Time: 11:02:45 AM
 */
public class MatrixSimplifier
        implements Serializable
{
    private final Matrix matrix;
    private final ModificationTracker modificationTracker;
    private final Log log;
    private BoardComplexity complexity = BoardComplexity.EASY;
    private boolean generateStepByStepSolution;
    private File stepByStepDirectory;

    public MatrixSimplifier(AbstractBoard board, Log log, boolean generateStepByStepSolution)
            throws InconsistentBoardException
    {
        this(new Matrix(board, new ModificationTracker(board.getQuadrantDimension())), log);
        this.generateStepByStepSolution = generateStepByStepSolution;
        if (generateStepByStepSolution) {
            stepByStepDirectory = new File("stepByStep");
            stepByStepDirectory.mkdirs();
        }
    }

    public MatrixSimplifier(Matrix matrix, Log log)
    {
        this.matrix = matrix;
        this.modificationTracker = (ModificationTracker)matrix.getModificationListener();
        this.log = log;
    }

    /**
     * Simplifies or Solves the Sudoku puzzle by reiterative evaluation of opened and blocked cells.
     */
    public Matrix simplify()
            throws AlreadyFilledCellException, AlreadyFilledQuadrantException, NoRoomInQuadrantException, CellCompletelyBlockedException
    {
        while (anyModifiedQuadrants()) {
            while (anyModifiedQuadrants()) {
                log.println("    Quadrant evaluation per depth Started.");
                while (anyModifiedQuadrants()) {
                    evaluateQuadrantsPerDepth();
                    if (generateStepByStepSolution) {generateSolutionStep();}
                }
                log.println("    Quadrant evaluation per depth Complete.");

                // Once quadrant evaluation cannot progress (there are no more modifications possible)
                // rows and columns are evaluated (this is done this way because row/column evaluation
                // is more expensive and MIGHT not be as useful if quadrant evaluation is not exhausted).   <<< TODO INVESTIGATE.
                if (!matrix.isSolved()) {
                    evaluateRowsAndColumns();
                    if (generateStepByStepSolution) {generateSolutionStep();}
                }
            }
            if (!matrix.isSolved()) {
                evaluateQuadrants();
                if (generateStepByStepSolution) {generateSolutionStep();}
            }
        }

        return matrix;
    }

    private void generateSolutionStep()
    {
        try {
            SudokuXmlFormat.writeBoard(matrix.getBoard(), new java.io.File(stepByStepDirectory, matrix.getName() + " (" + matrix.getNumberOfSteps() + ").xml"));
        } catch (IOException e) {
            e.printStackTrace();  // TODO !!!
        }
    }

    private boolean anyModifiedQuadrants()
    {
        return modificationTracker.anyModifiedQuadrants();
    }

    /**
     * Recalculates the number of available (open) cells for every Z in every quadrant
     * and fills every available (open) cell with the number of available cells in the quadrant.
     * This recalculation might result in Filling or Blocking cells.
     * These changes are recalled (modifications are tracked) so a new recalculation is executed (once this one finishes).
     */
    private void evaluateQuadrantsPerDepth()
            throws NoRoomInQuadrantException, AlreadyFilledCellException, AlreadyFilledQuadrantException
    {
        log.println("    Evaluating quadrants per depth...");
        modificationTracker.resetAnyModifiedQuadrants();
        for (int z = 0; z < matrix.getDimension(); z++) {
            if (modificationTracker.isDepthModified(z)) {
                modificationTracker.resetModifiedDepth(z);
                log.println("    - Evaluatind depth: " + z);
                Point quadrant = new Point();
                for (quadrant.y = 0; quadrant.y < matrix.getQuadrantDimension().width(); quadrant.y++) {
                    for (quadrant.x = 0; quadrant.x < matrix.getQuadrantDimension().height(); quadrant.x++) {
                        // Only modified quadrants are evaluated
                        if (modificationTracker.isQuadrantModified(quadrant, z)) {
                            modificationTracker.resetModifiedQuadrant(quadrant, z);
                            List<Point> availableCells = new ArrayList<>();
                            int initialX = quadrant.x * matrix.getQuadrantDimension().width();
                            int finalX = (quadrant.x + 1) * matrix.getQuadrantDimension().width();
                            int initialY = quadrant.y * matrix.getQuadrantDimension().height();
                            int finalY = (quadrant.y + 1) * matrix.getQuadrantDimension().height();

                            // Finds all available cells in quadrant (for the given Z)
                            for (int y = initialY; y < finalY; y++) {
                                for (int x = initialX; x < finalX; x++) {
                                    if (!matrix.isCell3DBlocked(x, y, z)) {
                                        availableCells.add(new Point(x, y));
                                    }
                                }
                            }

                            if (availableCells.size() == 0) {
                                throw new NoRoomInQuadrantException(quadrant, z, matrix.getInProgressBoard());
                            }

                            if (availableCells.size() == 1) {
                                // Since there is only one cell available, it is set as FULL.
                                Point p = availableCells.get(0);
                                matrix.setCellAsFull3D(Point3D.toPoint3D(p, z));
                            } else if (availableCells.size() == 2) {
                                // There are only two cells available
                                Point p1 = availableCells.get(0);
                                Point p2 = availableCells.get(1);

                                // Sets the two cells with the number of available cells (which is two)
                                matrix.setValue(Point3D.toPoint3D(p1, z), availableCells.size());
                                matrix.setValue(Point3D.toPoint3D(p2, z), availableCells.size());

                                // If the two available cells happen to be aligned, the direction (DimensionAxis) in which they
                                // are aligned gets blocked because no other cell in that DimensionAxis can contain that number.
                                if (p1.x == p2.x) {
                                    matrix.setBlockedThruDimension(Y, Point3D.toPoint3D(p1, z), p2.y);
                                } else if (p1.y == p2.y) {
                                    matrix.setBlockedThruDimension(X, Point3D.toPoint3D(p1, z), p2.x);
                                }
                            } else {
                                // For amounts of available cells bigger than two, we just update the available cells
                                // with the number of available cells in the quadrant.
                                for (Point p : availableCells) {
                                    if (!matrix.isCell3DBlocked(p.x, p.y, z)) {
                                        matrix.setValue(Point3D.toPoint3D(p, z), availableCells.size());
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        matrix.increaseQuadrantsPerDepthStepCounter();
        log.println("    Evaluating quadrants per depth DONE.");
    }

    /**
     * These changes are recalled (modifications are tracked) so a new recalculation is executed (once this one finishes).
     * ## To solve Sudoku 128
     */
    private void evaluateQuadrants()
    {
        log.println("Evaluating quadrants... ");
        Point quadrant = new Point();
        for (quadrant.y = 0; quadrant.y < matrix.getQuadrantDimension().width(); quadrant.y++) {
            for (quadrant.x = 0; quadrant.x < matrix.getQuadrantDimension().height(); quadrant.x++) {
                // if (isThereAnyModifiedDepthInQuadrant(quadrant)) {   // Does not work
                Map<Point, List<Integer>> moreThan2ChancesMap = new HashMap<>();
                int initialX = quadrant.x * matrix.getQuadrantDimension().width();
                int finalX = (quadrant.x + 1) * matrix.getQuadrantDimension().width();
                int initialY = quadrant.y * matrix.getQuadrantDimension().height();
                int finalY = (quadrant.y + 1) * matrix.getQuadrantDimension().height();

                for (int y = initialY; y < finalY; y++) {
                    for (int x = initialX; x < finalX; x++) {
                        Point3D p = null;
                        for (int z = 0; z < matrix.getDimension(); z++) {
                            p = new Point3D(x, y, z);
                            if (matrix.isCell3DOpen(p)) {
                                List<Integer> zValues = moreThan2ChancesMap.computeIfAbsent(p.get2DPoint(), k -> new ArrayList<>());
                                // Adds to the list for the cell the z with a possibility of .5 or more
                                zValues.add(z);
                            }
                        }
                        assert p != null;
                        List<Integer> zValues = moreThan2ChancesMap.get(p.get2DPoint());
                        if (zValues != null && zValues.size() > 2) {
                            moreThan2ChancesMap.remove(p.get2DPoint());
                        }
                    }
                }

                if (moreThan2ChancesMap.size() >= 2) {
                    Point[] keyArray = moreThan2ChancesMap.keySet().toArray(new Point[0]);

                    // Finding all the possible pairs of cells with 0.2 probability.
                    for (int i = 0; i < moreThan2ChancesMap.size() - 1; i++) {
                        Point point1 = keyArray[i];

                        for (int j = i + 1; j < moreThan2ChancesMap.size(); j++) {
                            Point point2 = keyArray[j];

                            List<Integer> firstPointList = moreThan2ChancesMap.get(point1);
                            List<Integer> secondPointList = moreThan2ChancesMap.get(point2);

                            if (firstPointList.size() == 2 && firstPointList.equals(secondPointList)) {
                                int z1 = firstPointList.get(0);
                                int z2 = firstPointList.get(1);

                                matrix.setQuadrantAsBlockedExcept2(Point3D.toPoint3D(point1, z1), Point3D.toPoint3D(point2, z2));
                                increaseComplexity(BoardComplexity.MODERATE);
                            }
                        }
                    }
                }
            }
        }
        matrix.increaseQuadrantsStepCounter();
        log.println("Evaluating quadrants DONE.");
    }

    private void increaseComplexity(BoardComplexity complexity)
    {
        if (this.complexity.lowerThan(complexity)) {
            this.complexity = complexity;
        }
    }

    /**
     * Evaluates rows and columns.
     */
    private void evaluateRowsAndColumns()
            throws AlreadyFilledCellException, AlreadyFilledQuadrantException, CellCompletelyBlockedException
    {
        log.println("  Evaluating rows and columns...");

        for (int coordinate = 0; coordinate < matrix.getDimension(); coordinate++) {
            evaluateThruDimension(X, coordinate);
            evaluateThruDimension(Y, coordinate);
        }
        matrix.increaseRowsAndColumnsStepCounter();
        log.println("  Evaluating rows and columns DONE.");
    }

    /**
     * Evaluates a row or a column by finding cells with only one possible value to set them as Filled
     * and by looking for pairs of cells occupied by 2 numbers with 0.5 probability of occurrence
     * to Block other cells throughout the Z axis.
     */
    private void evaluateThruDimension(DimensionAxis dimension, int coordinate)
            throws AlreadyFilledCellException, AlreadyFilledQuadrantException, CellCompletelyBlockedException
    {
        int initialX = coordinate;
        int finalX = coordinate;
        int initialY = coordinate;
        int finalY = coordinate;

        if (dimension == X) {
            // Iterate along X axis
            initialX = 0;
            finalX = matrix.getDimension() - 1;
        } else {
            // Iterate along Y axis
            initialY = 0;
            finalY = matrix.getDimension() - 1;
        }

        Map<Point, List<Point3D>> openCells = new HashMap<>();
        Map<Point, List<Integer>> only2ChancesMap = new HashMap<>(); // Or onlyHalfPossibility
        Integer[] numberOfOpenCellsForZ = new Integer[matrix.getDimension()];

        for (int y = initialY; y <= finalY; y++) {
            for (int x = initialX; x <= finalX; x++) {
                boolean atLeastOneCellFullOrNotBlocked = false;
                // Here I am standing at a particular cell. Next I am iterating through all values that cell can hold.
                for (int z = 0; z < matrix.getDimension(); z++) {
                    if (matrix.isCell3DFull(x, y, z)) {
                        // The Cell is Full. There is nothing else to do with this Cell and Value.
                        atLeastOneCellFullOrNotBlocked = true;
                        // Go to next CELL (this will stop the z iteration).
                        break;
                    }
                    if (matrix.isCell3DOpen(x, y, z)) {
                        // A cell is Open (or NOT Blocked (because it is NOT Full)).
                        if (numberOfOpenCellsForZ[z] == null) numberOfOpenCellsForZ[z] = 0;
                        numberOfOpenCellsForZ[z] = numberOfOpenCellsForZ[z] + 1;
                        atLeastOneCellFullOrNotBlocked = true;
                        Point3D p = new Point3D(x, y, z);

                        // Filling lists of all possible values in each open cell.
                        List<Point3D> allPossibleValues = openCells.computeIfAbsent(p.get2DPoint(), k -> new ArrayList<>());
                        // Adds the possible value to the list for the empty (open) cell (z is the possible value to occupy the cell)
                        allPossibleValues.add(p);

                        // Filling lists of values with 0.5 possibility of occurrence in each open cell.
                        if (matrix.getValue(p) == 2) {
                            List<Integer> valuesWithHalfPossibility = only2ChancesMap.computeIfAbsent(p.get2DPoint(), k -> new ArrayList<>());
                            // Adds to the list the cell with a possibility of 0.5 for the given z
                            valuesWithHalfPossibility.add(z);
                        }
                    }
                }
                if (!atLeastOneCellFullOrNotBlocked) {
                    log.println("WARNING: Cell \" + x + \", \" + y + \" is Completely BLOCKED!"); // This is wrong because some number must be filling this cell
                    throw new CellCompletelyBlockedException(x, y);
                }
//                if (!atLeastOneCellNotBlockedOrFull) {
//                    throw new SolverException("There must be at least one cell not blocked or full at the location (" + x + ", " + y + ").");
//                }
            }
        }

        // Looking for cells with only one possible value (only one cell in the z dimension is not blocked)
        for (List<Point3D> allPossibleValues : openCells.values()) {
            // For each "empty" cell, I check whether there is only one possible value.
            if (allPossibleValues.size() == 1) {
                // Since the cell has only one value possible (even if the row/column has two spots open).
                // This z must be filled (z is the value for the cell)
                Point3D p = allPossibleValues.get(0);
                matrix.setCellAsFull3D(p);
            }
        }

        // Looking for pairs of cells occupied by 2 numbers with 0.5 probability of occurrence.
        if (only2ChancesMap.size() >= 2) {
            Point[] keyArray = only2ChancesMap.keySet().toArray(new Point[0]);

            // Finding all the possible pairs of cells with 0.5 probability.
            for (int i = 0; i < only2ChancesMap.size() - 1; i++) {
                Point cell1 = keyArray[i];

                for (int j = i + 1; j < only2ChancesMap.size(); j++) {
                    Point cell2 = keyArray[j];

                    if (matrix.getQuadrant(cell1).equals(matrix.getQuadrant(cell2))) {
                        // Both cells are in the same quadrant (and on the same DimensionAxis).
                        List<Integer> firstCellList = only2ChancesMap.get(cell1);
                        List<Integer> secondCellList = only2ChancesMap.get(cell2);
                        List<Integer> intersection = Utils.intersection(firstCellList, secondCellList);
                        if (intersection.size() == 2) {
                            // If two cells in a same quadrant have the same two values, each with a probability of .5
                            // then, only those two values can occupy those two cells.
                            // --- No other cell in the DimensionAxis can carry any of the two values. But this is resolved in evaluateQuadrantsPerDepth() ---
                            int z1 = intersection.get(0);
                            int z2 = intersection.get(1);
                            matrix.setBlockedThruDimension(DimensionAxis.Z, Point3D.toPoint3D(cell1, z1), z2);
                            matrix.setBlockedThruDimension(DimensionAxis.Z, Point3D.toPoint3D(cell2, z1), z2);
                        }
                    }
                }
            }
        }

        // If there is only one cell with an opening for a given z (in a row or column)
        // that cell must set as full, because the z must be inserted somewhere in that row or column
        // (and since this is the only possibility, it must go there).
        // This is new for Solver version 6.0
        for (int z = 0; z < matrix.getDimension(); z++) {
            if (numberOfOpenCellsForZ[z] != null && numberOfOpenCellsForZ[z] == 1) {
                for (int y = initialY; y <= finalY; y++) {
                    for (int x = initialX; x <= finalX; x++) {
                        if (matrix.isCell3DOpen(x, y, z)) {
                            matrix.setCellAsFull3D(x, y, z);
                        }
                    }
                }
            }
        }
    }

    public BoardComplexity getComplexity()
    {
        return complexity;
    }

    /**
     * Solves the Sudoku puzzle by reiterative evaluation of opened and blocked cells.
     *
    public void solve() {
        log.println("Solving puzzle (v" + VERSION + "):");
        while (anyModifiedQuadrants) {
            log.println("    Quadrant evaluation per depth started.");
            while (anyModifiedQuadrants) {
                evaluateQuadrantsPerDepth();
            }
            log.println("    Quadrant evaluation per depth complete.");

            // Once quadrant evaluation cannot progress (there are no more modifications possible),
            // rows and columns are evaluated (this is done this way because row/column evaluation
            // is more expensive and MIGHT not be as useful if quadrant evaluation is not exhausted).   <<< INVESTIGATE.
            evaluateRowsAndColumns();     // This cannot be performed one after the other!!!
            evaluateQuadrants();
        }
    } /* */
}
