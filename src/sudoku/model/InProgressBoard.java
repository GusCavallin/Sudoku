package sudoku.model;

import sudoku.utils.Point3D;

import java.awt.Dimension;
import java.util.Iterator;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * An InProgressBoard is a type of Readable Board that has lists of possible values in each of the cells.  
 *
 * @author Gustavo Cavallin
 * Date: Jul 18, 2006
 * Time: 12:43:46 AM
 */
public class InProgressBoard
    extends AbstractBoard
{
    private SortedSet<Integer>[][] board;

    public InProgressBoard(String name, Dimension quadrantDimension)
    {
        super(name, quadrantDimension);

        reset();
    }

    public void setCell(int x, int y, int value)
    {
        SortedSet<Integer> s = board[x][y];
        if (s == null) {
            s = new TreeSet<Integer>();
            board[x][y] = s;
        }

        s.add(value);
    }

    public void removeCell(Point3D p)
    {
        SortedSet<Integer> s = board[p.x][p.y];
        s.remove(Matrix.zToValue(p.z));
    }

//    public Set<Integer> getCellSet(Point p)
//    {
//        return getCellSet(p.x, p.y);
//    }

    public Set<Integer> getCellSet(int x, int y)
    {
        return board[x][y];
    }

    public int getCell(int x, int y)
    {
        Set<Integer> s = board[x][y];
        if (s.size() == 1) {
            return s.iterator().next();
        }

        return 0;
    }

    public void reset()
    {
        board = new SortedSet[getDimension()][getDimension()];
//        board = new SortedSet<Integer>[getDimension()][getDimension()];  // This initialization throws an error at compilation
//        board = (SortedSet<Integer>[][]) new SortedSet[getDimension()][getDimension()];
    }

    public boolean isCellNotFilled(int x, int y)
    {
        return board[x][y] == null || board[x][y].size() != 1;
    }

    public boolean isCellFilled(int x, int y)
    {
        return board[x][y] != null && board[x][y].size() == 1;
    }

    /**
     * Returns a String representation of this object.
     */
    public String toString()
    {
        StringBuffer sb = new StringBuffer();

        sb.append("'In Progress' Board");
        if (getName() != null) {
            sb.append(" '"); 
            sb.append(getName());
            sb.append("'");
        }
        sb.append(": \n");

        for (int y = 0; y < board[0].length; y++) {
            sb.append("\t");
            for (int x = 0; x < board.length; x++) {
                if (board[x][y] == null) {
                    sb.append("           ");
                } else {
                    StringBuffer sb2 = new StringBuffer();
                    Iterator it = board[x][y].iterator();

                    if (board[x][y].size() == 1) {
                        sb2.append("        [");
                        sb2.append(it.next());
                        sb2.append(']');
                    } else {
                        while (it.hasNext()) {
                            sb2.append(it.next());
                            if (it.hasNext()) {
                                sb2.append(',');
                            }
                        }
                    }

                    while (sb2.length() < 11) {
                        sb2.append(' ');
                    }
                    sb.append(sb2);
                }

                if (x != board[0].length - 1) {
                    if (x % getQuadrantDimension().width == getQuadrantDimension().width - 1) {
                        sb.append(" | ");
                    } else {
                        sb.append("; ");
                    }
                }
            }
            sb.append("\n");

            if (y != board.length - 1) {
                if (y % getQuadrantDimension().height == getQuadrantDimension().height - 1) {
                    sb.append("\t");
                    for (int i = 0; i < getDimension() * 13; i++) {
                        sb.append("-");
                    }
                    sb.append("\n");
                }
            }
        }

        if (isSolved()) {
            sb.append("Puzzle solved!\n");
        }

        return sb.toString();
    }
}
