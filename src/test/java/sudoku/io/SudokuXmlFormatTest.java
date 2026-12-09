package sudoku.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import sudoku.TestBoards;
import sudoku.model.Board;
import sudoku.model.QuadrantDimension;
import sudoku.ui.Game;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The board and game file format must stay compatible with files written by XStream 1.1.2,
 * which the project used until 2026.
 */
class SudokuXmlFormatTest
{
    @TempDir
    Path tempDir;

    @Test
    void readsBoard() throws IOException
    {
        Board board = SudokuXmlFormat.readBoard(TestBoards.file("boards/145.xml"));

        assertEquals("145", board.getName());
        assertEquals(new QuadrantDimension(3, 3), board.getQuadrantDimension());
        assertEquals(59, board.countEmptyCells());
        assertEquals(2, board.getCell(1, 0));
        assertEquals(44, board.hashCode(), "the calculated hash should match the one XStream saved");
    }

    @Test
    void writesSameBytesAsXStream() throws IOException
    {
        File original = TestBoards.file("boards/145.xml");
        File copy = tempDir.resolve("145.xml").toFile();

        SudokuXmlFormat.writeBoard(SudokuXmlFormat.readBoard(original), copy);

        assertArrayEquals(Files.readAllBytes(original.toPath()), Files.readAllBytes(copy.toPath()));
    }

    @Test
    void boardSurvivesWriteAndRead() throws IOException
    {
        Board board = TestBoards.board("Sudoku_diabolical-aw.xml");
        board.setName("Tom & Jerry's <board>");
        File file = tempDir.resolve("board.xml").toFile();

        SudokuXmlFormat.writeBoard(board, file);
        Board read = SudokuXmlFormat.readBoard(file);

        assertEquals(board, read);
        assertEquals(board.getName(), read.getName());
        assertEquals(board.hashCode(), read.hashCode());
    }

    @Test
    void boardWithoutNameSurvivesWriteAndRead() throws IOException
    {
        Board board = new Board(new QuadrantDimension(2, 3));
        File file = tempDir.resolve("unnamed.xml").toFile();

        SudokuXmlFormat.writeBoard(board, file);
        Board read = SudokuXmlFormat.readBoard(file);

        assertNull(read.getName());
        assertEquals(new QuadrantDimension(2, 3), read.getQuadrantDimension());
        assertEquals(board, read);
    }

    @Test
    void readsBoardSavedBeforeThePackageRename() throws IOException
    {
        File file = TestBoards.file("files/legacy-sudokusolver-board.xml");
        assertTrue(Files.readString(file.toPath()).startsWith("<sudokusolver.model.Board>"));

        Board board = SudokuXmlFormat.readBoard(file);

        assertEquals(9, board.getDimension());
        assertFalse(board.isEmpty());
    }

    @Test
    void readsGameWithAuxiliaryCells() throws IOException
    {
        Game game = SudokuXmlFormat.readGame(TestBoards.file("files/game-with-auxiliary-cells.gxml"));

        assertNotNull(game.getInitialBoard());
        assertNotNull(game.getCurrentBoard());
        assertTrue(game.getCurrentBoard().countEmptyCells() < game.getInitialBoard().countEmptyCells(),
                "the game in progress should have more cells filled than the initial board");
        assertEquals(9, game.getAuxiliaryCells().length);
        assertEquals(9, game.getAuxiliaryCells()[0].length);
        assertEquals(3, game.getAuxiliaryCells()[0][0].length);
    }

    @Test
    void readsGameWithReferenceAttribute() throws IOException
    {
        File file = TestBoards.file("files/game-with-reference.gxml");
        assertTrue(Files.readString(file.toPath()).contains("reference=\"../../initialBoard/quadrantDimension\""));

        Game game = SudokuXmlFormat.readGame(file);

        assertSame(game.getInitialBoard().getQuadrantDimension(), game.getCurrentBoard().getQuadrantDimension(),
                "a reference should give the same object, as XStream did");
        assertEquals(new QuadrantDimension(3, 3), game.getCurrentBoard().getQuadrantDimension());
        assertNull(game.getAuxiliaryCells());
    }

    @Test
    void gameSurvivesWriteAndRead() throws IOException
    {
        Game game = SudokuXmlFormat.readGame(TestBoards.file("files/game-with-auxiliary-cells.gxml"));
        File file = tempDir.resolve("game.gxml").toFile();

        SudokuXmlFormat.writeGame(game, file);
        Game read = SudokuXmlFormat.readGame(file);

        assertEquals(game.getInitialBoard(), read.getInitialBoard());
        assertEquals(game.getCurrentBoard(), read.getCurrentBoard());
        assertArrayEquals(game.getAuxiliaryCells(), read.getAuxiliaryCells());
    }

    @Test
    void refusesGameFileAsBoard()
    {
        File game = TestBoards.file("files/game-with-reference.gxml");

        IOException e = assertThrows(IOException.class, () -> SudokuXmlFormat.readBoard(game));
        assertTrue(e.getMessage().contains("Not a Sudoku board"));
    }

    @Test
    void refusesBoardFileAsGame()
    {
        File board = TestBoards.file("boards/145.xml");

        IOException e = assertThrows(IOException.class, () -> SudokuXmlFormat.readGame(board));
        assertTrue(e.getMessage().contains("Not a Sudoku game"));
    }

    @Test
    void refusesValueTooLargeForTheBoard() throws IOException
    {
        String xml = Files.readString(TestBoards.file("boards/145.xml").toPath())
                .replaceFirst("<int>2</int>", "<int>10</int>");
        File file = write("bad-value.xml", xml);

        assertThrows(IOException.class, () -> SudokuXmlFormat.readBoard(file));
    }

    @Test
    void refusesBoxSizeOfZero() throws IOException
    {
        String xml = Files.readString(TestBoards.file("boards/145.xml").toPath())
                .replaceFirst("<width>3</width>", "<width>0</width>");
        File file = write("zero-box.xml", xml);

        IOException e = assertThrows(IOException.class, () -> SudokuXmlFormat.readBoard(file));
        assertTrue(e.getMessage().contains("at least 1×1"));
    }

    @Test
    void refusesFileThatIsNotXml() throws IOException
    {
        File file = write("not-xml.xml", "this is not a board");

        assertThrows(IOException.class, () -> SudokuXmlFormat.readBoard(file));
    }

    @Test
    void refusesExternalEntities() throws IOException
    {
        File secret = write("secret.txt", "5");
        String xml = "<?xml version=\"1.0\"?>\n"
                + "<!DOCTYPE b [<!ENTITY xxe SYSTEM \"" + secret.toURI() + "\">]>\n"
                + "<sudoku.model.Board><name>&xxe;</name></sudoku.model.Board>";
        File file = write("xxe.xml", xml);

        assertThrows(IOException.class, () -> SudokuXmlFormat.readBoard(file));
    }

    private File write(String name, String content) throws IOException
    {
        Path path = tempDir.resolve(name);
        Files.writeString(path, content, StandardCharsets.UTF_8);
        return path.toFile();
    }
}
