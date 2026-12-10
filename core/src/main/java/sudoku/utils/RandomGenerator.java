package sudoku.utils;

/**
 * The random numbers behind board generation. The same seed always gives the same numbers,
 * so the same seed always gives the same puzzle. Each instance has its own state.
 *
 * @author Gustavo L. Cavallin
 * Date: May 19, 2009
 * Time: 5:50:41 PM
 */
public class RandomGenerator
{
    private JavaRandom random;
    private long randomSeed;

    public RandomGenerator(long randomSeed)
    {
        initRandomGenerator(randomSeed);
    }

    private void initRandomGenerator(long seed)
    {
        randomSeed = seed;
        if (randomSeed == DEFAULT_SEED) {
            randomSeed = System.currentTimeMillis();
        }
        random = new JavaRandom(randomSeed);
    }

    public long getRandomSeed()
    {
        return randomSeed;
    }

    public int nextInt(int n)
    {
        return random.nextInt(n);
    }

    private static final int DEFAULT_SEED = -1;
}
