package sudoku.solver;

import sudoku.model.*;
import sudoku.model.breadthfirst.MatrixTreeNode;
import sudoku.model.exceptions.InconsistentBoardException;
import sudoku.solver.exceptions.SolverException;
import sudoku.utils.Log;
import sudoku.utils.StopWatch;

import java.io.Serializable;
import java.util.List;

/**
 * @author Gustavo L. Cavallin
 * Date: Jul 12, 2006
 * Time: 10:24:34 PM
 */
public class Solver
        implements Serializable
{
    private final MatrixSimplifier matrixSimplifier;
    private final BoardComplexity maxComplexity;
    private final Log log;
    private final int maxDepth;
    private Matrix resultMatrix;
    private BoardComplexity complexity;
    private List<Object> stepsToSolution;

    /**
     * @param stepListener receives the board after each round of logic rules (not the search's guesses)
     */
    public Solver(AbstractBoard board, SolutionStepListener stepListener)
            throws InconsistentBoardException
    {
//        this(board, BoardComplexity.DIFFICULT, 1, Log.generateLog, stepListener);
        this(board, BoardComplexity.DIFFICULT, 1, Log.ignoreLog(), stepListener); // TODO: Ignore Log must be configurable
    }

    public Solver(AbstractBoard board)
            throws InconsistentBoardException
    {
//        this(board, BoardComplexity.DIFFICULT, 1, Log.generateLog, SolutionStepListener.NONE);  // TODO: Default Maximum Depth: 1 (should be configurable). Ignore Log must be configurable
        this(board, BoardComplexity.DIFFICULT, 1, Log.ignoreLog(), SolutionStepListener.NONE);  // TODO: Default Maximum Depth: 1 (should be configurable). Ignore Log must be configurable
    }

    public Solver(AbstractBoard board, BoardComplexity maxComplexity, int maxDepth, Log log)
            throws InconsistentBoardException
    {
        this(board, maxComplexity, maxDepth, log, SolutionStepListener.NONE);
    }

    public Solver(AbstractBoard board, BoardComplexity maxComplexity, int maxDepth, Log log, SolutionStepListener stepListener)
            throws InconsistentBoardException
    {
        matrixSimplifier = new MatrixSimplifier(board, log, stepListener);
        this.maxComplexity = maxComplexity;
        this.maxDepth = maxDepth;
        this.log = log;
    }

    /**
     * Main solve method.
     *
     * @throws SolverException
     */
    public void solve()
            throws SolverException
    {
        StopWatch stopWatch = new StopWatch();
        log.println("Solving puzzle (V" + VERSION + "):");
        resultMatrix = matrixSimplifier.simplify();
        complexity = matrixSimplifier.getComplexity();

        if (!resultMatrix.isSolved() && maxComplexity == BoardComplexity.DIFFICULT) {
            complexity = BoardComplexity.DIFFICULT;

            log.println("Before BreadthFirst algorithm " + resultMatrix.getInProgressBoard());

            BreadthFirst breadthFirst = new BreadthFirst(resultMatrix, maxDepth, log);

            List<MatrixTreeNode> solutions = breadthFirst.searchSolutionNode();
            if (!solutions.isEmpty()) {
                MatrixTreeNode node = solutions.get(0);   // TODO !!!!!!!!!!!!!!!!!!!!!!!!!!  Compare to other solutions?
                resultMatrix = node.getMatrix();
                stepsToSolution = node.getKeyHierarchy();
            } else {
                complexity = BoardComplexity.SOLUTION_NOT_FOUND;
                log.println("## SOLUTION NOT FOUND using Breadth-First search algorithm: \n" + breadthFirst.getBreadthFirstTree());
            }
        }

        log.println("Solver evaluation complete. Elapsed time: " + stopWatch.getElapsedTime() + ". Complexity: " + complexity + ". Nbr of Steps: " + resultMatrix.getNumberOfSteps() + "\n");
    }

    public NumberOfSteps getNumberOfSteps()
    {
        return resultMatrix.getNumberOfSteps();
    }

    public BoardComplexity getComplexity()
    {
        return complexity;
    }

//    public NumberOfSteps getTotalNumberOfSteps()
//    {
//        return matrixSimplifier.numberOfSteps;
//    }

    public Board getBoard()
    {
        return resultMatrix.getBoard();
    }

    public Matrix getMatrix()
    {
        return resultMatrix;
    }

    public InProgressBoard getInProgressBoard()
    {
        return resultMatrix.getInProgressBoard();
    }

    public List<Object> getStepsToSolution()
    {
        return stepsToSolution;
    }

    public String toString()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("Solution for ");
        sb.append(getBoard());
        sb.append("\nDifficulty: ");
        sb.append(getComplexity());
        if (getStepsToSolution() != null) {
            sb.append("\nSteps to solution: ");
            sb.append(getStepsToSolution());
        }
        sb.append('\n');
        return sb.toString();
    }

    public static final String VERSION = "6.0";  // November 10, 2014
}
