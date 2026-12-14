package sudoku.ui;

import sudoku.model.AbstractBoard;
import sudoku.model.Board;
import sudoku.model.QuadrantDimension;
import sudoku.model.exceptions.InvalidValueOnCellException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;
import java.util.Arrays;

/**
 * @author Gustavo L. Cavallin
 * Date: Feb 21, 2009
 * Time: 3:52:52 PM
 */
public class BoardView
{
    private IntTextField[][] textFieldMatrix;
    private IntTextField[][][] auxiliaryTextFieldMatrix;
    private String boardName;
    private QuadrantDimension quadrantDimension;
    private final KeyListener keyListener;
    private int dimension;
    private int newDimension;
    private Font defaultFont;
    private JPanel outerPanel;

    public BoardView(QuadrantDimension quadrantDimension, KeyListener keyListener)
    {
        this.quadrantDimension = quadrantDimension;
        dimension = quadrantDimension.width() * quadrantDimension.height();
        this.keyListener = keyListener;
        init();
    }

    public void setFieldAsRegularInput(int x, int y)
    {
        Color regularInputColor = Color.WHITE;
        textFieldMatrix[x][y].setBackground(regularInputColor);
        textFieldMatrix[x][y].setFont(defaultFont.deriveFont(Font.PLAIN));
        textFieldMatrix[x][y].setEditable(true);

//            regularInputColor = new Color(245, 245, 245); // light Gray
        regularInputColor = SwingUtils.getDarkerColor(regularInputColor);
        for (int i = 0; i < NUMBER_OF_AUXILIARY_CELLS; i++) {
            // auxiliaryTextFieldMatrix[x][y][i].clear();
            auxiliaryTextFieldMatrix[x][y][i].setBackground(regularInputColor);
            auxiliaryTextFieldMatrix[x][y][i].setEditable(true);
        }
    }

    public void setFieldAsIncorrectInput(int x, int y)
    {
//        Color incorrectInputColor = new Color(255, 205, 50);  // Yellow (orange)  // 255, 155, 0
        Color incorrectInputColor = new Color(235, 235, 100);  // Yellow (orange)  // 255, 155, 0
        textFieldMatrix[x][y].setBackground(incorrectInputColor);
        textFieldMatrix[x][y].setFont(defaultFont.deriveFont(Font.PLAIN));
        textFieldMatrix[x][y].setEditable(true);
        for (int i = 0; i < NUMBER_OF_AUXILIARY_CELLS; i++) {
            // auxiliaryTextFieldMatrix[x][y][i].clear();
//            auxiliaryTextFieldMatrix[x][y][i].setBackground(incorrectInputColor);
            auxiliaryTextFieldMatrix[x][y][i].setEditable(true);
        }
    }

    public void setFieldAsInitialValue(int x, int y)
    {
        Color initialValueColor = new Color(155, 200, 200);
//        textFieldMatrix[x][y].setBackground(new Color(155, 255, 255));  // Light Blue
//        textFieldMatrix[x][y].setBackground(new Color(238, 238, 238));  // Gray
//        textFieldMatrix[x][y].setBackground(Color.WHITE);
        textFieldMatrix[x][y].setBackground(initialValueColor);  // Light Blue - grayish
        textFieldMatrix[x][y].setFont(defaultFont.deriveFont(Font.BOLD));  // todo is the problem here?  YES.
        textFieldMatrix[x][y].setEditable(false);

//            initialValueColor = new Color(148, 190, 190);
        initialValueColor = SwingUtils.getDarkerColor(initialValueColor);
        for (int i = 0; i < NUMBER_OF_AUXILIARY_CELLS; i++) {
            auxiliaryTextFieldMatrix[x][y][i].clear();
            auxiliaryTextFieldMatrix[x][y][i].setBackground(initialValueColor);
            auxiliaryTextFieldMatrix[x][y][i].setEditable(false);
        }
    }

//    public Font getDefaultFont()
//    {
//        return textFieldMatrix[0][0].getFont();
//    }

    /*public boolean updateViewInitAuxiliary(AbstractBoard board)
    {
        return updateViewInitAuxiliary(board, null);
    }*/

    public boolean updateViewInitAuxiliary(AbstractBoard currentBoard, AbstractBoard initialBoard)
    {
        Game game = new Game();
        game.currentBoard = currentBoard;
        game.initialBoard = initialBoard;
        game.initAuxiliaryCells(currentBoard.getDimension(), NUMBER_OF_AUXILIARY_CELLS);
        return updateView(game);
    }

