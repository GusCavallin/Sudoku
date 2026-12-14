package sudoku.ui;

import sudoku.io.SudokuXmlFormat;
import sudoku.generator.BoardGenerator;
import sudoku.model.AbstractBoard;
import sudoku.model.Board;
import sudoku.model.QuadrantDimension;
import sudoku.model.exceptions.SudokuException;
import sudoku.solver.Solver;
import sudoku.utils.Log;

import javax.swing.*;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.KeyListener;
import java.io.File;
import java.util.Random;

/**
 * Created by IntelliJ IDEA.
 * @author Gustavo L. Cavallin
 * Date: 3/22/11
 * Time: 11:17 PM
 */
public class SudokuController
{
    private final Log log;
    private final SizeChangeListener sizeChangeListener;
    private final Container container;
    private final SudokuProperties sudokuProperties;
    private QuadrantDimension quadrantDimension;
    private Game game;
    private final BoardView boardView;
    private final StatusListener statusListener;
    private QuadrantDimension oldQuadrantDimension;
    private boolean solutionShown = false;
    private Game savedState; // The game as last saved, opened, created or generated. null = unknown.
    private final LastFolders lastFolders = new LastFolders();

    public SudokuController(File propertiesFile, Container container, SizeChangeListener sizeChangeListener, StatusListener statusListener, KeyListener keyListener)
    {
        log = Log.generateLog();
        this.sizeChangeListener = sizeChangeListener;
        this.container = container;
        sudokuProperties = new SudokuProperties(propertiesFile, log);
        SwingUtils.setDefaultFont(sudokuProperties.getFontSize());
        quadrantDimension = sudokuProperties.getQuadrantDimensions();
        game = new Game();
        boardView = new BoardView(quadrantDimension, keyListener);
        resetInitialBoard();
        this.statusListener = statusListener;
        setStatus("Welcome to Sudoku!");
        markSaved(); // The empty starting board has nothing to lose.
    }

    boolean isCurrentBoardFull()
    {
        return boardView.isFull();
    }

    boolean isCurrentBoardEmpty()
    {
        return boardView.isEmpty();
    }

    boolean isInitialBoardEmpty()
    {
        return game.initialBoard.isEmpty();
    }

    boolean isCurrentlyDisplayedBoardEqualsToInitialBoard()
    {
        return boardView.equalsTo(game.initialBoard);
    }

    boolean isCurrentBoardEqualsToInitialBoard()
    {
        return game.initialBoard.equals(game.currentBoard);
    }

    boolean isSolutionShown()
    {
        return solutionShown;
    }

    void resetSolutionShown()
    {
        this.solutionShown = false;
    }

    JPanel getBoardViewPanel()
    {
        return boardView.getPanel();
    }

