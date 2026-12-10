package sudoku.io;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
import sudoku.model.AbstractBoard;
import sudoku.model.Board;
import sudoku.model.QuadrantDimension;
import sudoku.model.exceptions.InvalidValueOnCellException;
import sudoku.ui.Game;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads and writes Sudoku board (.xml) and game (.gxml) files.<br>
 * <br>
 * The format is the one XStream 1.1.2 produced, which this project used until 2026,
 * so old files still open and new files still open in old versions:
 * <pre>
 * &lt;sudoku.model.Board&gt;
 *   &lt;board&gt;                      one int-array per x, one int per y (0 = empty)
 *     &lt;int-array&gt;&lt;int&gt;0&lt;/int&gt;...&lt;/int-array&gt;
 *   &lt;/board&gt;
 *   &lt;quadrantDimension&gt;&lt;width&gt;3&lt;/width&gt;&lt;height&gt;3&lt;/height&gt;&lt;/quadrantDimension&gt;
 *   &lt;name&gt;145&lt;/name&gt;           optional
 *   &lt;hashCode&gt;44&lt;/hashCode&gt;      optional; recalculated on read
 * &lt;/sudoku.model.Board&gt;
 * </pre>
 * Boards saved before 2006-08-22 use the root element {@code sudokusolver.model.Board}.
 * A game ({@code sudoku.ui.Game}) holds {@code initialBoard} and {@code currentBoard}
 * (same content as a board, with {@code class="sudoku.model.Board"}) and optional
 * {@code auxiliaryCells} (int-array-array per x, int-array per y, one int per auxiliary cell).
 * Any element may instead carry a {@code reference="../path"} attribute pointing to an
 * earlier element with the same content.
 *
 * @author Gustavo L. Cavallin
 * Date: Nov 5, 2026
 */
public final class SudokuXmlFormat
{
    private SudokuXmlFormat()
    {
    }

    /* -- Reading -- */

    public static Board readBoard(File file)
            throws IOException
    {
        Element root = parse(file).getDocumentElement();
        if (!BOARD_ROOT.equals(root.getTagName()) && !LEGACY_BOARD_ROOT.equals(root.getTagName())) {
            throw new IOException("Not a Sudoku board: root element is <" + root.getTagName() + ">");
        }
        return new Reader().readBoard(root);
    }

    public static Game readGame(File file)
            throws IOException
    {
        Element root = parse(file).getDocumentElement();
        if (!GAME_ROOT.equals(root.getTagName())) {
            throw new IOException("Not a Sudoku game: root element is <" + root.getTagName() + ">");
        }
        Reader reader = new Reader();
        Board initialBoard = reader.readBoardOrNull(child(root, "initialBoard"));
        Board currentBoard = reader.readBoardOrNull(child(root, "currentBoard"));
        int[][][] auxiliaryCells = reader.readAuxiliaryCells(child(root, "auxiliaryCells"));
        return new Game(initialBoard, currentBoard, auxiliaryCells);
    }

    /**
     * Reads elements and remembers each result, so a {@code reference} attribute
     * returns the same object XStream would have shared.
     */
    private static class Reader
    {
        private final Map<Element, Object> objects = new HashMap<>();

        Board readBoardOrNull(Element element)
                throws IOException
        {
            return element == null ? null : readBoard(element);
        }

        Board readBoard(Element element)
                throws IOException
        {
            element = resolve(element);
            Object cached = objects.get(element);
            if (cached != null) {
                return (Board) cached;
            }

            QuadrantDimension quadrantDimension = readDimension(required(element, "quadrantDimension"));
            Element nameElement = child(element, "name");
            String name = nameElement == null ? null : nameElement.getTextContent();
            Board board = new Board(name, quadrantDimension);

            List<Element> columns = children(required(element, "board"), "int-array");
            if (columns.size() != board.getDimension()) {
                throw new IOException("Board '" + name + "' should have " + board.getDimension() + " columns but has " + columns.size());
            }
            for (int x = 0; x < columns.size(); x++) {
                List<Element> cells = children(columns.get(x), "int");
                if (cells.size() != board.getDimension()) {
                    throw new IOException("Board '" + name + "' column " + x + " should have " + board.getDimension() + " cells but has " + cells.size());
                }
                for (int y = 0; y < cells.size(); y++) {
                    try {
                        board.setCell(x, y, parseInt(cells.get(y)));
                    } catch (InvalidValueOnCellException e) {
                        throw new IOException("Board '" + name + "': " + e.getMessage(), e);
                    }
                }
            }

            objects.put(element, board);
            return board;
        }

