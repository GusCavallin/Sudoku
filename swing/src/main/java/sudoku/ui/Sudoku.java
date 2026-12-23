package sudoku.ui;

import sudoku.utils.Log;
import sudoku.utils.Utils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * This is the main Sudoku Game application.<br>
 * <br>
 * What is Sudoku? See:
 * <a href="https://en.wikipedia.org/wiki/Sudoku">Sudoku - Wikipedia</a>
 *
 * @author Gustavo L. Cavallin
 * Date: Feb 18, 2009
 * Time: 4:05:18 PM
 */
public class Sudoku
    extends JFrame
{
    private final JLabel statusLabel = new JLabel();
    private final JTextArea notesTextArea = new JTextArea();
    private final Map<String, JMenuItem> menuItemsMap = new HashMap<>();
    private final SudokuController sudokuController;
    private final Log log;

    public Sudoku(File propertiesFile)
    {
        super("Sudoku");
        log = Log.generateLog();
        log.enableDebug(false);
        sudokuController = new SudokuController(propertiesFile, this.getContentPane(), buildSizeChangeListener(), buildStatusListener(), buildKeyListener());
        log.println("Sudoku version " + VERSION + " - " + VERSION_DATE);
    }

    private SizeChangeListener buildSizeChangeListener()
    {
        return new SizeChangeListener() {
            public void adjustSize() {
                adjustFrameSize();
            }
        };
    }

    private StatusListener buildStatusListener()
    {
        return new StatusListener() {
            public void setStatus(String statusMessage)
            {
                statusLabel.setText(statusMessage);
                log.println("Status: " + statusMessage);
                log.flush();
            }
        };
    }

    private KeyListener buildKeyListener()
    {
        return new KeyListener() {
            public void keyTyped(KeyEvent a) {} // Ignore
            public void keyPressed(KeyEvent a) {} // Ignore
            public void keyReleased(KeyEvent a) {
//                        setStatus("Game on progress...");
                updateMenuItems();
            }
        };
    }

    private void addAMenuItem(String text, int key, Container container)
    {
        JMenuItem menuItem = new JMenuItem(text, key);
        menuItem.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.ALT_MASK));
        menuItem.addActionListener(buildActionListener());