    /**
     * Displays the currentBoard
     */
    public boolean updateView(Game game)
    {
        boolean sizeUpdated = false;
        if (quadrantDimension.width() != game.currentBoard.getQuadrantDimension().width() || quadrantDimension.height() != game.currentBoard.getQuadrantDimension().height()) {
            quadrantDimension = game.currentBoard.getQuadrantDimension();
            newDimension = quadrantDimension.width() * quadrantDimension.height();
            init();
            sizeUpdated = true;
        }
        boardName = game.currentBoard.getName();
        for (int x = 0; x < game.currentBoard.getDimension(); x++) {
            for (int y = 0; y < game.currentBoard.getDimension(); y++) {
                int cell = game.currentBoard.getCell(x, y);
                if (cell == 0) {
                    textFieldMatrix[x][y].clear();
                    setFieldAsRegularInput(x, y);
                } else {
                    textFieldMatrix[x][y].setValue(cell);
                    if (game.initialBoard != null && game.initialBoard.isCellFilled(x, y)) {
                        setFieldAsInitialValue(x, y);
                        if (game.currentBoard.getCell(x, y) != game.initialBoard.getCell(x, y)) {
                            System.out.println("ERROR: New board is different from the initialBoard!!!");  // VALIDATION given we have 2 boards...
                        }
                    } else {
                        setFieldAsRegularInput(x, y);
                    }
                }
                for (int i = 0; i < NUMBER_OF_AUXILIARY_CELLS; i++) {
                    auxiliaryTextFieldMatrix[x][y][i].setValue(game.auxiliaryCells[x][y][i]);
                }
            }
        }
        return sizeUpdated;
    }

    public int getCellContent(int x, int y)
    {
        return textFieldMatrix[x][y].getValue();
    }

    public JPanel getPanel()
    {
        return outerPanel;
    }

    public void init()
    {
        initTextFieldMatrix();
        initOuterPanel();
        initIntTextFields();
    }

    private void initTextFieldMatrix()
    {
        if (textFieldMatrix == null) {
            textFieldMatrix = new IntTextField[dimension][dimension];
            auxiliaryTextFieldMatrix = new IntTextField[dimension][dimension][NUMBER_OF_AUXILIARY_CELLS];
        } else if (dimension != newDimension) {
            IntTextField[][] newMatrix = new IntTextField[newDimension][newDimension];
            for (int i = 0; i < newDimension; i++) {
                if (i < dimension) {
                    newMatrix[i] = Arrays.copyOf(textFieldMatrix[i], newDimension);
                }
            }
            dimension = newDimension;
            textFieldMatrix = newMatrix;
            auxiliaryTextFieldMatrix = new IntTextField[newDimension][newDimension][NUMBER_OF_AUXILIARY_CELLS]; // TODO Verify...
        }
    }

    private void initOuterPanel()
    {
        if (outerPanel == null) {
            outerPanel = new JPanel();
            setOuterPanelLayout();
            outerPanel.setBackground(Color.BLACK);
            // System.out.println("Font size: " + outerPanel.getFont().getSize());  // TODO Debug!!!
            defaultFont = outerPanel.getFont();   //.deriveFont(48f); //.deriveFont(FONT_STYLE)
        } else {
            outerPanel.removeAll();
            setOuterPanelLayout();
        }
    }

    private IntTextField newIntTextField()
    {
        IntTextField intTextField = new IntTextField(TEXTFIELD_WIDTH, dimension);
        intTextField.setFont(defaultFont);
        intTextField.setHorizontalAlignment(JTextField.CENTER);
        return intTextField;
    }

    private void initIntTextFields()
    {
        JPanel[][] innerPanels = new JPanel[quadrantDimension.height()][quadrantDimension.width()]; // Each panel has dimension (x, y). But there are (y, x) panels.

        for (int y = 0; y < dimension; y++) {
            for (int x = 0; x < dimension; x++) {
                if (textFieldMatrix[x][y] == null) {
                    textFieldMatrix[x][y] = newIntTextField();
                    textFieldMatrix[x][y].addKeyListener(keyListener);
                    textFieldMatrix[x][y].addKeyListener(new TextFieldKeyListener(textFieldMatrix[x][y]));
                } else {
                    textFieldMatrix[x][y].setUpperLimit(dimension);
                }
                if (innerPanels[x/quadrantDimension.width()][y/quadrantDimension.height()] == null) {
                    JPanel p = new JPanel();
                    p.setLayout(new GridLayout(0, quadrantDimension.width())); // As many columns as the Width (X) of the quadrant
                    outerPanel.add(p);
                    innerPanels[x/quadrantDimension.width()][y/quadrantDimension.height()] = p;
                }

//                IntTextField t1 = newIntTextField();
//                IntTextField t2 = newIntTextField();
//                IntTextField t3 = newIntTextField();

                Font font = textFieldMatrix[x][y].getFont();
                font = font.deriveFont(font.getSize() * 2 / 3f);  // 2/3 of text field sixe.
                JPanel panel = new JPanel(new GridBagLayout());
                GridBagConstraints c = new GridBagConstraints();
                c.gridx = 1;
                IntTextField intTextField;
                for (int i = 0; i < NUMBER_OF_AUXILIARY_CELLS; i++) {
                    c.gridy = i;
                    intTextField = newIntTextField();
                    intTextField.setFont(font);
                    auxiliaryTextFieldMatrix[x][y][i] = intTextField;
                    panel.add(intTextField, c);
                }

                c.gridx = 0;
                c.gridy = 0;
                c.fill = GridBagConstraints.VERTICAL;
                c.gridheight = 3;
                panel.add(textFieldMatrix[x][y], c);

//                innerPannels[x/quadrantDimension.width()][y/quadrantDimension.height()].add(textFieldMatrix[x][y]);   // Used to have only one text field.
                innerPanels[x/quadrantDimension.width()][y/quadrantDimension.height()].add(panel);
            }
        }
        outerPanel.repaint();
    }

