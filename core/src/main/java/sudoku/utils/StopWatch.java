package sudoku.utils;

import java.util.Date;

/**
 * @author Gustavo L. Cavallin
 * Date: May 18, 2009
 * Time: 7:34:53 PM
 */
public class StopWatch
{
    private final Date startDate;

    public StopWatch()
    {
        startDate = new Date();
    }

    /**
     * Returns the elapsed miliseconds since the initialization of this object
     *
     */
    public long getElapsedMiliseconds()
    {
        return new Date().getTime() - startDate.getTime();
    }

    public String getElapsedTime()
    {
        return getElapsedTime(getElapsedMiliseconds());
    }

    private static String getElapsedTime(long ms)
    {
        return getElapsedTime(ms, false);
    }

    private static String getElapsedTime(long ms, boolean shortFormat)
    {
        StringBuffer time = new StringBuffer();

        if (ms > 1000) {
            if (ms > 60000) {
                time.append((ms / 1000) / 60);
                time.append((shortFormat)?":":"m ");
            }
            time.append((ms / 1000) % 60);
            time.append((shortFormat)?".":"s ");
        }
        time.append((ms % 1000));
        if (!shortFormat) time.append("ms");

        return time.toString();
    }

    public static void main(String[] args)
    {
        System.out.println(StopWatch.getElapsedTime(200));
        System.out.println(StopWatch.getElapsedTime(1200));
        System.out.println(StopWatch.getElapsedTime(6200));
        System.out.println(StopWatch.getElapsedTime(60200));
        System.out.println(StopWatch.getElapsedTime(155200));
        System.out.println(StopWatch.getElapsedTime(1235200));
    }
}
