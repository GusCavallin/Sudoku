package sudoku;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import sudoku.model.Board;
import sudoku.model.QuadrantDimension;
import sudoku.model.exceptions.InvalidValueOnCellException;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads and builds boards for the core tests. Files live in src/test/resources/sudoku.
 * <br>
 * The game's file format (sudoku.io.SudokuXmlFormat) belongs to the swing module, so this
 * helper reads the board files on its own: the board as one int-array per x with one int
 * per y, the box size, and the name. The swing module's tests cover the real reader.
 */
public final class TestBoards
{
    private TestBoards()
    {
    }

    /** A file under src/test/resources/sudoku, e.g. "boards/Sudoku_1.xml". */
    public static File file(String path)
    {
        URL url = resource(path);
        try {
            return new File(url.toURI());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** A board from src/test/resources/sudoku/boards. */
    public static Board board(String fileName)
    {
        try (InputStream in = resource("boards/" + fileName).openStream()) {
            Element root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(in).getDocumentElement();
            Element dimension = child(root, "quadrantDimension");
            Element name = child(root, "name");
            Board board = new Board(name == null ? null : name.getTextContent(),
                    new QuadrantDimension(intIn(child(dimension, "width")), intIn(child(dimension, "height"))));

            List<Element> columns = children(child(root, "board"), "int-array");
            for (int x = 0; x < columns.size(); x++) {
                List<Element> cells = children(columns.get(x), "int");
                for (int y = 0; y < cells.size(); y++) {
                    board.setCell(x, y, intIn(cells.get(y)));
                }
            }
            return board;
        } catch (Exception e) {
            throw new IllegalStateException("Cannot read test board " + fileName, e);
        }
    }

    /**
     * Builds a 9x9 board from 9 strings of 9 digits, '0' or '.' for an empty cell.
     * String i holds the cells x = i, y = 0..8, which is how the original tests listed them.
     */
    public static Board fromRows(String name, String... rows)
    {
        Board board = new Board(name, new QuadrantDimension(3, 3));
        for (int x = 0; x < rows.length; x++) {
            for (int y = 0; y < rows[x].length(); y++) {
                char c = rows[x].charAt(y);
                try {
                    board.setCell(x, y, c == '.' ? 0 : c - '0');
                } catch (InvalidValueOnCellException e) {
                    throw new IllegalArgumentException(e);
                }
            }
        }
        return board;
    }

    private static URL resource(String path)
    {
        URL url = TestBoards.class.getResource(path);
        if (url == null) {
            throw new IllegalArgumentException("Test resource not found: sudoku/" + path);
        }
        return url;
    }

    private static List<Element> children(Element parent, String tag)
    {
        List<Element> result = new ArrayList<>();
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element element && element.getTagName().equals(tag)) {
                result.add(element);
            }
        }
        return result;
    }

    private static Element child(Element parent, String tag)
    {
        List<Element> matches = children(parent, tag);
        return matches.isEmpty() ? null : matches.get(0);
    }

    private static int intIn(Element element)
    {
        return Integer.parseInt(element.getTextContent().trim());
    }
}
