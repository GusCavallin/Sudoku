package sudoku.model;

import java.awt.Dimension;
import sudoku.utils.Point;
import sudoku.model.exceptions.InvalidValueOnCellException;

/**
 * A Board is a Readable Sudoku Board where each cell has only one possible value.
 *
 * @author Gustavo Cavallin
 * Date: Jul 12, 2006
 * Time: 9:53:43 PM
 */
public class Board
        extends AbstractBoard
{
    private int[][] board; // board cannot be final because com.thoughtworks.xstream.XStream access it.

//    public Board(int quadrantWidth, int quadrantHeight)
//    {
//        this(null, quadrantWidth, quadrantHeight);
//    }

//    public Board(String name, int quadrantWidth, int quadrantHeight)
//    {
//        this(name, new Dimension(quadrantWidth, quadrantHeight));
//    }

    public Board(Dimension quadrantDimension)
    {
        this(null, quadrantDimension);
    }

    public Board(String name, Dimension quadrantDimension)
    {
        super(name, quadrantDimension);
        board = new int[getDimension()][getDimension()];
        reset();
    }

    /**
     * Copy constructor
     */
    public Board(AbstractBoard board)
    {
        this(board.getName(), board.getQuadrantDimension());

        copyBoard(board);
    }

    private void copyBoard(AbstractBoard board)
    {
        this.hashCode = board.hashCode();

        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                this.board[x][y] = board.getCell(x, y);
            }
        }
    }

    public void setCellEmpty(Point p)
            throws InvalidValueOnCellException
    {
        setCellEmpty(p.x, p.y);
    }

    public void setCellEmpty(int x, int y)
            throws InvalidValueOnCellException
    {
        setCell(x, y, EMPTY_CELL);
    }

    public void setCell(int x, int y, int value)
            throws InvalidValueOnCellException
    {
        if (value > getDimension() || value < 0) {
            throw new InvalidValueOnCellException(x, y, value);
        }

        hashCode -= getCellHashCode(x, y);
        board[x][y] = value;
        hashCode += getCellHashCode(x, y);
    }

    public int getCell(int x, int y)
    {
        return board[x][y];
    }

    public void reset()
    {
        for (int x = 0; x < board.length; x++) {
            for (int y = 0; y < board[0].length; y++) {
                board[x][y] = EMPTY_CELL;
            }
        }
    }

    public boolean equals(Object obj)
    {
        if (!(obj instanceof Board)) {
//             System.out.println("!= Class"); // TODO: Debug
            return false;
        }
        Board b = (Board)obj;
        if (!getQuadrantDimension().equals(b.getQuadrantDimension())) {
//             System.out.println("!= QuadrantDimension"); // TODO: Debug
            return false;
        }

        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                if (board[x][y] != b.board[x][y]) {
//                     System.out.println("!= Value in cell (" + x + ", " + y + ")."); // TODO: Debug
                    return false;
                }
            }
        }
        // System.out.println("EQUALS"); // TODO: Debug
        return true;
    }

    /**
     * Returns a String representation of this object.
     */
    public String toString()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("Board");
        if (getName() != null) {
            sb.append(" '");
            sb.append(getName());
            sb.append("'");
        }
        sb.append(": \n");

        for (int y = 0; y < board[0].length; y++) {
            sb.append("\t ");
            for (int x = 0; x < board.length; x++) {
                if (isCellNotFilled(x, y)) {
                    sb.append(" ");
                } else {
                    sb.append(board[x][y]);
                }
                if (x != board[0].length - 1) {
                    if (x % getQuadrantDimension().width == getQuadrantDimension().width - 1) {
                        sb.append(" | ");
                    } else {
                        sb.append(", ");
                    }
                }
            }
            sb.append("\n");

            if (y != board.length - 1) {
                if (y % getQuadrantDimension().height == getQuadrantDimension().height - 1) {
                    sb.append("\t");
                    for (int i = 0; i < getDimension() * 3 + 2; i++) {
                        if ((i + 1) != 0 && (i + 1) % (getDimension() + 1) == 0) {
                            sb.append("+");
                        } else {
                            sb.append("-");
                        }
                    }
                    sb.append("\n");
                }
            }
        }
//        if (isSolved()) {
//            sb.append("Puzzle solved!\n");
//        }
        return sb.toString();
    }

//    public boolean isCellNotFilled(int x, int y)
//    {
//        return board[x][y] == EMPTY_CELL;
//    }

    public boolean isCellFilled(int x, int y)
    {
        return board[x][y] != EMPTY_CELL;
    }
}
