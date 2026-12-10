package sudoku.model.breadthfirst;

import sudoku.utils.Utils;
import sudoku.model.AbstractBoard;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 22, 2006
 * Time: 11:28:20 PM
 */
public abstract class TreeNode
        implements Serializable
{
    protected final Map<Object, TreeNode> children;
    protected final AbstractBoard abstractBoard;
    protected final AbstractBoard solutionBoard;
    protected final Object keyCell;
    protected int status;
    private TreeNode parentNode;

    public TreeNode(AbstractBoard abstractBoard, AbstractBoard solutionBoard, int status)
    {
        this(null, abstractBoard, solutionBoard, status);
    }

    public TreeNode(Object keyCell, AbstractBoard abstractBoard, AbstractBoard solutionBoard, int status)
    {
        children = new HashMap<>();
        this.keyCell = keyCell;
        this.abstractBoard = abstractBoard;
        this.status = status;
        this.solutionBoard = solutionBoard;
    }

    public void add(TreeNode node)
    {
        node.parentNode = this;
        children.put(node.keyCell, node);
    }

    public Collection<TreeNode> getChildren()
    {
        return children.values();
    }

    public AbstractBoard getAbstractBoard()
    {
        return abstractBoard;
    }

    public void setStatus(int status)
    {
        this.status = status;
    }

    public Object getKeyCell()
    {
        return keyCell;
    }

    public String toString()
    {
        return nodeToString(this, 0);
    }

    public String getString()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("Tree ");
        if (keyCell != null) {
            sb.append("Node ");
            sb.append(keyCell);
        } else {
            sb.append("Root");
        }
        sb.append(" '");
        sb.append(getStatusString());
        sb.append("'");
        return sb.toString();
    }

    private static String nodeToString(TreeNode node, int level)
    {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < level; i++) {
            sb.append(Utils.TAB);
        }
        sb.append("* ");
        sb.append(node.getString());
        sb.append(":\n");
        for (TreeNode treeNode : node.getChildren()) {
            sb.append(nodeToString(treeNode, level + 1));
        }
        return sb.toString();
    }

    private TreeNode getParent()
    {
        return parentNode;
    }

    public int getDepth()
    {
        return getNodeDepth(this);
    }

    public static int getNodeDepth(TreeNode node)
    {
        if (node.getParent() == null) {
            return 1;
        }

        return 1 + getNodeDepth(node.getParent());
    }

    public List<Object> getKeyHierarchy()
    {
        return getNodeKeyHierarchy(this, new ArrayList<>());
    }

    private static List<Object> getNodeKeyHierarchy(TreeNode node, List<Object> list)
    {
        if (node.getParent() == null) { // Append parent hierarchy to list
            return list;
        } else {
            list.add(0, node.keyCell); // Append this to list

            return getNodeKeyHierarchy(node.getParent(), list);
        }
    }

    protected abstract String getStatusString();

    public AbstractBoard getSolutionBoard()
    {
        return solutionBoard;
    }

//    public void setSolutionBoard(Board solutionBoard)
//    {
//        this.solutionBoard = solutionBoard;
//    }
}
