package sudoku.ui;

import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Color;
import java.util.Map;

/**
 * Swing helpers for the game window. Moved here from sudoku.utils.Utils so the solver,
 * generator and model do not depend on Swing or AWT.
 *
 * @author Gustavo L. Cavallin
 * Date: Jul 14, 2006
 */
public final class SwingUtils
{
    private SwingUtils()
    {
    }

    /**
     * Sets the size of every Swing font, keeping each font's family and style.
     */
    public static void setDefaultFont(int size)
    {
        for (Map.Entry<Object, Object> entry : UIManager.getDefaults().entrySet()) {
            Object key = entry.getKey();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource fr) {
                UIManager.put(key, new FontUIResource(fr.getFamily(), fr.getStyle(), size));
            }
        }
    }

    /**
     * A slightly darker shade of the color (5% darker).
     */
    public static Color getDarkerColor(Color color)
    {
        return new Color(Math.max((int) (color.getRed() * DARKER_FACTOR), 0),
                Math.max((int) (color.getGreen() * DARKER_FACTOR), 0),
                Math.max((int) (color.getBlue() * DARKER_FACTOR), 0));
    }

    private static final float DARKER_FACTOR = 0.95f;
}
