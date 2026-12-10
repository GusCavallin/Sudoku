package sudoku.solver.exceptions;

import sudoku.utils.Point;
import sudoku.model.InProgressBoard;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 16, 2006
 * Time: 12:48:02 AM
 */
public class NoRoomInQuadrantException
    extends SolverException
{
    public NoRoomInQuadrantException(Point quadrant, int depth, InProgressBoard inProgressBoard)
    {
        super("There must be available cells in the quadrant " + quadrant + " for the depth: " + depth + " (value: " + (depth + 1) + ").\n" + inProgressBoard);
    }
}