    // public boolean changeDimension()
    boolean newBoard()
    {
        boolean operationDone = false;

        JTextField name = new JTextField("New Empty Board");
        // IntTextField width = new IntTextField(quadrantDimension.width(), MIN_QUADRANT_DIMENSION, MAX_QUADRANT_DIMENSION, 2);
        // IntTextField height = new IntTextField(quadrantDimension.height(), MIN_QUADRANT_DIMENSION, MAX_QUADRANT_DIMENSION, 2);
        JComboBox<Integer> width = new JComboBox<>(VALID_QUADRANT_DIMENSIONS);
        JComboBox<Integer> height = new JComboBox<>(VALID_QUADRANT_DIMENSIONS);
        width.setSelectedItem(quadrantDimension.width());
        height.setSelectedItem(quadrantDimension.height());

        Object[] msg = {
                "Board name:", name,
                "Quadrant width:", width,    // (min: " + MIN_QUADRANT_DIMENSION + ", max: " + MAX_QUADRANT_DIMENSION + ")
                "Quadrant height:", height}; // (min: " + MIN_QUADRANT_DIMENSION + ", max: " + MAX_QUADRANT_DIMENSION + ")
        // TODO:  I can add the number of auxiliary cells...

        JOptionPane op = new JOptionPane(msg, JOptionPane.QUESTION_MESSAGE, JOptionPane.OK_CANCEL_OPTION, null, null);
        JDialog dialog = op.createDialog(container, "Enter new board's dimensions...");
        dialog.setVisible(true);

        int response = JOptionPane.CANCEL_OPTION;
        try {
            response = (Integer) op.getValue();
        } catch(Exception uninitializedValue) { /**/ }

        if(response == JOptionPane.OK_OPTION) {
//            int w = width.getValue();
//            int h = height.getValue();
            int w = (int) width.getSelectedItem();
            int h = (int) height.getSelectedItem();
            if (w > 1 && h > 1) { // This validation is not needed anymore
                quadrantDimension = new QuadrantDimension(w, h);
//                game.currentBoard = newEmptyBoard(name.getText(), quadrantDimension);
                game.currentBoard = new Board(name.getText(), quadrantDimension);
                resetInitialBoard();
                if (boardView.updateViewInitAuxiliary(game.currentBoard, null)) {
                    sizeChangeListener.adjustSize();
                }
                setStatus(game.currentBoard, "has been created.");
                // log.println("New Dimension: " + w + ", " + h);
                operationDone = true;
                resetSolutionShown();
                markSaved();
            }
        } else {
            log.debug("New board operation cancelled.");
        }
        return operationDone;
    }

//    public Board newEmptyBoard(String name, Dimension quadrantDimension)
//    {
//        return new Board(name, quadrantDimension);
//    }

    private void generateBoard(long seed)
            throws SudokuException
    {
        setStatus("Generating board with seed " + seed + "...");
        BoardGenerator boardGenerator = new BoardGenerator(quadrantDimension.width(), quadrantDimension.height(), seed, log);
        game = new Game(boardGenerator.generateBoard(sudokuProperties.getGeneratorDifficultyLevel()));
//        boolean sizeUpdated = boardView.updateView(game);
        boardView.updateView(game);
        resetSolutionShown();
        // After a new board has been created, the size of the cells shrinks because there are no BOLD cells.
        // Therefore, when a new board is generated (and cells are marked bold) the adjustSize method needs to be called.
        if (!quadrantDimension.equals(oldQuadrantDimension)) {  // The first time I generate a board, the size will change (because of bold cells).
            sizeChangeListener.adjustSize();
            oldQuadrantDimension = quadrantDimension;
        }
        setStatus(game.currentBoard, "is shown. Empty cells: " + boardView.countEmptyCells());
        markSaved();
    }

    public boolean generate()
    {
        String input = (String)JOptionPane.showInputDialog(container, "Enter a numeric seed:", "Generate board", JOptionPane.QUESTION_MESSAGE, null, null, "0");

        int seed = -1;
        try {
            seed = Integer.parseInt(input);
            generateBoard(seed);
            return true;
        } catch (NumberFormatException exc) {
            if (input != null) {
                setStatus("Board generation cancelled. The seed must be a numeric value.");
            }
        } catch (SudokuException e) {
            setStatus("Board generation with seed: " + seed + " failed.");
            showErrorMessage(e);
        }

        return false;
    }

    public boolean generateRandom()
    {
        int response = JOptionPane.YES_OPTION;

        if (sudokuProperties.getConfirmGenerateRandom() && hasUnsavedChanges()) {
            response = showStandardConfirmDialog("generate a random board");
        }

        if (response == JOptionPane.YES_OPTION) {
            return generateRandomBoard();
        }
        return false;
    }

