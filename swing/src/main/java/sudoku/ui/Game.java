package sudoku.ui;

import sudoku.model.AbstractBoard;
import sudoku.model.Board;

import java.io.Serializable;
import java.util.Arrays;

/**
 * Created by Gustavo on 11/21/2014.
 */
public class Game
    implements Serializable
{
    protected AbstractBoard initialBoard; // TODO: There is no concept of INITIAL BOARD yet. A Board just opened will be considered as an INITIAL BOARD. This is a Workaround [see IB]
    protected AbstractBoard currentBoard; // The current board is the "game in progress"
    protected int[][][] auxiliaryCells;

    public Game()
    {
    }

    public Game(AbstractBoard initialBoard)
    {
        this.initialBoard = initialBoard;
        this.currentBoard = initialBoard;
        initAuxiliaryCells(initialBoard.getDimension(), BoardView.NUMBER_OF_AUXILIARY_CELLS);
    }

    /**
     * Restores a saved game. See {@link sudoku.io.SudokuXmlFormat}.
     */
    public Game(AbstractBoard initialBoard, AbstractBoard currentBoard, int[][][] auxiliaryCells)
    {
        this.initialBoard = initialBoard;
        this.currentBoard = currentBoard;
        this.auxiliaryCells = auxiliaryCells;
    }

    public AbstractBoard getInitialBoard()
    {
        return initialBoard;
    }

    public AbstractBoard getCurrentBoard()
    {
        return currentBoard;
    }

    public int[][][] getAuxiliaryCells()
    {
        return auxiliaryCells;
    }

    public void initAuxiliaryCells(int boardDimension, int numberOfAuxiliaryCells)
    {
        if (auxiliaryCells == null || boardDimension != auxiliaryCells.length || numberOfAuxiliaryCells != auxiliaryCells[0][0].length) {
            auxiliaryCells = new int[boardDimension][boardDimension][numberOfAuxiliaryCells];
        }
    }

    /**
     * True when both games have the same initial board, current board and auxiliary cells.
     * Board names are ignored.
     */
    public boolean hasSameContentAs(Game other)
    {
        return other != null
                && sameCells(initialBoard, other.initialBoard)
                && sameCells(currentBoard, other.currentBoard)
                && Arrays.deepEquals(auxiliaryCells, other.auxiliaryCells);
    }

    private static boolean sameCells(AbstractBoard a, AbstractBoard b)
    {
        if (a == null || b == null) {
            return a == b;
        }
        return new Board(a).equals(new Board(b));
    }

    public static String getSuggestedFilename(String boardName)
    {
        return (boardName != null? boardName:"Game") + "." + GAME_FILE_EXTENSION;
    }

    public static final String GAME_FILE_EXTENSION = "gxml";
}
