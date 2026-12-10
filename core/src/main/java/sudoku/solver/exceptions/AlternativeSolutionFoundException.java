package sudoku.solver.exceptions;

import sudoku.model.AbstractBoard;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 28, 2006
 * Time: 9:32:24 PM
 */
public class AlternativeSolutionFoundException
        extends SolverException
{
    public AlternativeSolutionFoundException(AbstractBoard board)
    {
        super("The board '" + board.getName() + "' has at least one Alternative Solution.");
    }
}
