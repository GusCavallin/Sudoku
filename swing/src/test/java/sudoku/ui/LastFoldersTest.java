package sudoku.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The folders where a board and a game were last opened or saved are remembered between runs.
 * Uses a preferences node of its own, removed afterwards, so the game's own are not touched.
 */
class LastFoldersTest
{
    @TempDir
    Path temp;

    private Preferences preferences;
    private File defaultFolder;

    @BeforeEach
    void setUp() throws Exception
    {
        preferences = Preferences.userRoot().node("sudoku-test-last-folders-" + System.nanoTime());
        defaultFolder = Files.createDirectory(temp.resolve("default")).toFile();
    }

    @AfterEach
    void tearDown() throws BackingStoreException
    {
        preferences.removeNode();
        preferences.flush();
    }

    @Test
    void theDefaultFolderUntilAFileIsOpenedOrSaved()
    {
        LastFolders lastFolders = new LastFolders(preferences);
        assertEquals(defaultFolder, lastFolders.getBoardFolder(defaultFolder));
        assertEquals(defaultFolder, lastFolders.getGameFolder(defaultFolder));
    }

    @Test
    void boardAndGameFoldersAreRememberedApartAndInTheNextRun() throws Exception
    {
        File boards = Files.createDirectory(temp.resolve("boards")).toFile();
        File games = Files.createDirectory(temp.resolve("games")).toFile();

        LastFolders firstRun = new LastFolders(preferences);
        firstRun.boardFile(new File(boards, "Board.xml"));
        firstRun.gameFile(new File(games, "Game.gxml"));

        LastFolders nextRun = new LastFolders(preferences);
        assertEquals(boards, nextRun.getBoardFolder(defaultFolder));
        assertEquals(games, nextRun.getGameFolder(defaultFolder));
    }

    @Test
    void aFolderThatNoLongerExistsIsForgotten() throws Exception
    {
        File gone = Files.createDirectory(temp.resolve("gone")).toFile();
        LastFolders lastFolders = new LastFolders(preferences);
        lastFolders.boardFile(new File(gone, "Board.xml"));
        Files.delete(gone.toPath());

        assertEquals(defaultFolder, lastFolders.getBoardFolder(defaultFolder));
    }
}
