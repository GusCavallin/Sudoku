package sudoku.generator.exceptions;

import sudoku.model.AbstractBoard;
import sudoku.model.exceptions.SudokuException;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 21, 2006
 * Time: 10:55:49 PM
 */
public class BoardHasNoSolutionException
        extends SudokuException
{
    public BoardHasNoSolutionException(AbstractBoard board)
    {
        super("Board '" + board.getName() + "' does not have a solution.");
    }
}
