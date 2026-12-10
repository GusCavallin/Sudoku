package sudoku.utils;

import java.io.Serializable;

/**
 * @author Gustavo L. Cavallin
 * Date: Jul 13, 2006
 * Time: 1:51:44 PM
 */
public class Point3D
        implements Serializable
{
    public final int x;
    public final int y;
    public final int z;

//    public Point3D()
//    {
//        this(0, 0, 0);
//    }

    public Point3D(int x, int y, int z)
    {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Point get2DPoint()
    {
        return new Point(x, y);
    }

    public String toString()
    {
        // return "Point3D [" + x + ", " + y + ", " + z + "]";
        return "(" + x + ", " + y + ", " + z + ")";
    }

    public static Point3D toPoint3D(Point p, int z)
    {
        return new Point3D(p.x, p.y, z);
    }
}
