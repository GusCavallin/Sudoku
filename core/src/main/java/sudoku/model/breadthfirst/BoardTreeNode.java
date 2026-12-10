package sudoku.model.breadthfirst;

import sudoku.model.Board;
import sudoku.model.Matrix;
import sudoku.utils.Point;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 15, 2006
 * Time: 10:05:08 PM
 */
public class BoardTreeNode
        extends TreeNode
{

    public BoardTreeNode(Board board, Matrix solutionMatrix)
    {
        super(board, solutionMatrix, NOT_EVALUATED);
    }

    public BoardTreeNode(Point keyCell, Board board, Matrix solutionMatrix)
    {
        super(keyCell, board, solutionMatrix, NOT_EVALUATED);
    }

    public Board getBoard()
    {
        return (Board)abstractBoard;
    }

    protected String getStatusString()
    {
        switch (status) {
            case CAN_BE_REDUCED:
                return "Can be Reduced";
            case DUPLICATED_NODE:
                return "(Duplicated Node)";
            case DIFFERENT_SOLUTION:
                return "{Different Solution}";
            case CAN_NOT_BE_REDUCED:
                return "CANNOT be Reduced";
            case NOT_EVALUATED:
                return "NOT Evaluated";
        }

        return "";
    }

    public static final int CAN_BE_REDUCED = 0;
    public static final int CAN_NOT_BE_REDUCED = 1;
    public static final int DUPLICATED_NODE = 2;
    public static final int DIFFERENT_SOLUTION = 3;
    public static final int NOT_EVALUATED = -1;
}
