package sudoku.utils;

import javax.swing.*;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.PlainDocument;

/**
 * @author Gustavo Cavallin
 * Date: Feb 19, 2009
 * Time: 2:19:53 PM
 */
public class IntTextField
        extends JTextField
{
    private int upperLimit;
    private int lowerLimit = 1;

    public IntTextField(int size, int upperLimit)
    {
        super("", size);
        this.upperLimit = upperLimit;
    }

    public IntTextField(int defaultValue, int lowerLimit, int upperLimit, int size)
    {
        super("", size);
        this.lowerLimit = lowerLimit;
        this.upperLimit = upperLimit;
        setValue(defaultValue);
    }

    protected Document createDefaultModel()
    {
        return new IntTextDocument();
    }

    public boolean isValid()
    {
        try {
            if (getDocument() != null) { // When the constructor is invoked the document has not been initialized yet.
                Integer.parseInt(getText());
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public void clear()
    {
        setText("");
    }

    public void setValue(int number)
    {
        setText(Integer.toString(number));
    }

    public int getValue()
    {
        try {
            return Integer.parseInt(getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void setUpperLimit(int upperLimit)
    {
        this.upperLimit = upperLimit;
    }

    public void setLowerLimit(int lowerLimit)
    {
        this.lowerLimit = lowerLimit;
    }

    class IntTextDocument
            extends PlainDocument
    {
        public void insertString(int offs, String str, AttributeSet a)
                throws BadLocationException {
            if (str == null)
                return;
            String oldString = getText(0, getLength());
            String newString = oldString.substring(0, offs) + str
                    + oldString.substring(offs);
            try {
                int digit = Integer.parseInt(newString + "0");
                if (digit <= upperLimit * 10 && digit >= lowerLimit * 10) { // Only allows numbers from 1 to upperLimit
                    super.insertString(offs, str, a);
                }
            } catch (NumberFormatException e) {
                // Ignore
            }
        }
    }
}