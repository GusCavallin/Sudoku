package sudoku.model.exceptions;

import java.io.Serializable;

/**
 * @author Gustavo L. Cavallin
 * Date: Feb 18, 2009
 * Time: 10:18:55 PM
 */
public class SudokuException
        extends Exception
        implements Serializable
{
    public SudokuException(String message)
    {
        super(message);
    }
}
