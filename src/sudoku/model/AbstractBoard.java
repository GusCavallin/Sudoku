package sudoku.model;

import sudoku.utils.Point3D;
import sudoku.utils.Point;
import sudoku.solver.exceptions.AlreadyFilledCellException;
import sudoku.solver.exceptions.AlreadyFilledQuadrantException;
import sudoku.model.exceptions.InvalidValueOnCellException;

import java.awt.Dimension;
import java.io.Serializable;
import java.io.File;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;

/**
 * @author Gustavo Cavallin
 * Date: Jul 18, 2006
 * Time: 12:55:19 AM
 */
public abstract class AbstractBoard
        implements Serializable
{
    protected Dimension quadrantDimension; // quadrantDimension cannot be final because com.thoughtworks.xstream.XStream access it.
    protected String name;
    protected int hashCode = 0;

    protected AbstractBoard(String name, Dimension quadrantDimension)
    {
        this.name = name;
        this.quadrantDimension = quadrantDimension;
    }

    public static final int EMPTY_CELL = 0;

    public void setCell(Point p, int value)
            throws AlreadyFilledCellException, AlreadyFilledQuadrantException, InvalidValueOnCellException
    {
        setCell(p.x, p.y, value);
    }

    public abstract void setCell(int x, int y, int value) throws AlreadyFilledCellException, AlreadyFilledQuadrantException, InvalidValueOnCellException;

    public void setCell(Point3D matrixFullCell)
            throws AlreadyFilledCellException, AlreadyFilledQuadrantException, InvalidValueOnCellException
    {
        setCell(matrixFullCell.x, matrixFullCell.y, matrixFullCell.z + 1);
    }

    public abstract int getCell(int x, int y);

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public int getDimension()
    {
        return quadrantDimension.width * quadrantDimension.height;
    }

    public Dimension getQuadrantDimension()
    {
        return quadrantDimension;
    }

    /**
     * Returns the quadrant that the specified point belongs to.
     */
    public Point getQuadrant(Point p)
    {
        return getQuadrant(p.x, p.y);
    }

    /**
     * Returns the quadrant that the specified point belongs to.
     */
    public Point getQuadrant(int x, int y)
    {
        return new Point(x / quadrantDimension.width, y / quadrantDimension.height);
    }

    /**
     * This method only checks for completeness!!! (it does not check for correctness).
     */
    public boolean isSolved()
    {
        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                if (isCellNotFilled(x, y)) {
                    return false;
                }
            }
        }

        return true;
    }

    public boolean isEmpty()
    {
        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                if (isCellFilled(x, y)) {
                    return false;
                }
            }
        }

        return true;
    }

    public int countEmptyCells()
    {
        int emptyCells = 0;
        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                if (isCellNotFilled(x, y)) {
                    emptyCells++;
                }
            }
        }

        return emptyCells;
    }

    public abstract void reset();

    public boolean isCellNotFilled(int x, int y)
    {
        return !isCellFilled(x, y);
    }

    public abstract boolean isCellFilled(int x, int y);

    public List<Point> getFilledCells()
    {
        List<Point> list = new ArrayList<>();

        for (int x = 0; x < getDimension(); x++) {
            for (int y = 0; y < getDimension(); y++) {
                if (isCellFilled(x, y)) {
                    list.add(new Point(x, y));
                }
            }
        }

        if (list.size() == 0) {
            return null;
        }

        return list;
    }

    /**
     * Returns the board that this object represents.
     */
    public Board getBoard()
    {
        return new Board(this);
    }

    public void store(File file)
            throws IOException
    {
        XStream xStream = new XStream(new DomDriver());

        BufferedWriter bw = new BufferedWriter(new FileWriter(file));
        xStream.toXML(this, bw);
        bw.close();
    }

    public static AbstractBoard load(File file)
        throws IOException
    {
        XStream xStream = new XStream(new DomDriver());
        xStream.alias("sudokusolver.model.Board", Board.class); // Workaround to read old Boards.
        BufferedReader br = new BufferedReader(new FileReader(file));
        AbstractBoard b = (AbstractBoard)xStream.fromXML(br);
        br.close();
        return b;
    }

    protected int getCellHashCode(int x, int y)
    {
        return getCell(x, y) * getDimension() ^ 3 * (x + y * getDimension() ^ 2);
    }

    public int hashCode()
    {
        // System.out.println("AbstractBoard hash code: " + hashCode);   // TODO: DEBUG !!!   
        return hashCode;  // TODO: Where is it being set? Is this working?
    }

    public String getSuggestedFilename()
    {
        return getSuggestedFilename(getName());
    }

    public static String getSuggestedFilename(String boardName)
    {
        return (boardName != null? boardName:"Board") + "." + BOARD_FILE_EXTENSION;
    }

    public static final String BOARD_FILE_EXTENSION = "xml";
}