        QuadrantDimension readDimension(Element element)
                throws IOException
        {
            element = resolve(element);
            Object cached = objects.get(element);
            if (cached != null) {
                return (QuadrantDimension) cached;
            }
            QuadrantDimension dimension;
            try {
                dimension = new QuadrantDimension(parseInt(required(element, "width")), parseInt(required(element, "height")));
            } catch (IllegalArgumentException e) {
                throw new IOException(e.getMessage(), e);
            }
            objects.put(element, dimension);
            return dimension;
        }

        int[][][] readAuxiliaryCells(Element element)
                throws IOException
        {
            if (element == null) {
                return null;
            }
            element = resolve(element);
            List<Element> columns = children(element, "int-array-array");
            int[][][] cells = new int[columns.size()][][];
            for (int x = 0; x < columns.size(); x++) {
                List<Element> rows = children(columns.get(x), "int-array");
                cells[x] = new int[rows.size()][];
                for (int y = 0; y < rows.size(); y++) {
                    List<Element> values = children(rows.get(y), "int");
                    cells[x][y] = new int[values.size()];
                    for (int z = 0; z < values.size(); z++) {
                        cells[x][y][z] = parseInt(values.get(z));
                    }
                }
            }
            return cells;
        }
    }

    /* -- Writing -- */

    public static void writeBoard(AbstractBoard board, File file)
            throws IOException
    {
        XmlWriter out = new XmlWriter();
        out.start(BOARD_ROOT, null);
        writeBoardContent(out, board);
        out.end(BOARD_ROOT);
        out.writeTo(file);
    }

    public static void writeGame(Game game, File file)
            throws IOException
    {
        XmlWriter out = new XmlWriter();
        out.start(GAME_ROOT, null);
        writeGameBoard(out, "initialBoard", game.getInitialBoard());
        writeGameBoard(out, "currentBoard", game.getCurrentBoard());
        int[][][] auxiliaryCells = game.getAuxiliaryCells();
        if (auxiliaryCells != null) {
            out.start("auxiliaryCells", null);
            for (int[][] column : auxiliaryCells) {
                out.start("int-array-array", null);
                for (int[] cell : column) {
                    out.start("int-array", null);
                    for (int value : cell) {
                        out.text("int", String.valueOf(value));
                    }
                    out.end("int-array");
                }
                out.end("int-array-array");
            }
            out.end("auxiliaryCells");
        }
        out.end(GAME_ROOT);
        out.writeTo(file);
    }

    private static void writeGameBoard(XmlWriter out, String tag, AbstractBoard board)
    {
        if (board != null) {
            out.start(tag, "class=\"" + BOARD_ROOT + "\"");
            writeBoardContent(out, board);
            out.end(tag);
        }
    }

    /**
     * Writes a board as {@link Board}, whatever its actual class, in XStream's field order:
     * Board's own field first, then AbstractBoard's.
     */
    private static void writeBoardContent(XmlWriter out, AbstractBoard board)
    {
        int dimension = board.getDimension();
        out.start("board", null);
        for (int x = 0; x < dimension; x++) {
            out.start("int-array", null);
            for (int y = 0; y < dimension; y++) {
                out.text("int", String.valueOf(board.getCell(x, y)));
            }
            out.end("int-array");
        }
        out.end("board");

        QuadrantDimension quadrantDimension = board.getQuadrantDimension();
        out.start("quadrantDimension", null);
        out.text("width", String.valueOf(quadrantDimension.width()));
        out.text("height", String.valueOf(quadrantDimension.height()));
        out.end("quadrantDimension");

        if (board.getName() != null) {
            out.text("name", board.getName());
        }
        out.text("hashCode", String.valueOf(board.hashCode()));
    }