//        menuItem.getAccessibleContext().setAccessibleDescription(NEW);
        menuItemsMap.put(text, menuItem);
        container.add(menuItem);
    }

    private ActionListener buildActionListener()
    {
        return new ActionListener() {
            public void actionPerformed(ActionEvent event)
            {
                String command = event.getActionCommand();

                switch (command) {
                    case NEW:
                        if (sudokuController.newBoard()) {
                            updateMenuItems();
                        }
                        break;
                    case OPEN_BOARD:
                        if (sudokuController.openBoard()) {
                            updateMenuItems();
                        }
                        break;
                    case OPEN_GAME:
                        if (sudokuController.openGame()) {
                            updateMenuItems();
                        }
                        break;
                    case SAVE_GAME:
                        sudokuController.saveGame();
                        break;
                    case SAVE_BOARD:
                        sudokuController.saveBoard();
//                } else if (command.equals(CHANGE_DIMENSION)) {
//                    sudokuController.changeDimension();
                        break;
                    case QUIT:
                        sudokuController.quitGame();
                        break;
                    case GENERATE: {
                        Runnable runnable = () -> {
                            if (sudokuController.generate()) {
                                updateMenuItems();
                            }
                        };
                        new Thread(runnable).start();
                        break;
                    }
                    case GENERATE_RANDOM: {
                        Runnable runnable = () -> {
                            if (sudokuController.generateRandom()) {
                                updateMenuItems();
                            }
                        };
                        new Thread(runnable).start();
                        break;
                    }
                    case RESTART_GAME:
                        if (sudokuController.restartGame()) {
                            updateMenuItems();
                        }
                        break;
                    case RESUME_GAME:
                        sudokuController.resumeGame();  // It always executes (no Yes/No dialog)
                        updateMenuItems();
                        break;
                    case SET_AS_INITIAL:
                        sudokuController.setAsInitialBoard(); // It always executes (no Yes/No dialog)
                        updateMenuItems();
                        break;
                    case CLEAR_INITIAL:
                        if (sudokuController.clearInitialBoard() != null) {
                            updateMenuItems();
                        }
                        break;
                    case CHECK_SOLUTION:
                        sudokuController.checkProgress();
                        break;
                    case SHOW_SOLUTION:
                        if (sudokuController.showSolution()) {
                            updateMenuItems();
                        }
                        break;
                    case SAVE_STEP_BY_STEP_SOLUTION:
                        sudokuController.saveStepByStepSolution();
                        break;
                    case ABOUT:
                        sudokuController.showAbout();
                        break;
                }
            }
        };
    }

    private void addComponentsToPane()
    {
        // Init status label
        Container pane = this.getContentPane();
        pane.add(statusLabel, BorderLayout.PAGE_END);
        pane.add(sudokuController.getBoardViewPanel(), BorderLayout.CENTER);
        pane.add(notesTextArea, BorderLayout.SOUTH);

        // Create the menu bar.
        JMenuBar menuBar = new JMenuBar();

        // Build the first menu: Puzzle (new puzzles, opening and saving)
        JMenu menu = new JMenu("Puzzle");
        menu.setMnemonic(KeyEvent.VK_U);
        menu.getAccessibleContext().setAccessibleDescription("Puzzle Menu");
        menuBar.add(menu);

        addAMenuItem(NEW, KeyEvent.VK_N, menu);
        addAMenuItem(OPEN_GAME, KeyEvent.VK_O, menu);
        addAMenuItem(OPEN_BOARD, KeyEvent.VK_B, menu);
        // addAMenuItem(CHANGE_DIMENSION, KeyEvent.VK_C, menu);
        menu.addSeparator();
        addAMenuItem(GENERATE, KeyEvent.VK_G, menu);
        addAMenuItem(GENERATE_RANDOM, KeyEvent.VK_R, menu);
        menu.addSeparator();
        addAMenuItem(SAVE_GAME, KeyEvent.VK_S, menu);
        addAMenuItem(SAVE_BOARD, KeyEvent.VK_A, menu);
        menu.addSeparator();
        addAMenuItem(QUIT, KeyEvent.VK_Q, menu);

        // Build the second menu: Play (the puzzle on screen)
        menu = new JMenu("Play");
        menu.setMnemonic(KeyEvent.VK_Y);
        menu.getAccessibleContext().setAccessibleDescription("Play Menu");
        menuBar.add(menu);

        addAMenuItem(RESTART_GAME, KeyEvent.VK_E, menu);
        addAMenuItem(RESUME_GAME, KeyEvent.VK_C, menu);
        addAMenuItem(SET_AS_INITIAL, KeyEvent.VK_I, menu);
        addAMenuItem(CLEAR_INITIAL, KeyEvent.VK_L, menu);
        menu.addSeparator();
        addAMenuItem(CHECK_SOLUTION, KeyEvent.VK_P, menu);
        addAMenuItem(SHOW_SOLUTION, KeyEvent.VK_X, menu);
        addAMenuItem(SAVE_STEP_BY_STEP_SOLUTION, KeyEvent.VK_H, menu);

        // Build the third menu: About
        menu = new JMenu(ABOUT);
        menu.setMnemonic(KeyEvent.VK_T);
        menu.getAccessibleContext().setAccessibleDescription("About Menu");
        menuBar.add(menu);

        addAMenuItem(ABOUT, KeyEvent.VK_A, menu);
        this.setJMenuBar(menuBar);
        updateMenuItems();
    }

    private void updateMenuItems()
    {
        final boolean isCurrentBoardEmpty = sudokuController.isCurrentBoardEmpty();
        final boolean isCurrentBoardFull = sudokuController.isCurrentBoardFull();
        final boolean isInitialBoardEmpty = sudokuController.isInitialBoardEmpty();
        final boolean isCurrentlyDisplayedBoardEqualsToInitialBoard = sudokuController.isCurrentlyDisplayedBoardEqualsToInitialBoard();
        final boolean isCurrentBoardEqualsToInitialBoard = sudokuController.isCurrentBoardEqualsToInitialBoard();
        if (!isCurrentBoardFull) {
            sudokuController.resetSolutionShown();
        }
        menuItemsMap.get(RESTART_GAME).setEnabled(!isInitialBoardEmpty && !isCurrentlyDisplayedBoardEqualsToInitialBoard);
        menuItemsMap.get(RESUME_GAME).setEnabled(isCurrentlyDisplayedBoardEqualsToInitialBoard && !isCurrentBoardEqualsToInitialBoard || sudokuController.isSolutionShown());
        menuItemsMap.get(SET_AS_INITIAL).setEnabled(!isCurrentBoardEmpty && !isCurrentBoardFull && isInitialBoardEmpty); // !isCurrentlyDisplayedBoardEqualsToInitialBoard);
        menuItemsMap.get(CLEAR_INITIAL).setEnabled(!isInitialBoardEmpty && !isCurrentBoardFull);
        menuItemsMap.get(CHECK_SOLUTION).setEnabled(!isInitialBoardEmpty && !isCurrentBoardEmpty);
        menuItemsMap.get(SHOW_SOLUTION).setEnabled(!isInitialBoardEmpty && !isCurrentBoardFull);
        menuItemsMap.get(SAVE_STEP_BY_STEP_SOLUTION).setEnabled(!isInitialBoardEmpty);
    }

    public void startGame()
    {
        addComponentsToPane();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                sudokuController.quitGame();
            }
        });
        adjustFrameSize();
        setResizable(false);
        setLocationRelativeTo(null);
        setVisible(true);
        if (sudokuController.initGame()) {
            updateMenuItems();
        }
    }

    private void adjustFrameSize()
    {
        statusLabel.setText("-|-"); // Needed for packing tightly.
        pack();
        setMinimumSize(getPreferredSize());
        setSize(getPreferredSize());
    }

    public static void main(String[] args)
    {
        final Sudoku sudoku = new Sudoku(new File("conf/sudoku.config"));
        sudoku.startGame();
    }

    private static final String NEW = "New game...";
    private static final String OPEN_BOARD = "Open board...";
    private static final String OPEN_GAME = "Open game in progress...";
    // private static final String CHANGE_DIMENSION = "Change Board Dimension...";
    private static final String SAVE_GAME = "Save game in progress as...";
    private static final String SAVE_BOARD = "Save board as...";
    private static final String QUIT = "Quit";

    private static final String GENERATE = "Generate board...";
    private static final String GENERATE_RANDOM = "Generate random board";
    private static final String RESTART_GAME = "Restart game";
    private static final String RESUME_GAME = "Resume game";
    private static final String SET_AS_INITIAL = "Set as initial board";
    private static final String CLEAR_INITIAL = "Clear initial board";
    private static final String CHECK_SOLUTION = "Check progress";
    private static final String SHOW_SOLUTION = "Show solution";
    private static final String SAVE_STEP_BY_STEP_SOLUTION = "Save step-by-step solution";
    private static final String ABOUT = "About";

    public static final String VERSION = "8.13.1";
