package sudoku.solver.exceptions;

import sudoku.model.DimensionAxis;
import sudoku.model.InProgressBoard;
import sudoku.utils.Point3D;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 16, 2006
 * Time: 12:55:14 AM
 */
public class AlreadyFilledCellException
    extends SolverException
{
    public AlreadyFilledCellException(DimensionAxis dimension, Point3D coordinate, int secondCoordinate, int x, int y, InProgressBoard inProgressBoard)
    {
        super("Trying to Block an already filled cell while blocking through dimension '" + dimension + "' for coordinate " + coordinate + " and second coordinate ('" + secondCoordinate + "'). Position (" + x + ", " + y + ").\n" + inProgressBoard);
    }
}
