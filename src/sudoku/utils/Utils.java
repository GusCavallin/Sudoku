package sudoku.utils;

import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.io.Serializable;
import java.util.Map;

/**
 * @author Gustavo Cavallin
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

    public static void setDefaultFont(int size)
    {
        // UIManager.getLookAndFeelDefaults().put("defaultFont", new Font("Tahoma", Font.PLAIN, 48));
        for (Map.Entry<Object, Object> entry : javax.swing.UIManager.getDefaults().entrySet()) {
            Object key = entry.getKey();
            Object value = javax.swing.UIManager.get(key);
            if (value instanceof javax.swing.plaf.FontUIResource) {
                javax.swing.plaf.FontUIResource fr=(javax.swing.plaf.FontUIResource)value;
                javax.swing.plaf.FontUIResource f = new javax.swing.plaf.FontUIResource(fr.getFamily(), fr.getStyle(), size);
                javax.swing.UIManager.put(key, f);
            }
        }
    }

    public static Color getDarkerColor(Color color)
    {
        return new Color(Math.max((int)(color.getRed()  * DARKER_FACTOR), 0),
                Math.max((int)(color.getGreen()* DARKER_FACTOR), 0),
                Math.max((int)(color.getBlue() * DARKER_FACTOR), 0));
    }

    private static final float DARKER_FACTOR = 0.95f;
    public static final String TAB = "  ";
}
