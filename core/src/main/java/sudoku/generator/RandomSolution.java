package sudoku.generator;

import sudoku.model.QuadrantDimension;
import sudoku.utils.RandomGenerator;

import java.util.Arrays;

/**
 * A random complete solution: every cell filled, with no number twice in a row, column or
 * quadrant. The board generator takes its clues from one when adding random clues runs into
 * a dead end, so that every clue it adds keeps the board solvable.
 * <p>
 * Fills one cell at a time, always the one with the fewest numbers left, trying those numbers
 * in random order and backing up when a cell has none left. A fill that takes too many steps
 * starts again with the next random numbers, which keeps the rare long searches short. The
 * same random numbers always give the same solution.
 *
 * @author Gustavo L. Cavallin
 */
public class RandomSolution
{
    private final int quadrantWidth;
    private final int quadrantHeight;
    private final int dimension;
    private final RandomGenerator random;
    private final int[][] cells;
    private final int maximumSteps;
    private int steps;
    private int restarts;

    public RandomSolution(QuadrantDimension quadrantDimension, RandomGenerator random)
    {
        this.quadrantWidth = quadrantDimension.width();
        this.quadrantHeight = quadrantDimension.height();
        this.dimension = quadrantWidth * quadrantHeight;
        this.random = random;
        this.cells = new int[dimension][dimension];
        this.maximumSteps = STEPS_PER_CELL * dimension * dimension;
    }

    /**
     * Fills the solution. Values go from 1 to the board's dimension, indexed [x][y] as
     * {@code Board.getCell(x, y)}.
     */
    public int[][] fill()
    {
        while (true) {
            for (int[] column : cells) {
                Arrays.fill(column, 0);
            }
            steps = 0;
            try {
                if (fillNext()) {
                    return cells;
                }
            } catch (TooManySteps restart) {
                // Start again; the random numbers have moved on, so this fill takes another path.
            }
            restarts++;
        }
    }

    /** How many times the fill started again after too many steps (for tests). */
    public int getRestarts()
    {
        return restarts;
    }

    private boolean fillNext()
    {
        int bestX = -1;
        int bestY = -1;
        int bestAllowed = 0;
        int bestCount = Integer.MAX_VALUE;
        for (int x = 0; x < dimension; x++) {
            for (int y = 0; y < dimension; y++) {
                if (cells[x][y] == 0) {
                    int allowed = allowed(x, y);
                    int count = Integer.bitCount(allowed);
                    if (count == 0) {
                        return false;
                    }
                    if (count < bestCount) {
                        bestCount = count;
                        bestX = x;
                        bestY = y;
                        bestAllowed = allowed;
                    }
                }
            }
        }
        if (bestX < 0) {
            return true; // every cell is filled
        }

        int[] values = new int[bestCount];
        int k = 0;
        for (int value = 1; value <= dimension; value++) {
            if ((bestAllowed & (1 << value)) != 0) {
                values[k++] = value;
            }
        }
        shuffle(values);

        for (int value : values) {
            if (++steps > maximumSteps) {
                throw new TooManySteps();
            }
            cells[bestX][bestY] = value;
            if (fillNext()) {
                return true;
            }
        }
        cells[bestX][bestY] = 0;
        return false;
    }

    /** The numbers still allowed in a cell, as bits 1 to dimension. */
    private int allowed(int x, int y)
    {
        int used = 0;
        for (int i = 0; i < dimension; i++) {
            used |= 1 << cells[i][y];
            used |= 1 << cells[x][i];
        }
        int left = x / quadrantWidth * quadrantWidth;
        int top = y / quadrantHeight * quadrantHeight;
        for (int i = left; i < left + quadrantWidth; i++) {
            for (int j = top; j < top + quadrantHeight; j++) {
                used |= 1 << cells[i][j];
            }
        }
        int all = ((1 << (dimension + 1)) - 1) & ~1;
        return all & ~used;
    }

    /** Fisher-Yates, with the generator's own random numbers. */
    private void shuffle(int[] values)
    {
        for (int i = values.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int swap = values[i];
            values[i] = values[j];
            values[j] = swap;
        }
    }

    /** Placements before a fill starts again: generous for an ordinary fill, short for a stuck one. */
    private static final int STEPS_PER_CELL = 20;

    private static final class TooManySteps extends RuntimeException
    {
    }
}
