package sudoku.model;

import sudoku.model.exceptions.InconsistentBoardException;
import sudoku.solver.ModificationListener;
import sudoku.solver.exceptions.AlreadyFilledCellException;
import sudoku.solver.exceptions.AlreadyFilledQuadrantException;
import sudoku.solver.exceptions.SolverException;
import sudoku.utils.Point;
import sudoku.utils.Point3D;

import java.util.ArrayList;
import java.util.List;

import static sudoku.model.DimensionAxis.*;

/**
 * The Sudoku representation consists of a list of boards (a matrix). There is one board for each Value (or number).
 * Every depth in the Z dimension is a board for a different value (being z + 1 the value).
 * Every cell stores a digit that represents the possibility of occurrence for the value.
 * The digit also represents the amount of possible/open cells for that value in the quadrant.
 * Therefore, a cell containing a 0 means that the value cannot be placed in that cell (BLOCKED cell),
 * a cell containing a 1 means that the value (the given z coordinate) must occupy that cell (FULL cell),
 * and any other number will indicate a "probability" of occurrence (the lower the number, the bigger the probability).
 *
 * @author Gustavo L. Cavallin
 * Date: Aug 15, 2006
 * Time: 10:09:47 PM
 */
public class Matrix
        extends AbstractBoard
{
    private int[][][] matrix;
    private final ModificationListener modificationListener;
    private NumberOfSteps numberOfSteps;

    public Matrix(String name, QuadrantDimension quadrantDimension)
    {
        super(name, quadrantDimension);
        initMatrix(quadrantDimension);
        this.modificationListener = new ModificationListener.ModificationListenerVoidImpl();
    }

    public Matrix(AbstractBoard board, ModificationListener modificationListener)
            throws InconsistentBoardException
    {
        super(board.getName(), board.getQuadrantDimension());
        initMatrix(board.getQuadrantDimension());
        this.modificationListener = modificationListener;
        populate(board);
    }

    /**
     * Copy Constructor
     */
    public Matrix(Matrix matrix, ModificationListener modificationListener)
    {
        super(matrix.getName(), matrix.getQuadrantDimension());
        initMatrix(matrix.getQuadrantDimension());
        this.modificationListener = modificationListener;
        copyMatrix(matrix);
    }

    /**
     * A fast copy implementation: Does not mark the matrix as modified when setting the values.
     */
    private void copyMatrix(Matrix matrix)
    {
        this.hashCode = matrix.hashCode();
        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                for (int z = 0; z < getDimension(); z++) {
                    setValue(x, y, z, matrix.getValue(x, y, z));
                }
            }
        }
        numberOfSteps = new NumberOfSteps(matrix.numberOfSteps);
    }

    private void initMatrix(QuadrantDimension quadrantDimension)
    {
        int boardDimension = quadrantDimension.width() * quadrantDimension.height();
        // Creates the representation matrix.
        matrix = new int[boardDimension][boardDimension][boardDimension];
        reset();
    }

//    private void setModificationListener(ModificationListener modificationListener)
//    {
//        this.modificationListener = modificationListener;
//    }

