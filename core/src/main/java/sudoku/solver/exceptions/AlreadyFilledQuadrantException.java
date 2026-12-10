package sudoku.solver.exceptions;

import sudoku.utils.Point;
import sudoku.utils.Point3D;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 16, 2006
 * Time: 12:55:14 AM
 */
public class AlreadyFilledQuadrantException
    extends SolverException
{
    public AlreadyFilledQuadrantException(Point3D coordinate, Point quadrant)
    {
        super("Trying to Block an already filled cell while blocking Quadrant '" + quadrant + ", to set cell (" + coordinate + ") as full.\n");
    }
}
