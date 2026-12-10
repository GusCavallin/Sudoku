package sudoku.utils;

/**
 * The JDK's java.util.Random algorithm, copied exactly, so a seed gives the same
 * numbers on every platform: the generated puzzles depend only on the seed.
 * (TeaVM, which compiles the game for the browser, has a java.util.Random that
 * gives other numbers for the same seed.)
 * Only what the generator uses: nextInt(bound).
 *
 * @author Gustavo L. Cavallin
 * Date: Dec 9, 2026
 */
public class JavaRandom
{
    private static final long MULTIPLIER = 0x5DEECE66DL;
    private static final long ADDEND = 0xBL;
    private static final long MASK = (1L << 48) - 1;

    private long seed;

    public JavaRandom(long seed)
    {
        this.seed = (seed ^ MULTIPLIER) & MASK;
    }

    private int next(int bits)
    {
        seed = (seed * MULTIPLIER + ADDEND) & MASK;
        return (int) (seed >>> (48 - bits));
    }

    /**
     * A number from 0 (inclusive) to bound (exclusive), exactly as java.util.Random.nextInt(bound).
     */
    public int nextInt(int bound)
    {
        if (bound <= 0) {
            throw new IllegalArgumentException("bound must be positive");
        }
        int r = next(31);
        int m = bound - 1;
        if ((bound & m) == 0) {
            r = (int) ((bound * (long) r) >> 31);
        } else {
            for (int u = r; u - (r = u % bound) + m < 0; u = next(31)) {
                // Rejects values from the uneven top end of the range, as the JDK does.
            }
        }
        return r;
    }
}