    private boolean generateRandomBoard()
    {
        Random r = new Random(); // RandomGenerator can be used here
        int seed = Math.abs(r.nextInt()); // 0 has 1/2 the probability because of the abs() function.
        try {
            generateBoard(seed);
            return true;
        } catch (SudokuException exc) {
            if (sudokuProperties.getRetryOnGenerationError()) {
                // Try again (and again)
                log.println("Board generation with seed: " + seed + " failed. Retrying...");
                return generateRandomBoard();
            } else {
                log.println("Board generation with seed: " + seed + " failed.");
                showErrorMessage(exc);
            }
        }
        return false;
    }

    boolean initGame()
    {
        if (sudokuProperties.getGenerateOnStartUp()) {
            return generateRandomBoard();
        }
        return false;
    }

//    public boolean newBoard()
//    {
//        int response = JOptionPane.YES_OPTION;
//        if (getBooleanProperty("sudoku.confirm_new")) {
//            response = showStandardConfirmDialog("Create a New Board");
//        }
//
//        if (response == JOptionPane.YES_OPTION) {
//            setStatus(boardView.newEmptyBoard(), "is shown.");
//            return true;
//        } else {
//            log.debug("New operation ignored.");
//        }
//        return false;
//    }

    /** Where a board was last opened or saved, even in an earlier run, or else the default folder. */
    private File getBoardFolder()
    {
        return lastFolders.getBoardFolder(sudokuProperties.getDefaultGamePath());
    }

    /** Where a game was last opened or saved, even in an earlier run, or else the default folder. */
    private File getGameFolder()
    {
        return lastFolders.getGameFolder(sudokuProperties.getDefaultGamePath());
    }

    boolean openBoard()
    {
        // Opens a File Chooser on the current Working Directory
        JFileChooser fileChooser = new JFileChooser(getBoardFolder());
        fileChooser.setFileFilter(boardFileNameExtensionFilter);
        fileChooser.setDialogTitle("Open board");
        int returnVal = fileChooser.showOpenDialog(container);

        if (returnVal == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            //This is where a real application would open the file.
            try {
                game.currentBoard = SudokuXmlFormat.readBoard(file);
                quadrantDimension = game.currentBoard.getQuadrantDimension();
                game.initialBoard = game.currentBoard; // TODO: A Board just opened will be considered as an INITIAL BOARD. This is a Workaround [see IB]
                log.println(game.currentBoard);
                if (boardView.updateViewInitAuxiliary(game.currentBoard, game.initialBoard)) {
                    sizeChangeListener.adjustSize();
                }
                setStatus(game.currentBoard, "board loaded. Empty cells: " + game.currentBoard.countEmptyCells());
                solutionShown = boardView.isFull();
                lastFolders.boardFile(file);
                markSaved();
                return true;
            } catch (Exception exc) {
                log.println(exc);
                JOptionPane.showMessageDialog(container, "The file you selected (" + file.getName() + ") is not a valid Sudoku board.\nException: " + exc.getMessage(), "Invalid file", JOptionPane.WARNING_MESSAGE);
            }
        } else {
            log.debug("Open board operation cancelled.");
        }

        return false;
    }

    boolean openGame()
    {
        // Opens a File Chooser on the current Working Directory
        JFileChooser fileChooser = new JFileChooser(getGameFolder());
        fileChooser.setFileFilter(gameFileNameExtensionFilter);
        fileChooser.setDialogTitle("Open game in progress");
        int returnVal = fileChooser.showOpenDialog(container);

        if (returnVal == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                game = SudokuXmlFormat.readGame(file);
                quadrantDimension = game.currentBoard.getQuadrantDimension();
                log.println(game.currentBoard);
                if (boardView.updateView(game)) {
                    sizeChangeListener.adjustSize();
                }
                setStatus(game.currentBoard, "game loaded. Empty cells: " + game.currentBoard.countEmptyCells());
                solutionShown = boardView.isFull();
                lastFolders.gameFile(file);
                markSaved();
                return true;
            } catch (Exception exc) {
                log.println(exc);
                JOptionPane.showMessageDialog(container, "The file you selected (" + file.getName() + ") is not a valid Sudoku Game.\nException: " + exc.getMessage(), "Invalid File", JOptionPane.WARNING_MESSAGE);
            }
        } else {
            log.debug("Open game operation cancelled.");
        }

