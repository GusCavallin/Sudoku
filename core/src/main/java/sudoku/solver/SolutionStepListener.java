package sudoku.solver;

import sudoku.model.Board;
import sudoku.model.NumberOfSteps;

/**
 * Receives the board after each round of logic rules while MatrixSimplifier solves a puzzle,
 * for example to save a step-by-step solution. The solver itself never writes files.
 *
 * @author Gustavo L. Cavallin
 * Date: Dec 9, 2026
 */
@FunctionalInterface
public interface SolutionStepListener
{
    /**
     * Called after each round of a logic rule.
     *
     * @param board a copy of the board so far
     * @param steps the rounds counted so far; read it now, it keeps counting afterwards
     */
    void onStep(Board board, NumberOfSteps steps);

    /** Ignores every step. */
    SolutionStepListener NONE = (board, steps) -> { };
}
