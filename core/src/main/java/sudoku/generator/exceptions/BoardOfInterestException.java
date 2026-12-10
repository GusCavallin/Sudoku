package sudoku.generator.exceptions;

import sudoku.model.Board;
import sudoku.model.exceptions.SudokuException;

/**
 * @author Gustavo L. Cavallin
 * Date: 11/9/2014
 */
public class BoardOfInterestException
        extends SudokuException
{
    private final Board board;

    public BoardOfInterestException(Board board)
    {
        super("Board '" + board.getName() + "' is interesting and I would like to save it.");
        this.board = board;
    }

    public Board getBoard()
    {
        return board;
    }
}
