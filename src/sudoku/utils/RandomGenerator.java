package sudoku.utils;

import java.util.Random;

/**
 * @author Gustavo Cavallin
 * Date: May 19, 2009
 * Time: 5:50:41 PM
 */
public class RandomGenerator
{
    private static Random random;
    private static long randomSeed;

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
        random = new Random(randomSeed);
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
