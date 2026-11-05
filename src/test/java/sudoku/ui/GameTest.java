package sudoku.ui;

import org.junit.jupiter.api.Test;
import sudoku.TestBoards;
import sudoku.io.SudokuXmlFormat;
import sudoku.model.Board;
import sudoku.model.exceptions.SudokuException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks how the game decides whether there are unsaved changes:
 * it compares the game on screen with the game as last saved or opened.
 */
class GameTest
{
    private static Game savedGame() throws IOException
    {
        return SudokuXmlFormat.readGame(TestBoards.file("files/game-with-auxiliary-cells.gxml"));
    }

    private static Game copyOf(Game game)
    {
        int[][][] aux = game.getAuxiliaryCells();
        int[][][] auxCopy = new int[aux.length][aux[0].length][];
        for (int x = 0; x < aux.length; x++) {
            for (int y = 0; y < aux[x].length; y++) {
                auxCopy[x][y] = aux[x][y].clone();
            }
        }
        return new Game(new Board(game.getInitialBoard()), new Board(game.getCurrentBoard()), auxCopy);
    }

    /**
     * What the controller does: the initial board comes from the game, the rest from the screen.
     */
    private static Game captureScreen(BoardView view, Game game) throws SudokuException
    {
        Game state = new Game(new Board(game.getInitialBoard()), null, null);
        view.updateCurrentGame(state);
        return state;
    }

    @Test
    void copyHasSameContent() throws IOException
    {
        Game game = savedGame();

        assertTrue(copyOf(game).hasSameContentAs(game));
    }

    @Test
    void newDigitIsAChange() throws Exception
    {
        Game game = savedGame();
        Game changed = copyOf(game);
        Board current = (Board) changed.getCurrentBoard();
        current.setCell(0, 0, current.getCell(0, 0) == 1 ? 2 : 1);

        assertFalse(changed.hasSameContentAs(game));
    }

    @Test
    void newPencilMarkIsAChange() throws IOException
    {
        Game game = savedGame();
        Game changed = copyOf(game);
        changed.getAuxiliaryCells()[4][4][2]++;

        assertFalse(changed.hasSameContentAs(game));
    }

    @Test
    void newInitialBoardIsAChange() throws IOException
    {
        Game game = savedGame();
        Game changed = new Game(new Board(game.getCurrentBoard()), game.getCurrentBoard(), game.getAuxiliaryCells());

        assertFalse(changed.hasSameContentAs(game));
    }

    @Test
    void boardNamesDoNotCount() throws IOException
    {
        Game game = savedGame();
        Game renamed = copyOf(game);
        ((Board) renamed.getCurrentBoard()).setName("Another name");

        assertTrue(renamed.hasSameContentAs(game));
    }

    @Test
    void noGameIsAlwaysAChange() throws IOException
    {
        assertFalse(savedGame().hasSameContentAs(null));
    }

    @Test
    void openedGameShownOnScreenHasNoChanges() throws Exception
    {
        Game game = savedGame();
        BoardView view = new BoardView(game.getCurrentBoard().getQuadrantDimension(), null);
        view.updateView(game);

        assertTrue(captureScreen(view, game).hasSameContentAs(game),
                "a game just opened (or saved) should not count as changed");
    }

    @Test
    void screenWithANewDigitHasChanges() throws Exception
    {
        Game game = savedGame();
        BoardView view = new BoardView(game.getCurrentBoard().getQuadrantDimension(), null);
        view.updateView(game);
        Game saved = captureScreen(view, game);

        Game typed = copyOf(game);
        Board current = (Board) typed.getCurrentBoard();
        int x = 0;
        int y = 0;
        while (current.getCell(x, y) != 0) {  // find an empty cell, as a player would
            x = (x + 1) % 9;
            y = x == 0 ? y + 1 : y;
        }
        current.setCell(x, y, 5);
        view.updateView(typed);

        assertFalse(captureScreen(view, game).hasSameContentAs(saved));
    }
}
