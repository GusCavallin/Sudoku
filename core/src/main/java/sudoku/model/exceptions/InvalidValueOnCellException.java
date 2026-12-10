package sudoku.model.exceptions;

/**
 * @author Gustavo L. Cavallin
 * Date: Feb 22, 2009
 * Time: 3:41:13 PM
 */
public class InvalidValueOnCellException
        extends SudokuException
{
    public InvalidValueOnCellException(int x, int y, int value)
    {
        super("Invalid value '" + value + "' on cell (" + x + ", " + y + ").");
    }
}
