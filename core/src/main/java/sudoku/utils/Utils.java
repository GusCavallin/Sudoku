package sudoku.utils;

import java.util.List;
import java.util.ArrayList;
import java.io.Serializable;

/**
 * @author Gustavo L. Cavallin
 * Date: Jul 14, 2006
 * Time: 12:34:55 AM
 */
public class Utils
        implements Serializable
{
    /**
     * Returns a list containing the objects common to both lists.
     */
    public static List<Integer> intersection(List<Integer> list1, List<Integer> list2)
    {
        List<Integer> intersection = new ArrayList<>(list1);
        intersection.retainAll(list2);
        return intersection;
    }

    public static String getTabs(int level)
    {
        StringBuilder tabs = new StringBuilder();
        for (int i = 0; i < level; i++) {
            tabs.append(TAB);
        }
        return tabs.toString();

    }

    public static final String TAB = "  ";
}
