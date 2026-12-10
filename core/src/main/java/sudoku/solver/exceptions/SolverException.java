package sudoku.solver.exceptions;

import sudoku.model.exceptions.SudokuException;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 16, 2006
 * Time: 12:55:14 AM
 */
public class SolverException
    extends SudokuException
{
    public SolverException(String msg)
    {
        super(msg);
    }
}