    private void setOuterPanelLayout()
    {
        GridLayout gl = new GridLayout(0, quadrantDimension.height()); // As many columns as the Height (Y) of the quadrant
        gl.setHgap(H_GAP);
        gl.setVgap(V_GAP);
        outerPanel.setLayout(gl);
    }

    static class TextFieldKeyListener
            implements KeyListener
    {
        private final JTextField textField;

        TextFieldKeyListener(JTextField textField)
        {
            this.textField = textField;
        }

        public void keyTyped(KeyEvent a) {} // Ignore
        public void keyPressed(KeyEvent a)
        {
            if (textField.isEditable() && textField.getBackground() != Color.WHITE) {
                textField.setBackground(Color.WHITE);
            }
        }
        public void keyReleased(KeyEvent a) {} // Ignore
    }

    public String getBoardName()
    {
        return boardName;
    }

    /**
     * This method updates the currentBoard and
     * stores the values from the auxiliaryTextFieldMatrix into the auxiliaryCells int matrix
     */
    public void updateCurrentGame(Game game)
            throws InvalidValueOnCellException
    {
        game.currentBoard = obtainBoard();

        game.initAuxiliaryCells(dimension, NUMBER_OF_AUXILIARY_CELLS);
        for (int y = 0; y < dimension; y++) {
            for (int x = 0; x < dimension; x++) {
                for (int i = 0; i < NUMBER_OF_AUXILIARY_CELLS; i++) {
                    game.auxiliaryCells[x][y][i] = auxiliaryTextFieldMatrix[x][y][i].getValue();
                }
            }
        }
    }

    public Board obtainBoard()
            throws InvalidValueOnCellException
    {
        Board board = new Board(quadrantDimension);
        board.setName(boardName);
        for (int y = 0; y < dimension; y++) {
            for (int x = 0; x < dimension; x++) {
                board.setCell(x, y, getCellContent(x, y));
            }
        }

        return board;
    }

    public void clearFormat()
    {
        for (int x = 0; x < dimension; x++) {
            for (int y = 0; y < dimension; y++) {
                setFieldAsRegularInput(x, y);
            }
        }
    }

    public boolean isFull()
    {
        for (int x = 0; x < dimension; x++) {
            for (int y = 0; y < dimension; y++) {
                if (getCellContent(x, y) == 0) {
                    return false;
                }
            }
        }

        return true;
    }

    public boolean isEmpty()
    {
        for (int x = 0; x < dimension; x++) {
            for (int y = 0; y < dimension; y++) {
                if (getCellContent(x, y) != 0) {
                    return false;
                }
            }
        }

        return true;
    }

    public int countEmptyCells()
    {
        int emptyCells = 0;
        for (int x = 0; x < dimension; x++) {
            for (int y = 0; y < dimension; y++) {
                if (getCellContent(x, y) == 0) {
                    emptyCells++;
                }
            }
        }

        return emptyCells;
    }

    public boolean equalsTo(AbstractBoard board)
    {
        for (int x = 0; x < dimension; x++) {
            for (int y = 0; y < dimension; y++) {
                if (getCellContent(x, y) != board.getCell(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }

    public CheckResult checkTextFieldMatrix(AbstractBoard solutionBoard, AbstractBoard initialBoard)
            throws CheckException
    {
        CheckResult checkResult = new CheckResult();
        for (int x = 0; x < solutionBoard.getDimension(); x++) {
            for (int y = 0; y < solutionBoard.getDimension(); y++) {
                int expectedValue = solutionBoard.getCell(x, y);
                int currentValue = getCellContent(x, y);

                if (initialBoard.isCellFilled(x, y)) {
                    setFieldAsInitialValue(x, y);
                    if (currentValue != initialBoard.getCell(x, y)) {
                        throw new CheckException(); // Should never happen (initial cells are not editable)
                    }
                } else {
                    if (currentValue != 0) {
                        checkResult.entries++;
                    }
                    if (currentValue != expectedValue && currentValue != 0) {
                        setFieldAsIncorrectInput(x, y);
                        checkResult.solved = false;
                        checkResult.errorsFound = true;
                        checkResult.missingCells++;
                    } else {
                        setFieldAsRegularInput(x, y);
                        if (currentValue == 0) {
                            checkResult.missingCells++;
                            checkResult.solved = false;
                        }
                    }
                }
            }
        }
        return checkResult;
    }

    static class CheckResult
    {
        boolean solved = true;
        boolean errorsFound = false;
        int missingCells = 0;
        int entries = 0; // numbers typed in (not the givens)
    }

    private static final int H_GAP = 2;
    private static final int V_GAP = 2;
    private static final int TEXTFIELD_WIDTH = 2;
    // private static final long FONT_STYLE = 25L;
    protected static final int NUMBER_OF_AUXILIARY_CELLS = 3;
}

class CheckException
        extends Exception {
    public CheckException()
    {
        super("New board is different from the initialBoard");
    }
}
