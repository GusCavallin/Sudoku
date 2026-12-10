package sudoku.generator;

import sudoku.generator.exceptions.BoardHasNoSolutionException;
import sudoku.model.AbstractBoard;
import sudoku.model.Board;
import sudoku.model.BoardComplexity;
import sudoku.model.Matrix;
import sudoku.model.breadthfirst.BoardTreeNode;
import sudoku.model.breadthfirst.InsertResult;
import sudoku.model.breadthfirst.TreeManager;
import sudoku.model.breadthfirst.TreeNode;
import sudoku.model.exceptions.InconsistentBoardException;
import sudoku.model.exceptions.InvalidValueOnCellException;
import sudoku.solver.Solver;
import sudoku.solver.exceptions.AlternativeSolutionFoundException;
import sudoku.solver.exceptions.SolverException;
import sudoku.utils.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import static sudoku.model.breadthfirst.InsertResult.*;

/**
 * @author Gustavo L. Cavallin
 * Date: Aug 21, 2006
 * Time: 8:03:56 PM
 */
public class ReductionsEvaluator
    implements Serializable
{
    private final BoardComplexity maxComplexity;
    private final int maxDepth;
    private final TreeManager reducedBoardsTreeManager;
    private final Log log;
    private final RandomGenerator random;
    private TreeNode deepestNode;
    private int deepestNodeCount = 0;
    private int deepestNodeDepth = 0;

    public ReductionsEvaluator(Board board, BoardComplexity maxComplexity, int maxDepth, Log log)
            throws BoardHasNoSolutionException, AlternativeSolutionFoundException
    {
        this(board, maxComplexity, maxDepth, 0L, log);
    }

    public ReductionsEvaluator(Board board, BoardComplexity maxComplexity, int maxDepth, long randomSeed, Log log)
            throws BoardHasNoSolutionException, AlternativeSolutionFoundException
    {
        this.maxComplexity = maxComplexity;
        this.maxDepth = maxDepth;

        Matrix solutionMatrix = findSolution(board);
        if (solutionMatrix == null) {
            throw new BoardHasNoSolutionException(board);
        }

        reducedBoardsTreeManager = new TreeManager(new BoardTreeNode(board, solutionMatrix));
        this.log = log;
        random = new RandomGenerator(randomSeed);
    }

    private Matrix findSolution(AbstractBoard board)
            throws AlternativeSolutionFoundException
    {
        try {
            Solver solver = new Solver(board, maxComplexity, maxDepth, Log.ignoreLog());
            try {
                solver.solve();
                if (solver.getBoard().isSolved()) {
                    return solver.getMatrix();
                }
            } catch (SolverException ignore) {}
        } catch (InconsistentBoardException ignore) {}
        return null;
    }

    /*
    public TreeNode searchMatrixReductions()
    {
        reducedBoardsTreeManager = new TreeManager(new BoardTreeNode(board));
        searchMatrixReductions(reducedBoardsTreeManager.getRoot(), 0);

        return reducedBoardsTreeManager.getRoot();
    }

    private void searchMatrixReductions(TreeNode reducedBoardTreeNode, int level)
    {
        int status = BoardTreeNode.CAN_NOT_BE_REDUCED;
        for (int i = 0; i < level; i++) {
            log.print(Utils.TAB);
        }

        log.print("Evaluating: " + reducedBoardTreeNode.getString() + "... ");
//        if (new Point(2, 7).equals(reducedBoardTreeNode.getKeyCell())) {
//            log.print(reducedBoardTreeNode.getAbstractBoard());
//        }

        for (int x = 0; x < reducedBoardTreeNode.getAbstractBoard().getDimension(); x++) {
            for (int y = 0; y < reducedBoardTreeNode.getAbstractBoard().getDimension(); y++) {
                if (reducedBoardTreeNode.getAbstractBoard().isCellFilled(x, y)) {
                    Board tempBoard = new Board(reducedBoardTreeNode.getAbstractBoard());
                    tempBoard.setCellEmpty(x, y);

                    BoardTreeNode newNode = new BoardTreeNode(new Point(x, y), tempBoard);

                    if (!reducedBoardsTreeManager.contains(newNode)) {
                        if (findSolution(tempBoard)) {
                            boolean added = reducedBoardsTreeManager.insertInto(reducedBoardTreeNode, newNode);

                            if (status == BoardTreeNode.CAN_NOT_BE_REDUCED) {
                                status = BoardTreeNode.CAN_BE_REDUCED;
                                log.print("Can be Reduced. ");
                            }

                            if (added) {
                                if (deepestNode == null || newNode.getKeyHierarchy().size() > deepestNode.getKeyHierarchy().size()) {
                                    deepestNode = newNode;
//                                    deepestNodeCount = 0;
                                    log.println("MAX Depth: " + newNode.getKeyHierarchy().size());
                                } else {
//                                    deepestNodeCount++;
//                                    if (deepestNodeCount > 20) {
//                                        return;
//                                    }
//                                    log.println("Attempt: " + deepestNodeCount);
                                }

                                searchMatrixReductions(newNode, level + 1);
                            }
                        }
                    }
//                    else {
//                        log.println("Already analysed: SKIPPING.");
//                    }
                }
            }
        }

        if (status == BoardTreeNode.CAN_NOT_BE_REDUCED) {
            log.println("CANNOT be Reduced.");
        }

        reducedBoardTreeNode.setStatus(status);
    } */

    /**
     * This is not a very good strategy to get the minimum board.
     *
    public Board randomlyReduceBoard(int maxReduction)
    {
        int reductionQty = 0;

        Board reducedBoard = new Board(board);
        Board previousBoard = reducedBoard;

        while (reductionQty < maxReduction && findSolution(reducedBoard)) {
            previousBoard = new Board(reducedBoard);
            List allRedundantCells = searchAllRedundantCells();

            Point reduction = (Point)allRedundantCells.get(random.nextInt(allRedundantCells.size()));

            reducedBoard.setCellEmpty(reduction);
            reductionQty++;
        }
        log.println("Number of reductions: " + reductionQty + ", Max reductions: " + maxReduction);
        return previousBoard;
    }  /* */


    public TreeNode searchRandomMatrixReductions()
            throws InvalidValueOnCellException
    {
        StopWatch stopWatch = new StopWatch();
        deepestNode = reducedBoardsTreeManager.getRoot(); // Initializing deepest node with Root.
        searchRandomMatrixReductions(reducedBoardsTreeManager.getRoot(), 0);

        log.println("Evaluation complete. Elapsed time: " + stopWatch.getElapsedTime() + ".\n");
        return reducedBoardsTreeManager.getRoot();
    }

    private void searchRandomMatrixReductions(TreeNode reducedBoardTreeNode, int level)
            throws InvalidValueOnCellException
    {
        int status = BoardTreeNode.CAN_NOT_BE_REDUCED;
        List<BoardTreeNode> allRedundantCells = searchAllRedundantCells(reducedBoardTreeNode.getAbstractBoard());
        log.println(Utils.getTabs(level) + "Evaluating: " + reducedBoardTreeNode.getString() + "... (" + allRedundantCells.size() + " possible reductions)");

        while (allRedundantCells.size() > 0) {
            status = BoardTreeNode.CAN_BE_REDUCED;
            BoardTreeNode reduction = allRedundantCells.remove(random.nextInt(allRedundantCells.size()));

            InsertResult result = reducedBoardsTreeManager.insertInto(reducedBoardTreeNode, reduction, reduction.getSolutionBoard());
            int depth = reduction.getKeyHierarchy().size();

            if (result == SUCCESSFUL) {
                if (depth > deepestNodeDepth) {
                    deepestNode = reduction;
                    deepestNodeCount = 0;
                    deepestNodeDepth = depth;
                    log.println("MAX Depth " + reduction.getKeyCell() + ": " + depth + "; Nbr of Steps: " + ((Matrix)reduction.getSolutionBoard()).getNumberOfSteps());
                } else {
                    deepestNodeCount++;
                    if (deepestNodeCount > 20) {
                        return;
                    }
                    log.println("Attempt " + reduction.getKeyCell() + ": " + deepestNodeCount + ". Depth: " + depth + "; Nbr of Steps: " + ((Matrix)reduction.getSolutionBoard()).getNumberOfSteps());
                }

                searchRandomMatrixReductions(reduction, level + 1);
            } else {
                // This node is being discarded, therefore setting its status is useless:
                if (result == DUPLICATED_NODE) {
                    reduction.setStatus(BoardTreeNode.DUPLICATED_NODE);
                } else if (result == DIFFERENT_SOLUTION) {
                    reduction.setStatus(BoardTreeNode.DIFFERENT_SOLUTION);
                }
                log.println(result + " [" + reduction.getKeyCell() + "; Depth: " + depth + "]"); // Discarded Node
            }
        }

        reducedBoardTreeNode.setStatus(status);
    }

    private List<BoardTreeNode> searchAllRedundantCells(AbstractBoard board)
            throws InvalidValueOnCellException
    {
        List<BoardTreeNode> list = new ArrayList<>();
        for (int x = 0; x < board.getDimension(); x++) {
            for (int y = 0; y < board.getDimension(); y++) {
                if (board.isCellFilled(x, y)) {
                    Board tempBoard = new Board(board);
                    tempBoard.setCellEmpty(x, y);

                    try {
                        Matrix solutionMatrix = findSolution(tempBoard);
                        if (solutionMatrix != null) {
                            list.add(new BoardTreeNode(new Point(x, y), tempBoard, solutionMatrix));
                        }
                    } catch (AlternativeSolutionFoundException ignore) {}  // The cell is not redundant.
                }
            }
        }
//        if (list.isEmpty()) {
//            return null;
//        }
        return list;
    }

    public List<Point> getAllRedundantCellList()
            throws InvalidValueOnCellException
    {
        List<Point> list = new ArrayList<>();
        AbstractBoard board = reducedBoardsTreeManager.getRoot().getAbstractBoard();

        for (int x = 0; x < board.getDimension(); x++) {
            for (int y = 0; y < board.getDimension(); y++) {
                if (board.isCellFilled(x, y)) {
                    Board tempBoard = new Board(board);
                    tempBoard.setCellEmpty(x, y);

                    try {
                        if (findSolution(tempBoard) != null) {
                            list.add(new Point(x, y));
                        }
                    } catch (AlternativeSolutionFoundException ignore) {} // The cell is not redundant.
                }
            }
        }
        if (list.isEmpty()) {
            return null;
        }
        return list;
    }

    public TreeNode getDeepestNode()
    {
        return deepestNode;
    }
}
