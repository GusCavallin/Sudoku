package sudoku.solver.exceptions;

/**
 * @author Gustavo L. Cavallin
 * Date: Feb 21, 2009
 * Time: 10:14:37 AM
 */
public class CellCompletelyBlockedException
        extends SolverException
{
    public CellCompletelyBlockedException(int x, int y)
    {
        super("Cell " + x + ", " + y + " is Completely BLOCKED!");
    }
}
