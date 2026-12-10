package sudoku.model;

import java.io.Serializable;

/**
 * @author Gustavo L. Cavallin
 * Date: Feb 21, 2009
 * Time: 6:44:41 PM
 */
public enum DimensionAxis
    implements Serializable
{
    X ("x"),
    Y ("y"),
    Z ("z");

    final private String str;

    DimensionAxis(String str)
    {
        this.str = str;
    }

//    public boolean lowerThan(DimensionAxis d)
//    {
//        return this.ordinal() < d.ordinal();
//    }
    
    public String toString()
    {
        return str;
    }
}
