package sudoku.solver;

import sudoku.model.breadthfirst.InsertResult;
import sudoku.model.breadthfirst.MatrixTreeNode;
import sudoku.model.breadthfirst.TreeManager;
import sudoku.model.breadthfirst.TreeNode;
import sudoku.model.Matrix;
import sudoku.utils.Point3D;
import sudoku.utils.Log;
import sudoku.utils.Utils;
import sudoku.solver.exceptions.SolverException;
import sudoku.solver.exceptions.AlternativeSolutionFoundException;

import java.util.List;
import java.util.ArrayList;
import java.io.Serializable;

import static sudoku.model.breadthfirst.InsertResult.*;

/**
 * This BreadFirst algorithm finds all cells with two possible values
 *  and builds a tree based on the selection of one of those values.
 * Optimizations to the algorithm include:
 *  - detection of already analyzed boards
 *
 * @author Gustavo L. Cavallin
 * Date: Aug 16, 2006
 * Time: 12:14:14 AM
 */
public class BreadthFirst
        implements Serializable
{
    private final TreeManager breadthFirstTreeManager;
    private final int maximunDepth;
    private final Log log;
    private boolean alternativeSolutionFound;

    public BreadthFirst(Matrix initialMatrix, int maximunDepth, Log log)
    {
        breadthFirstTreeManager = new TreeManager(new MatrixTreeNode(initialMatrix));
        this.maximunDepth = maximunDepth;
        this.log = log;
    }

    public List<MatrixTreeNode> searchSolutionNode()
            throws AlternativeSolutionFoundException
    {
        log.println("Performing BreadthFirst Search (maximum dept: " + maximunDepth + "):");
        alternativeSolutionFound = false;
        return searchInChildren((MatrixTreeNode)breadthFirstTreeManager.getRoot(), 0);
    }

    public List<MatrixTreeNode> searchInChildren(MatrixTreeNode breadthFirstNode, int level)
            throws AlternativeSolutionFoundException
    {
        List<MatrixTreeNode> solutions = new ArrayList<>();
        Matrix initialMatrix = breadthFirstNode.getMatrix();
        List<Point3D> cellsWithValue2 = initialMatrix.getCellCoordinatesWithValue(2);
        log.println("--- List of cells with value 2: " + cellsWithValue2);
        if (cellsWithValue2.isEmpty()) {
            return solutions;
        }

        List<MatrixTreeNode> nextLevelAnalisys = new ArrayList<>();

        for (Point3D p : cellsWithValue2) {
            log.println(Utils.getTabs(level) + "> Analysing board after setting coordinate " + p + " as Full: ");

            int status;
            Matrix matrix = null;
            Matrix simplifiedMatrix;

            try {
                matrix = new Matrix(initialMatrix, new ModificationTracker(initialMatrix.getQuadrantDimension()));  // Copies initial matrix.
                matrix.setCellAsFull3D(p);

                MatrixSimplifier ms = new MatrixSimplifier(matrix, Log.ignoreLog());
                simplifiedMatrix = ms.simplify();

                if (simplifiedMatrix.isSolved()) {
                    status = MatrixTreeNode.SOLVED;
                } else {
                    status = MatrixTreeNode.IN_PROGRESS;
                }
            } catch (SolverException exc) {
                // Since simplifiedMatrix == null (when the exception is thrown)
                simplifiedMatrix = matrix;

                status = MatrixTreeNode.NOT_A_SOLUTION;
            }

            MatrixTreeNode newNode = new MatrixTreeNode(p, simplifiedMatrix, status);

            if (status == MatrixTreeNode.SOLVED) {
                InsertResult result = breadthFirstTreeManager.insertInto(breadthFirstNode, newNode, simplifiedMatrix, true);

                if (result == SUCCESSFUL) {
                    solutions.add(newNode);
                    log.println(Utils.getTabs(level) + ">   SOLUTION FOUND (Nbr of steps: " + simplifiedMatrix.getNumberOfSteps() + ").");
                } else if (result == DUPLICATED_NODE) {
                    newNode.setStatus(MatrixTreeNode.DUPLICATED);
                    log.println(Utils.getTabs(level) + ">   Duplicated 'Solution' node found.");
                } else {
                    log.println(Utils.getTabs(level) + ">   ALTERNATIVE Solution found."); //  Node will NOT be considered a solution.
                    alternativeSolutionFound = true;
                    throw new AlternativeSolutionFoundException(breadthFirstTreeManager.getRoot().getAbstractBoard());
                }
            } else if (status == MatrixTreeNode.IN_PROGRESS) {
                InsertResult result = breadthFirstTreeManager.insertInto(breadthFirstNode, newNode);
                if (result == DUPLICATED_NODE) {
                    newNode.setStatus(MatrixTreeNode.DUPLICATED);
                    log.println(Utils.getTabs(level) + ">   Duplicated 'In Progress' node found.");
                } else {
                    nextLevelAnalisys.add(newNode);
                    log.println(Utils.getTabs(level) + ">   Simplification did not solve the puzzle. There are open cells left.");
                }
            } else {
                log.println(Utils.getTabs(level) + ">   Simplification is NOT a solution.");
            }
        }

        if (maximunDepth == FULL_DEPTH || breadthFirstNode.getDepth() < maximunDepth) {
            for (MatrixTreeNode node : nextLevelAnalisys) {
                List<MatrixTreeNode> innerSolutions = searchInChildren(node, level + 1);

                solutions.addAll(innerSolutions);
            }
        }

        return solutions;
    }

    public TreeNode getBreadthFirstTree()
    {
        return breadthFirstTreeManager.getRoot();
    }

    public boolean hasAlternativeSolution()
    {
        return alternativeSolutionFound;
    }

    private static final int FULL_DEPTH = -1;
}