    /**
     * Builds the XML text the way XStream's pretty printer did:
     * two-space indent, "\n" line breaks, no XML declaration and no final line break.
     */
    private static class XmlWriter
    {
        private final StringBuilder xml = new StringBuilder();
        private int depth = 0;

        void start(String tag, String attributes)
        {
            newLine();
            xml.append('<').append(tag);
            if (attributes != null) {
                xml.append(' ').append(attributes);
            }
            xml.append('>');
            depth++;
        }

        void end(String tag)
        {
            depth--;
            newLine();
            xml.append("</").append(tag).append('>');
        }

        void text(String tag, String value)
        {
            newLine();
            xml.append('<').append(tag).append('>').append(escape(value)).append("</").append(tag).append('>');
        }

        private void newLine()
        {
            if (xml.length() > 0) {
                xml.append('\n');
            }
            for (int i = 0; i < depth; i++) {
                xml.append("  ");
            }
        }

        void writeTo(File file)
                throws IOException
        {
            Files.write(file.toPath(), xml.toString().getBytes(StandardCharsets.UTF_8));
        }
    }

    private static String escape(String text)
    {
        StringBuilder escaped = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            switch (c) {
                case '&':  escaped.append("&amp;");  break;
                case '<':  escaped.append("&lt;");   break;
                case '>':  escaped.append("&gt;");   break;
                case '"':  escaped.append("&quot;"); break;
                case '\'': escaped.append("&apos;"); break;
                default:   escaped.append(c);
            }
        }
        return escaped.toString();
    }

    /* -- XML helpers -- */

    /**
     * Parses a file with external entities and DTDs turned off,
     * so a crafted file cannot make the parser read other files or URLs.
     */
    private static Document parse(File file)
            throws IOException
    {
        try (InputStream in = Files.newInputStream(file.toPath())) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new DefaultHandler()); // Throws on fatal errors instead of printing them.
            return builder.parse(in);
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("Cannot read " + file.getName() + ": " + e.getMessage(), e);
        }
    }

    /**
     * Follows XStream's relative reference attribute, e.g.
     * {@code reference="../../initialBoard/quadrantDimension"} or {@code "../int[2]"}.
     */
    private static Element resolve(Element element)
            throws IOException
    {
        String reference = element.getAttribute("reference");
        if (reference.isEmpty()) {
            return element;
        }
        Node node = element;
        for (String step : reference.split("/")) {
            if (step.equals("..")) {
                node = node.getParentNode();
            } else {
                String name = step;
                int index = 1;
                int bracket = step.indexOf('[');
                if (bracket >= 0) {
                    name = step.substring(0, bracket);
                    index = Integer.parseInt(step.substring(bracket + 1, step.length() - 1));
                }
                List<Element> matches = children((Element) node, name);
                node = index <= matches.size() ? matches.get(index - 1) : null;
            }
            if (!(node instanceof Element)) {
                throw new IOException("Broken reference \"" + reference + "\" in <" + element.getTagName() + ">");
            }
        }
        return resolve((Element) node);
    }

    private static List<Element> children(Element parent, String tag)
    {
        List<Element> result = new ArrayList<>();
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element && ((Element) node).getTagName().equals(tag)) {
                result.add((Element) node);
            }
        }
        return result;
    }

    private static Element child(Element parent, String tag)
    {
        List<Element> matches = children(parent, tag);
        return matches.isEmpty() ? null : matches.get(0);
    }

    private static Element required(Element parent, String tag)
            throws IOException
    {
        Element element = child(parent, tag);
        if (element == null) {
            throw new IOException("Missing <" + tag + "> in <" + parent.getTagName() + ">");
        }
        return element;
    }

    private static int parseInt(Element element)
            throws IOException
    {
        String text = element.getTextContent().trim();
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IOException("Expected a number in <" + element.getTagName() + "> but found \"" + text + "\"", e);
        }
    }

    private static final String BOARD_ROOT = "sudoku.model.Board";
    private static final String LEGACY_BOARD_ROOT = "sudokusolver.model.Board";
    private static final String GAME_ROOT = "sudoku.ui.Game";
}
