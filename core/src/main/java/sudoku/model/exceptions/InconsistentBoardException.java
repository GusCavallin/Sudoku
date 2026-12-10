package sudoku.model.exceptions;

import sudoku.model.AbstractBoard;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 21, 2006
 * Time: 2:20:32 PM
 */
public class InconsistentBoardException
        extends SudokuException
{
    public InconsistentBoardException(AbstractBoard board, Exception cause)
    {
        super("The board '" + board.getName() + "' violates the game restrictions causing the following exception when building the internal game representation:\n    " + cause.getMessage());
    }
}
