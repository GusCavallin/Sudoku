package sudoku.model;

import java.io.Serializable;

/**
 * @author Gustavo L. Cavallin
 * Date: Feb 18, 2009
 * Time: 9:30:11 PM
 */
public enum BoardComplexity
        implements Serializable
{
    EASY ("Easy"),
    MODERATE ("Moderate"),
    DIFFICULT ("Difficult"),
    SOLUTION_NOT_FOUND ("Solution Not Found");

    private final String text;

    BoardComplexity(String text)
    {
        this.text = text;
    }

    public boolean lowerThan(BoardComplexity bc)
    {
        return this.ordinal() < bc.ordinal();
    }

    public String toString()
    {
        return text;
    }
}
