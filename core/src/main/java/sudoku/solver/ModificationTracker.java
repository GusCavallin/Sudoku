package sudoku.solver;

import sudoku.model.AbstractBoard;
import sudoku.model.QuadrantDimension;
import sudoku.utils.Point;

import java.io.Serializable;

/**
 * A ModificationTracker is used to recall which cells, quadrants or depths have been modified.
 * This will indicate to the solver the next areas, columns or rows to analyze.
 *
 * @author Gustavo L. Cavallin
 * Date: Aug 15, 2006
 * Time: 10:16:44 PM
 */
public class ModificationTracker
        implements ModificationListener, Serializable
{
    private final boolean[][][] modifiedQuadrantFlags;
    private final boolean[] modifiedDepthFlags;
    private boolean anyModifiedQuadrants; // A flag used to improve performance

    public ModificationTracker(AbstractBoard board)
    {
        this(board.getQuadrantDimension());
    }

    public ModificationTracker(QuadrantDimension quadrantDimension)
    {
        int boardDimension = quadrantDimension.height() * quadrantDimension.width();
        modifiedQuadrantFlags = new boolean[quadrantDimension.height()][quadrantDimension.width()][boardDimension];
        modifiedDepthFlags = new boolean[boardDimension];

        resetModifiedDepthFlags();
        resetModifiedQuadrantFlags();
    }

    private int getDimension()
    {
        return modifiedDepthFlags.length;
    }

    public boolean anyModifiedQuadrants()
    {
        return anyModifiedQuadrants;
    }

    public void resetAnyModifiedQuadrants()
    {
        anyModifiedQuadrants = false;
    }

    public boolean isQuadrantModified(Point quadrant, int z)
    {
        return modifiedQuadrantFlags[quadrant.x][quadrant.y][z];
    }

    public void resetModifiedQuadrant(Point quadrant, int z)
    {
        modifiedQuadrantFlags[quadrant.x][quadrant.y][z] = false;
    }

    /**
     * Marks the given quadrant, the given depth and the matrix as modified.
     */
    public void setModifiedQuadrant(boolean modified, Point quadrant, int z)
    {
        modifiedQuadrantFlags[quadrant.x][quadrant.y][z] = modified;

        if (modified) {
            modifiedDepthFlags[z] = true;
            anyModifiedQuadrants = true;
        }
    }

    public boolean isDepthModified(int z)
    {
        return modifiedDepthFlags[z];
    }

    public void resetModifiedDepth(int z)
    {
        modifiedDepthFlags[z] = false;
    }

    /**
     * Resets the modified depts flags.
     */
    private void resetModifiedDepthFlags()
    {
        for (int z = 0; z < getDimension(); z++) {
            modifiedDepthFlags[z] = false;
        }
    }

    /**
     * Resets the modified quadrant flags.
     */
    private void resetModifiedQuadrantFlags()
    {
        for (int z = 0; z < getDimension(); z++) {
            for (int y = 0; y < modifiedQuadrantFlags[0].length; y++) {
                for (int x = 0; x < modifiedQuadrantFlags.length; x++) {
                    modifiedQuadrantFlags[x][y][z] = false;
                }
            }
            modifiedDepthFlags[z] = false;
        }
        anyModifiedQuadrants = false;
    }

}
