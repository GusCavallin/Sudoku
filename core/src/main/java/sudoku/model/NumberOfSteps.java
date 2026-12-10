package sudoku.model;

import java.io.Serializable;

/**
 * @author Gustavo L. Cavallin
 * Date: Feb 28, 2009
 * Time: 11:03:43 AM
 */
public class NumberOfSteps
    implements Serializable
{
    protected int quadrantsPerDepthSteps;
    protected int rowsAndColumnsSteps;
    protected int quadrantsSteps;

    public NumberOfSteps()
    {
        init();
    }

    /**
     * Copy constructor
     */
    public NumberOfSteps(NumberOfSteps numberOfSteps)
    {
        quadrantsPerDepthSteps = numberOfSteps.quadrantsPerDepthSteps;
        rowsAndColumnsSteps = numberOfSteps.rowsAndColumnsSteps;
        quadrantsSteps = numberOfSteps.quadrantsSteps;
    }

    public void init()
    {
        quadrantsPerDepthSteps = 0;
        rowsAndColumnsSteps = 0;
        quadrantsSteps = 0;
    }

    public int getTotalSteps()
    {
        return quadrantsPerDepthSteps + rowsAndColumnsSteps + quadrantsSteps;
    }

    public String toString()
    {
//        return "QuadrantsPerDepthSteps " + quadrantsPerDepthSteps + ", RowsAndColumnsSteps " + rowsAndColumnsSteps + ", QuadrantsSteps "+ quadrantsSteps;
        return "" + quadrantsPerDepthSteps + ", " + rowsAndColumnsSteps + ", " + quadrantsSteps; 
    }
}