        return false;
    }

    /**
     * NOTE: This command does not modify the current Board
     */
    void saveBoard()
    {
        // Opens a File Chooser on the current Working Directory
        JFileChooser fileChooser = new JFileChooser(getBoardFolder());
        fileChooser.setFileFilter(boardFileNameExtensionFilter);
        fileChooser.setSelectedFile(new File(Board.getSuggestedFilename(boardView.getBoardName())));
        fileChooser.setDialogTitle("Save board");
        int returnVal = fileChooser.showSaveDialog(container);

        if (returnVal == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            int response = JOptionPane.YES_OPTION;
            if (file.exists() && sudokuProperties.getConfirmOverwrite()) {
                response = JOptionPane.showConfirmDialog(container,
                        "The file you selected (" + file.getName() + ") already exists.\nAre you sure you want to overwrite it?",
                        "Overwrite File", JOptionPane.YES_NO_OPTION);
            }
            if (response == JOptionPane.YES_OPTION) {
                try {
                    boardView.updateCurrentGame(game);
                    log.println(game.currentBoard);
                    SudokuXmlFormat.writeBoard(game.currentBoard, file);  // Stores current game.
                    setStatus(game.currentBoard, "board saved.");
                    lastFolders.boardFile(file);
                    // A board file has no auxiliary cells: any on screen are still unsaved.
                    markSaved();
                    if (savedState != null) {
                        savedState.auxiliaryCells = null;
                        savedState.initAuxiliaryCells(savedState.currentBoard.getDimension(), BoardView.NUMBER_OF_AUXILIARY_CELLS);
                    }
                } catch (Exception exc) {
                    showErrorMessage(exc);
                }
            } else {
                log.debug("Overwrite operation cancelled.");
            }
        } else {
            log.debug("Save operation cancelled.");
        }
    }

    /**
     * NOTE: This command does not modify the current Board
     */
    void saveGame()
    {
        // Opens a File Chooser on the current Working Directory
        JFileChooser fileChooser = new JFileChooser(getGameFolder());
        fileChooser.setFileFilter(gameFileNameExtensionFilter);
        fileChooser.setSelectedFile(new File(Game.getSuggestedFilename(boardView.getBoardName())));
        fileChooser.setDialogTitle("Save game in progress");
        int returnVal = fileChooser.showSaveDialog(container);

        if (returnVal == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            int response = JOptionPane.YES_OPTION;
            if (file.exists() && sudokuProperties.getConfirmOverwrite()) {
                response = JOptionPane.showConfirmDialog(container,
                        "The file you selected (" + file.getName() + ") already exists.\nAre you sure you want to overwrite it?",
                        "Overwrite file", JOptionPane.YES_NO_OPTION);
            }
            if (response == JOptionPane.YES_OPTION) {
                try {
                    boardView.updateCurrentGame(game);
                    log.println(game.currentBoard);
                    SudokuXmlFormat.writeGame(game, file);  // Stores current game.
                    setStatus(game.currentBoard, "game saved.");
                    lastFolders.gameFile(file);
                    markSaved();
                } catch (Exception exc) {
                    showErrorMessage(exc);
                }
            } else {
                log.debug("Overwrite game operation ignored.");
            }
        } else {
            log.debug("Save game operation ignored.");
        }
    }

    boolean resumeGame()
    {
        boardView.updateView(game); // TODO: inefficient? I don't think so...
        setStatus("The game in progress is shown. Empty cells: " + boardView.countEmptyCells());
        resetSolutionShown();
        return true;
    }

    boolean restartGame()
    {
        int response = JOptionPane.YES_OPTION;

        if (sudokuProperties.getConfirmRestartGame() && hasUnsavedChanges()) {
            response = showStandardConfirmDialog("restart the game"); // Restart the game?
        }

        if (response == JOptionPane.YES_OPTION) {
            try {
                if (!solutionShown) {
                    boardView.updateCurrentGame(game); // Back up current game (used for resume game).
                } else {
                    resetSolutionShown();
                }
                boardView.updateViewInitAuxiliary(game.initialBoard, game.initialBoard); // TODO: inefficient? I don't think so...
                setStatus("Game restarted. Empty cells: " + boardView.countEmptyCells());
                return true;
            } catch (SudokuException exc) {
                showErrorMessage(exc);
            }
        } else {
            log.debug("Restart game operation cancelled.");
        }
        return false;
    }

    /**
     * NOTE: This command does not modify the currently displayed Board
     */
    void setAsInitialBoard()
    {
        try {
            Board board = boardView.obtainBoard();
            Solver solver = new Solver(board);
            solver.solve(); // Tests for a valid initial board.

//            game.currentBoard = board; // This should not be necessary.
            game.initialBoard = board;
            boardView.updateViewInitAuxiliary(game.initialBoard, game.initialBoard); // TODO: I am not sure if this solves the issue... but it works.
            setStatus("The initial board has been set. Empty cells: " + boardView.countEmptyCells());
        } catch (SudokuException exc) {
            showErrorMessage(exc);
        }
    }

    private void resetInitialBoard()
    {
        game.initialBoard = new Board("Empty board", quadrantDimension);
    }

    /**
     * NOTE: This command does not modify the current Board
     * @return AbstractBoard
     */
    AbstractBoard clearInitialBoard()
    {
        int response = JOptionPane.YES_OPTION;

        if (sudokuProperties.getConfirmClearInitialBoard() && hasUnsavedChanges()) {
            response = showStandardConfirmDialog("clear the initial board"); // Restart the game?
        }

        if (response == JOptionPane.YES_OPTION) {
            resetInitialBoard();
            boardView.clearFormat();
            setStatus("The initial board has been cleared.");

            return game.initialBoard;
        }

        return null;
    }

    private void checkTextFieldMatrix(AbstractBoard solutionBoard)
    {
        BoardView.CheckResult result;

        try {
            result = boardView.checkTextFieldMatrix(solutionBoard, game.initialBoard);

            if (result.solved) {
                if (solutionShown) {
                    setStatus("The game is solved.");
                } else {
                    setStatus("Congratulations! You have solved the game!");
                }
            } else {
                if (result.errorsFound) {
                    setStatus("Mistakes are highlighted. You have " + result.missingCells + " to go!");
                } else if (result.entries == 0) {
                    setStatus("Nothing to check yet. You have " + result.missingCells + " to go!");
                } else {
                    setStatus("No mistakes here. You have " + result.missingCells + " to go!");
                }
            }
        } catch (CheckException exc) {
            showErrorMessage(exc);
        }

    }

    public void checkProgress()
    {
        try {
            Solver solver = new Solver(game.initialBoard);
            solver.solve();
            Board solvedBoard = solver.getBoard();

            checkTextFieldMatrix(solvedBoard);
        } catch (SudokuException exc) {
            showErrorMessage(exc);
        }
    }

    void saveStepByStepSolution()
    {
        try {
            StepByStepFiles files = new StepByStepFiles(new File("stepByStep")); // TODO: Should be able to specify a path here.
            Solver solver = new Solver(game.initialBoard, files);
            solver.solve();
            if (files.getFirstError() != null) {
                showErrorMessage(files.getFirstError());
            } else {
                setStatus("Step-by-step solution has been saved.");
            }
        } catch (SudokuException exc) {
            showErrorMessage(exc);
        }
    }

    boolean showSolution()
    {
        int response = JOptionPane.YES_OPTION;
        if (sudokuProperties.getConfirmShowSolution() && hasUnsavedChanges()) {
            response = showStandardConfirmDialog("see the solution");
        }

        if (response == JOptionPane.YES_OPTION) {
            try {
                Solver solver = new Solver(game.initialBoard);
                solver.solve();

                boardView.updateCurrentGame(game); // Back up current game (used for resume game).
                boardView.updateViewInitAuxiliary(solver.getBoard(), game.initialBoard);
                if (solver.getBoard().isSolved()) {
                    setStatus(solver.getBoard(), "solution shown.");
                    solutionShown = true;
                } else {
                    setStatus(solver.getBoard(), "does not have a solution.");
                }
                return true;
            } catch (SudokuException exc) {
                showErrorMessage(exc);
            }
        } else {
            log.debug("Show solution operation cancelled.");
        }
        return false;
    }

    public void showAbout()
    {
        showMessage("Sudoku Game" +
                  "\n______________________________________\n" +
                "\nProgrammed by Gustavo L. Cavallin" +
                "\nVersion: " + Sudoku.VERSION +
                "\nDate: " + Sudoku.VERSION_DATE +
                "\n______________________________________"
        );
    }

    void quitGame()
    {
        int response = JOptionPane.YES_OPTION;
        if (sudokuProperties.getConfirmQuitGame() && hasUnsavedChanges()) {
            response = showStandardConfirmDialog("quit Sudoku");
        }

        if (response == JOptionPane.YES_OPTION) {
            log.close();
            System.exit(0);
        } else {
            log.debug("Quit operation cancelled.");
        }
    }

    private void showMessage(String msg)
    {
        JOptionPane.showMessageDialog(container, msg);
    }

    private void showErrorMessage(Exception exc)
    {
        log.println(exc);
        JOptionPane.showMessageDialog(container, exc.getMessage(), "Warning Message", JOptionPane.WARNING_MESSAGE);
    }

    private void setStatus(AbstractBoard board, String message)
    {
        statusListener.setStatus("'" + board.getName() + "' " + message);
    }

    public void setStatus(String message)
    {
        statusListener.setStatus(message);
    }

    /**
     * The game as it is on screen: initial board, current board and auxiliary cells.
     * This is what "Save game in progress" would save.
     */
    private Game captureScreen()
            throws SudokuException
    {
        Game state = new Game(game.initialBoard == null ? null : new Board(game.initialBoard), null, null);
        boardView.updateCurrentGame(state);
        return state;
    }

    /**
     * Remembers the game on screen as saved, so leaving it does not ask to ignore changes.
     */
    private void markSaved()
    {
        try {
            savedState = captureScreen();
        } catch (SudokuException exc) {
            log.println(exc);
            savedState = null;
        }
    }

    /**
     * True when the game on screen differs from the last saved, opened, created or generated one.
     * When in doubt, it says there are changes, so the confirmation is still shown.
     */
    private boolean hasUnsavedChanges()
    {
        if (savedState == null) {
            return true;
        }
        try {
            return !captureScreen().hasSameContentAs(savedState);
        } catch (SudokuException exc) {
            log.println(exc);
            return true;
        }
    }

    private int showStandardConfirmDialog(String action)
    {
        return JOptionPane.showConfirmDialog(container,
                "Are you sure you want to " + action + " (and ignore current changes)?",
                action, JOptionPane.YES_NO_OPTION);
    }

    private static final Integer[] VALID_QUADRANT_DIMENSIONS = new Integer[]{2,3,4,5};
    private static final FileFilter boardFileNameExtensionFilter = new FileNameExtensionFilter("Sudoku boards (*." + AbstractBoard.BOARD_FILE_EXTENSION + ")", AbstractBoard.BOARD_FILE_EXTENSION);
    private static final FileFilter gameFileNameExtensionFilter = new FileNameExtensionFilter("Sudoku games in progress (*." + Game.GAME_FILE_EXTENSION + ")", Game.GAME_FILE_EXTENSION);
}
