package sudoku.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JavaRandom must give exactly the numbers java.util.Random gives on the JVM,
 * so a seed makes the same puzzle everywhere, the browser build included.
 */
class JavaRandomTest
{
    private static final int NUMBERS = 10_000;

    @ParameterizedTest(name = "seed {0}")
    @ValueSource(longs = {0, 1, 9, 16, 42, -1, -123456789, 1356640512, 1671068102, 1738980085, Long.MAX_VALUE, Long.MIN_VALUE})
    void sameNumbersAsJavaUtilRandom(long seed)
    {
        int[] bounds = {1, 2, 3, 9, 16, 81, 100, 729, 1 << 20, 1_000_000_007, Integer.MAX_VALUE};
        for (int bound : bounds) {
            Random expected = new Random(seed);
            JavaRandom actual = new JavaRandom(seed);
            for (int i = 0; i < NUMBERS; i++) {
                assertEquals(expected.nextInt(bound), actual.nextInt(bound), "seed " + seed + ", bound " + bound + ", number " + i);
            }
        }
    }

    @Test
    void mixedBoundsStayInStep()
    {
        Random expected = new Random(2059181683L);
        JavaRandom actual = new JavaRandom(2059181683L);
        for (int i = 1; i <= NUMBERS; i++) {
            int bound = i % 97 + 1;
            assertEquals(expected.nextInt(bound), actual.nextInt(bound), "number " + i);
        }
    }

    @Test
    void refusesBoundsBelowOne()
    {
        JavaRandom random = new JavaRandom(0);

        assertThrows(IllegalArgumentException.class, () -> random.nextInt(0));
        assertThrows(IllegalArgumentException.class, () -> random.nextInt(-5));
    }

    @Test
    void generatorsDoNotShareState()
    {
        RandomGenerator first = new RandomGenerator(7);
        int a = first.nextInt(1000);
        new RandomGenerator(0).nextInt(1000);  // used to re-seed the shared static generator
        int b = first.nextInt(1000);

        RandomGenerator alone = new RandomGenerator(7);
        assertEquals(a, alone.nextInt(1000));
        assertEquals(b, alone.nextInt(1000));
        assertEquals(7, first.getRandomSeed());
    }
}
