package sudoku.ui;

import java.io.File;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * The folders where a board and a game were last opened or saved, remembered between runs in the
 * user's preferences (the registry on Windows, a file under the home folder elsewhere). A folder
 * that no longer exists is forgotten, and the default folder is used instead.
 *
 * @author Gustavo L. Cavallin
 */
class LastFolders
{
    private static final String BOARD_FOLDER = "lastBoardFolder";
    private static final String GAME_FOLDER = "lastGameFolder";

    private final Preferences preferences;

    /** The user's preferences for the game. */
    LastFolders()
    {
        this(Preferences.userNodeForPackage(LastFolders.class));
    }

    LastFolders(Preferences preferences)
    {
        this.preferences = preferences;
    }

    File getBoardFolder(File defaultFolder)
    {
        return get(BOARD_FOLDER, defaultFolder);
    }

    File getGameFolder(File defaultFolder)
    {
        return get(GAME_FOLDER, defaultFolder);
    }

    /** The folder of a board file just opened or saved. */
    void boardFile(File file)
    {
        put(BOARD_FOLDER, file);
    }

    /** The folder of a game file just opened or saved. */
    void gameFile(File file)
    {
        put(GAME_FOLDER, file);
    }

    private File get(String key, File defaultFolder)
    {
        String path = preferences.get(key, null);
        if (path != null) {
            File folder = new File(path);
            if (folder.isDirectory()) {
                return folder;
            }
        }
        return defaultFolder;
    }

    private void put(String key, File file)
    {
        File folder = file.getAbsoluteFile().getParentFile();
        if (folder == null) {
            return;
        }
        preferences.put(key, folder.getPath());
        try {
            preferences.flush();
        } catch (BackingStoreException ignored) {
            // Not remembered on disk this time; the folder is still used until the game closes.
        }
    }
}
