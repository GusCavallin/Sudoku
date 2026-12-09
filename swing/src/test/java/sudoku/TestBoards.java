package sudoku;

import sudoku.io.SudokuXmlFormat;
import sudoku.model.Board;
import sudoku.model.QuadrantDimension;
import sudoku.model.exceptions.InvalidValueOnCellException;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;

/**
 * Loads and builds boards for tests. Files live in src/test/resources/sudoku.
 */
public final class TestBoards
{
    private TestBoards()
    {
    }

    /** A file under src/test/resources/sudoku, e.g. "boards/Sudoku_1.xml". */
    public static File file(String path)
    {
        URL url = TestBoards.class.getResource(path);
        if (url == null) {
            throw new IllegalArgumentException("Test resource not found: sudoku/" + path);
        }
        try {
            return new File(url.toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    /** A board from src/test/resources/sudoku/boards. */
    public static Board board(String fileName)
    {
        try {
            return SudokuXmlFormat.readBoard(file("boards/" + fileName));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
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
}
