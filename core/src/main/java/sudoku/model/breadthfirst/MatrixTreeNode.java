package sudoku.model.breadthfirst;

import sudoku.utils.Point3D;
import sudoku.model.Matrix;

/**
 * A MatrixTreeNode is a tree node that stores a Matrix to be used in a BackPropagation algorithm. 
 *
 * @author Gustavo L. Cavallin
 * Date: Aug 15, 2006
 * Time: 10:05:08 PM
 */
public class MatrixTreeNode
        extends TreeNode
{
    public MatrixTreeNode(Matrix matrix)
    {
        super(matrix, null, IN_PROGRESS);
    }

    public MatrixTreeNode(Point3D keyCell, Matrix matrix, int status)
    {
        super(keyCell, matrix, null, status);
    }

    public Matrix getMatrix()
    {
        return (Matrix)abstractBoard;
    }

    protected String getStatusString()
    {
        switch (status) {
            case IN_PROGRESS:
                return "In Progress";
            case SOLVED:
                return "Solved";
            case NOT_A_SOLUTION:
                return "Not A Solution";
        }

        return "";
    }

/*
    public List getHierarchy()
    {
        return getNodeHierarchy(this, new ArrayList());
    }

    private static List getNodeHierarchy(MatrixTreeNode node, List list)
    {
        if (node.getParent() == null) {
            return list;
        } else {
            list.add(0, node.getParent()); // Append parent to list

            return getNodeHierarchy(node.getParent(), list);
        }
    }
*/

    public static final int IN_PROGRESS = 0;
    public static final int SOLVED = 1;
    public static final int NOT_A_SOLUTION = 2;
    public static final int DUPLICATED = 3;
}