//    public static final String VERSION_DATE = "April 6, 2011"; // 6.0
//    public static final String VERSION_DATE = "November 8, 2014"; // 6.1
//    public static final String VERSION_DATE = "November 10, 2014"; // 6.5 - Updated solver.
//    public static final String VERSION_DATE = "November 17, 2014"; // 7.0 - Board has auxiliary cells!
//    public static final String VERSION_DATE = "November 21, 2014"; // 8.0 - Current board and auxiliary cells can be saved as a Game! You can also "Resume" a game after showing a solution or restarting a game.
//    public static final String VERSION_DATE = "January 19, 2016"; // 8.1 - Added default game path (a game property). Added Save Board action.
//    public static final String VERSION_DATE = "September 20, 2018"; // 8.3 - Fixed problem with "Set initial board" after showing solution. Fixed menu shortcuts. Now, you cannot set initial board on full board. Other SudokuController fixes. Menus are not capitalized now.
//    public static final String VERSION_DATE = "October 12, 2018"; // 8.5 - last used folder added. Default settings were specified (no property file needed).
//    public static final String VERSION_DATE = "February 1, 2022"; // 8.5.1 - Some minor changes to remove warnings
//    public static final String VERSION_DATE = "November 5, 2026"; // 8.6.0 - Builds with Maven and runs on Java 21+. XStream replaced by a built-in XML reader/writer. JUnit tests.
//    public static final String VERSION_DATE = "November 5, 2026"; // 8.6.1 - Asks to ignore changes only when there are unsaved changes.
//    public static final String VERSION_DATE = "December 10, 2026"; // 8.7.0 - The game in the browser (web/app), installable and offline. Core split into Maven modules.
//    public static final String VERSION_DATE = "December 10, 2026"; // 8.8.0 - Boards of every size generate: a stuck generation starts again from a complete solution.
//    public static final String VERSION_DATE = "December 14, 2026"; // 8.9.0 - Menus named Puzzle and Play. The last board and game folders are remembered after the game closes.
//    public static final String VERSION_DATE = "December 15, 2026"; // 8.10.0 - The browser version gets undo and redo, confetti and a hidden-mistakes setting; the desktop game is unchanged.
//    public static final String VERSION_DATE = "December 15, 2026"; // 8.11.0 - The browser version gets a steadier layout and My games with rename and a filter; the desktop game is unchanged.
//    public static final String VERSION_DATE = "December 15, 2026"; // 8.12.0 - The browser version lets you choose how much Check progress helps, or turn it off; the desktop game is unchanged.
//    public static final String VERSION_DATE = "December 23, 2026"; // 8.13.0 - The browser version congratulates once per puzzle, and has separate Open game and Save game dialogs; the desktop game is unchanged.
    public static final String VERSION_DATE = "December 23, 2026"; // 8.13.1 - The browser version no longer locks a finished game when it is opened; the desktop game is unchanged.
}
