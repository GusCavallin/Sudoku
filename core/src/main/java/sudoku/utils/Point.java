package sudoku.utils;

import java.io.Serializable;

/**
 * @author Gustavo L. Cavallin
 * Date: Feb 19, 2009
 * Time: 5:18:06 PM
 */
public class Point
    implements Serializable
{
    public int x;
    public int y;

    public Point()
    {
        this(0, 0);
    }

    public Point(int x, int y)
    {
        this.x = x;
        this.y = y;
    }

    public String toString()
    {
        return "(" + x + ", " + y + ")";
    }

    /**
     * NOTE: Borrowed from java.awt.geom.Point2D
     */
    public boolean equals(Object obj)
    {
        if (obj instanceof Point) {
            Point pt = (Point)obj;
            return (x == pt.x) && (y == pt.y);
        }
        return super.equals(obj);
    }

    /**
     * NOTE: Borrowed from java.awt.geom.Point2D
     */
    public int hashCode() {
        long bits = java.lang.Double.doubleToLongBits(x);
        bits ^= java.lang.Double.doubleToLongBits(y) * 31;
        return (((int) bits) ^ ((int) (bits >> 32)));
    }
}