//    public ModificationListener getModificationListener()
//    {
//        return modificationListener;
//    }

    /**
     * Resets the representation.
     * Every number (z) on every cell (x, y) has 1 out of 9 chances to occupy that cell.
     * The total possible chances (9) are stored in each entry of the matrix.
     */
    public void reset()
    {
        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                for (int z = 0; z < getDimension(); z++) {
                    matrix[x][y][z] = getDimension();
                }
            }
        }
        numberOfSteps = new NumberOfSteps(); // Resetting and initializing Number of Steps
    }

    public boolean isCellFilled(int x, int y)
    {
        for (int z = 0; z < getDimension(); z++) {
            if (isCell3DFull(x, y, z)) {
                return true;
            }
        }
        return false;
    }

    public boolean isSolved()
    {
        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                for (int z = 0; z < getDimension(); z++) {
                    if (!isCell3DFull(x, y, z) && !isCell3DBlocked(x, y, z)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Sets a cell as BLOCKED and marks the modified quadrant to be recalculated.
     */
    private void setCell3DAsBlocked(Point3D p)
    {
        setCell3DAsBlocked(p.x, p.y, p.z);
    }

    /**
     * Sets a cell as BLOCKED and marks the modified quadrant to be recalculated.
     */
    private void setCell3DAsBlocked(int x, int y, int z)
    {
        if (!isCell3DBlocked(x, y, z)) {
            matrix[x][y][z] = BLOCKED;
            modificationListener.setModifiedQuadrant(true, getQuadrant(x, y), z);
        }
    }

    /**
     * Populates the board setting as Filled the cells given in the initial board.
     */
    private void populate(AbstractBoard board)
            throws InconsistentBoardException
    {
        try {
            for (int y = 0; y < board.getDimension(); y++) {
                for (int x = 0; x < board.getDimension(); x++) {
                    if (board.isCellFilled(x, y)) {
                        setCellAsFull3D(x, y, valueToZ(board.getCell(x, y)));
                    }
                }
            }
        } catch (SolverException exc) {
            throw new InconsistentBoardException(board, exc);
        }
    }

    public void setCell(int x, int y, int value)
            throws AlreadyFilledCellException, AlreadyFilledQuadrantException
    {
        setCellAsFull3D(x, y, valueToZ(value));
    }

    /**
     * Sets the cell as FULL and blocks all cells in the three axis and in the same quadrant.
     */
    public void setCellAsFull3D(int x, int y, int z)
            throws AlreadyFilledCellException, AlreadyFilledQuadrantException
    {
        setCellAsFull3D(new Point3D(x, y, z));
    }

    /**
     * Sets the cell as FULL and blocks all cells in the three axis and in the same quadrant.
     */
    public void setCellAsFull3D(Point3D p)
            throws AlreadyFilledCellException, AlreadyFilledQuadrantException
    {
        hashCode -= getCellHashCode(p.x, p.y);
//        if (verifyQuadrant(p)) {
//            throw new AlreadyFilledQuadrantException();
//        }
        matrix[p.x][p.y][p.z] = FULL;
        for (DimensionAxis d: DimensionAxis.values()) {
            setBlockedThruDimension(d, p);
        }
        setQuadrantAsBlocked(p);
        hashCode += getCellHashCode(p.x, p.y);
    }

    /**
     * Returns a String representation of this object.
     */
    public String toString()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("Representation:\n");
        for (int z = 0; z < getDimension(); z++) {
            sb.append(toStringAtDepth(z));
        }
        return sb.toString();
    }

    /**
     * Returns a String representation for the given depth of the matrix.
     */
    public String toStringAtDepth(int z)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("> Depth ");
        sb.append(z);
        sb.append(" (value: ");
        sb.append(zToValue(z));
        sb.append("):\n");
        for (int y = 0; y < getDimension(); y++) {
            sb.append("\t");
            for (int x = 0; x < getDimension(); x++) {
                if (isCell3DFull(x, y, z)) {
                    sb.append("#");
                } else {
                    sb.append(matrix[x][y][z]);
                }
                if (x != matrix[0].length - 1) {
                    if (x % quadrantDimension.width() == quadrantDimension.width() - 1) {
                        sb.append(" | ");
                    } else {
                        sb.append(", ");
                    }
                }
            }
            sb.append("\n");
            if (y != getDimension() - 1) {
                if (y % quadrantDimension.height() == quadrantDimension.height() - 1) {
                    sb.append("\t");
                    for (int i = 0; i < getDimension() * 3; i++) {
                        sb.append("-");
                    }
                    sb.append("\n");
                }
            }
        }
        sb.append("\n");
        return sb.toString();
    }

    /**
     * Returns the dimension of the representation matrix.
     * (The representation matrix is square).
     */
    public int getDimension()
    {
        return matrix.length;
    }

    /**
     * Returns the quadrant that the specified point belongs to.
     */
    public Point getQuadrant(Point3D p)
    {
        return getQuadrant(p.get2DPoint());
    }

    public boolean isCell3DBlocked(int x, int y, int z)
    {
        return matrix[x][y][z] == BLOCKED;
    }

    public boolean isCell3DFull(int x, int y, int z)
    {
        return matrix[x][y][z] == FULL;
    }

    public boolean isCell3DOpen(Point3D p)
    {
        return isCell3DOpen(p.x, p.y, p.z);
    }

    public boolean isCell3DOpen(int x, int y, int z)
    {
        // This means there is more than 1 value possible for this x, y cell (FULL == 1).
        return matrix[x][y][z] > FULL;
    }

    /**
     * Blocks all cells in the quadrant of the given coordinate except the cell specified by the given coordinate.
     */
    private void setQuadrantAsBlocked(Point3D coordinate)
            throws AlreadyFilledQuadrantException
    {
        Point quadrant = getQuadrant(coordinate.get2DPoint());
        int initialX = quadrant.x * quadrantDimension.width();
        int finalX = (quadrant.x + 1) * quadrantDimension.width();
        int initialY = quadrant.y * quadrantDimension.height();
        int finalY = (quadrant.y + 1) * quadrantDimension.height();

        for (int y = initialY; y < finalY; y++) {
            for (int x = initialX; x < finalX; x++) {
                if (isCell3DFull(x, y, coordinate.z) && coordinate.x != x && coordinate.y != y) {
                    throw new AlreadyFilledQuadrantException(coordinate, quadrant);
                } else if (coordinate.x != x && coordinate.y != y && !isCell3DBlocked(x, y, coordinate.z)) {
                    matrix[x][y][coordinate.z] = BLOCKED;
                }
            }
        }
        modificationListener.setModifiedQuadrant(false, quadrant, coordinate.z);
    }

    /**
     * Blocks all cells in the quadrant of the given coordinate except the cell specified by the given coordinate.
     */
    public void setQuadrantAsBlockedExcept2(Point3D coordinate1, Point3D coordinate2)
    {
        Point quadrant = getQuadrant(coordinate1);
        int initialX = quadrant.x * quadrantDimension.width();
        int finalX = (quadrant.x + 1) * quadrantDimension.width();
        int initialY = quadrant.y * quadrantDimension.height();
        int finalY = (quadrant.y + 1) * quadrantDimension.height();

        for (int y = initialY; y < finalY; y++) {
            for (int x = initialX; x < finalX; x++) {
                if (!(x == coordinate1.x && y == coordinate1.y) && !(x == coordinate2.x && y == coordinate2.y)) {
                    setCell3DAsBlocked(x, y, coordinate1.z);
                    setCell3DAsBlocked(x, y, coordinate2.z);
                }
            }
        }
    }

    /**
     * Sets all elements to BLOCKED across the given dimension (or axis) skipping the specified coordinate.
     */
    private void setBlockedThruDimension(DimensionAxis dimension, Point3D coordinate)
            throws AlreadyFilledCellException
    {
        setBlockedThruDimension(dimension, coordinate, NO_SECOND_COORDINATE);
    }

    /**
     * Sets all elements to BLOCKED across the given dimension skipping the two specified cells.
     * (The second cell is calculated given the two other coordinates of the first cell, which are constant through the dimension).
     */
    public void setBlockedThruDimension(DimensionAxis dimension, Point3D cell1, int secondCoordinate)
            throws AlreadyFilledCellException
    {
        int initialX = cell1.x;
        int finalX = cell1.x;
        int initialY = cell1.y;
        int finalY = cell1.y;
        int initialZ = cell1.z;
        int finalZ = cell1.z;

        switch (dimension) {
            case X: // Iterate along X axis
                initialX = 0;
                finalX = getDimension() - 1;
                break;
            case Y: // Iterate along Y axis
                initialY = 0;
                finalY = getDimension() - 1;
                break;
            default: // Iterate along Z axis
                initialZ = 0;
                finalZ = getDimension() - 1;
        }

        for (int z = initialZ; z <= finalZ; z++) {
            for (int y = initialY; y <= finalY; y++) {
                for (int x = initialX; x <= finalX; x++) {
                    if (isCell3DFull(x, y, z) && !(x == cell1.x && y == cell1.y && z == cell1.z)) {
                        throw new AlreadyFilledCellException(dimension, cell1, secondCoordinate, x, y, getInProgressBoard());
                    }
                    if (!(x == cell1.x && y == cell1.y && z == cell1.z) &&
                            !(dimension == X && x == secondCoordinate ||
                              dimension == Y && y == secondCoordinate ||
                              dimension == Z && z == secondCoordinate)) {
                        setCell3DAsBlocked(x, y, z);
                    }
                }
            }
        }
    }

    /**
     * Returns the "in progress board" that this object represents.
     */
    public InProgressBoard getInProgressBoard()
    {
        InProgressBoard board = new InProgressBoard(name, quadrantDimension);
        for (int z = 0; z < getDimension(); z++) {
            for (int y = 0; y < getDimension(); y++) {
                for (int x = 0; x < getDimension(); x++) {
                    if (!isCell3DBlocked(x, y, z)) {
                        board.setCell(x, y, zToValue(z));
                    }
                }
            }
        }
        return board;
    }

    public static int valueToZ(int value)
    {
        return value - 1;
    }

    public static int zToValue(int z)
    {
        return z + 1;
    }

    public void setValue(Point3D p, int value)
    {
        matrix[p.x][p.y][p.z] = value;
    }

    public void setValue(int x, int y, int z, int value)
    {
        matrix[x][y][z] = value;
    }

    public int getValue(Point3D p)
    {
        return matrix[p.x][p.y][p.z];
    }

    public int getValue(int x, int y, int z)
    {
        return matrix[x][y][z];
    }

    /**
     * Returns the value represented by the given Z coordinate.
     */
    public int getCell(int x, int y)
    {
        for (int z = 0; z < getDimension(); z++) {
            if (isCell3DFull(x, y, z)) {
                return zToValue(z);
            }
        }
        return AbstractBoard.EMPTY_CELL;
    }

    public ModificationListener getModificationListener()
    {
        return modificationListener;
    }

    public List<Point3D> getCellCoordinatesWithValue(int value)
    {
        List<Point3D> list = new ArrayList<>();
        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                for (int z = 0; z < getDimension(); z++) {
                    if (matrix[x][y][z] == value) {
                        list.add(new Point3D(x, y, z));
                    }
                }
            }
        }
        return list;
    }

    public List<Point3D> getOpenCells()
    {
        List<Point3D> list = new ArrayList<>();
        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                for (int z = 0; z < getDimension(); z++) {
                    if (matrix[x][y][z] != BLOCKED && matrix[x][y][z] != FULL) {
                        list.add(new Point3D(x, y, z));
                    }
                }
            }
        }
        return list;
    }

    public boolean equals(Object obj)
    {
        if (!(obj instanceof Matrix)) {
            return false;
        }
        Matrix m = (Matrix)obj;
        if (!getQuadrantDimension().equals(m.getQuadrantDimension())) {
            return false;
        }

        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                for (int z = 0; z < getDimension(); z++) {
                    if (matrix[x][y][z] != m.matrix[x][y][z]) {
//                        System.out.println("matrices are different...");
                        return false;
                    }
                }
            }
        }
//        System.out.println("matrices are EQUAL...");
        return true;
    }

    public void increaseRowsAndColumnsStepCounter()
    {
        numberOfSteps.rowsAndColumnsSteps++;
    }

    public void increaseQuadrantsStepCounter()
    {
        numberOfSteps.quadrantsSteps++;
    }

    public void increaseQuadrantsPerDepthStepCounter()
    {
        numberOfSteps.quadrantsPerDepthSteps++;
    }

    public NumberOfSteps getNumberOfSteps()   // TODO: This value is not always being calculated correctly. I think I am carrying previous iterations...
    {
        return numberOfSteps;
    }

    private final static int FULL = 1;  // FULL must be 1.
    private final static int BLOCKED = 0;
    private final static int NO_SECOND_COORDINATE = -1;
}
