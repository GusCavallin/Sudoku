package sudoku.model.breadthfirst;

import sudoku.model.AbstractBoard;

import java.util.Set;
import java.util.HashSet;
import java.io.Serializable;

import static sudoku.model.breadthfirst.InsertResult.*;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 23, 2006
 * Time: 11:17:19 AM
 */
public class TreeManager
        implements Serializable
{
    private final TreeNode root;
    public final Set<AbstractBoard> elementsSet = new HashSet<>();
    private AbstractBoard solutionBoard;

    public TreeManager(TreeNode root)
    {
        this.root = root;
        elementsSet.add(root.getAbstractBoard());
        this.solutionBoard = root.getSolutionBoard();
    }

    public TreeNode getRoot()
    {
        return root;
    }

    public boolean contains(TreeNode node)
    {
        return elementsSet.contains(node.getAbstractBoard());
    }

    public InsertResult insertInto(TreeNode targetNode, TreeNode node, AbstractBoard solutionBoard)
    {
        return insertInto(targetNode, node, solutionBoard, false);
    }

    public InsertResult insertInto(TreeNode targetNode, TreeNode node, AbstractBoard solutionBoard, boolean initSolutionBoard)
    {
        InsertResult status = insertInto(targetNode, node);
        if (status == SUCCESSFUL) {
            if (initSolutionBoard && this.solutionBoard == null) {
                this.solutionBoard = solutionBoard;
            } else if (!this.solutionBoard.equals(solutionBoard)) {
                return DIFFERENT_SOLUTION;
            }
        }
        return status;
    }

    public InsertResult insertInto(TreeNode targetNode, TreeNode node)
    {
        targetNode.add(node);
        if (contains(node)) {
            return DUPLICATED_NODE;
        }
        elementsSet.add(node.getAbstractBoard());
        return SUCCESSFUL;
    }
}
