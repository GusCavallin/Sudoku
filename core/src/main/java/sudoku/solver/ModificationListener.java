package sudoku.solver;

import sudoku.utils.Point;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 15, 2006
 * Time: 11:20:50 PM
 */
public interface ModificationListener
{
    void setModifiedQuadrant(boolean modified, Point quadrant, int z);

    class ModificationListenerVoidImpl
        implements ModificationListener
    {
        public void setModifiedQuadrant(boolean modified, Point quadrant, int z) {}
    }
}
