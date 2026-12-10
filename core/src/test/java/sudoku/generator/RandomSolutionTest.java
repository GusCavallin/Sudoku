package sudoku.generator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import sudoku.model.QuadrantDimension;
import sudoku.utils.RandomGenerator;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class RandomSolutionTest
{
    private static int[][] fill(int width, int height, long seed)
    {
        return new RandomSolution(new QuadrantDimension(width, height), new RandomGenerator(seed)).fill();
    }

    @ParameterizedTest(name = "{0}x{1} seed {2}")
    @CsvSource({"2, 2, 1", "2, 3, 2", "3, 2, 3", "3, 3, 4", "3, 4, 5", "4, 4, 6", "4, 5, 7", "5, 4, 8", "5, 5, 9"})
    void fillsAValidSolution(int width, int height, long seed)
    {
        int n = width * height;
        int[][] cells = fill(width, height, seed);
        for (int i = 0; i < n; i++) {
            boolean[] column = new boolean[n + 1], row = new boolean[n + 1], quadrant = new boolean[n + 1];
            for (int j = 0; j < n; j++) {
                assertFalse(column[cells[i][j]], "a number twice in column " + i);
                column[cells[i][j]] = true;
                assertFalse(row[cells[j][i]], "a number twice in row " + i);
                row[cells[j][i]] = true;
                int x = i % height * width + j % width; // quadrant i, cell j
                int y = i / height * height + j / width;
                assertFalse(quadrant[cells[x][y]], "a number twice in quadrant " + i);
                quadrant[cells[x][y]] = true;
            }
            for (int v = 1; v <= n; v++) {
                assertTrue(column[v] && row[v] && quadrant[v], "number " + v + " missing");
            }
        }
    }

    @Test
    void sameRandomNumbersGiveTheSameSolution()
    {
        assertTrue(Arrays.deepEquals(fill(4, 5, 42), fill(4, 5, 42)));
        assertFalse(Arrays.deepEquals(fill(4, 5, 42), fill(4, 5, 43)));
    }
}
