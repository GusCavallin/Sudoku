package sudoku.generator.exceptions;

import sudoku.model.Board;
import sudoku.model.exceptions.SudokuException;

/**
 * @author Gustavo L. Cavallin
 * Date: Feb 21, 2009
 * Time: 12:08:41 PM
 */
public class NoMoreOpenCellsException
    extends SudokuException
{
    public NoMoreOpenCellsException(Board board, long seed)
    {
        super("Board Generation failed because no solution has been found for any of the possible remaining open cells.\nPlease, select a different seed (current seed: " + seed + ").\n" + board);
    }
}
